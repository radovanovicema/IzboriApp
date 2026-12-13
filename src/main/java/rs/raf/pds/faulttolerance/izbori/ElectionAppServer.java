package rs.raf.pds.faulttolerance.izbori;

import java.io.*;
import java.net.InetAddress;
import java.nio.file.Files;
import java.util.*;

import org.apache.zookeeper.KeeperException;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import rs.raf.pds.faulttolerance.core.ReplicaNode;
import rs.raf.pds.faulttolerance.core.ReplicatedLog;
import rs.raf.pds.faulttolerance.izbori.commands.*;
import rs.raf.pds.faulttolerance.izbori.model.*;
import rs.raf.pds.faulttolerance.izbori.model.Election.ElectionType;

/**
 * Главни сервер апликације за изборе
 * Комбинује репликацију са пословном логиком избора
 */
public class ElectionAppServer implements ReplicaNode.LogCommandExecutor, ReplicaNode.SnapshotHandler {
    
    public static final String APP_ROOT_NODE = "/elections";
    
    public enum ExecutionStatus {
        SUCCESS, INTERNAL_ERROR, LOG_ERROR, UPDATE_REJECTED_NOT_LEADER, NOT_SYNCED
    }
    
    public record OperationResult<T>(ExecutionStatus status, T result, String message) {}
    
    private ReplicaNode myReplicaNode = null;
    private final ElectionServiceImpl electionService;
    
    public ElectionAppServer(ElectionServiceImpl electionService, String zkAddress, 
                            String zkRoot, String myGRPCAddress, String logFileName) 
            throws FileNotFoundException {
        this.electionService = electionService;
        this.myReplicaNode = new ReplicaNode(zkAddress, zkRoot, myGRPCAddress, 
                                             logFileName, this, this);
    }
    
    protected ReplicaNode getReplicaNode() {
        return myReplicaNode;
    }
    
    // =================== Имплементација ReplicaNode.SnapshotHandler ===================
    
    @Override
    public byte[] createSnapshot() {
        return electionService.createSnapshot();
    }
    
    @Override
    public void applySnapshot(byte[] snapshotData) {
        electionService.applySnapshot(snapshotData);
    }
    
    @Override
    public void applyLogCommand(byte[] commandData) {
        executeReplicatedLogCommand(commandData);
    }
    
    // =================== Имплементација ReplicaNode.LogCommandExecutor ===================
    
    @Override
    public void executeReplicatedLogCommand(byte[] commandBytes) {
        String logLine = new String(commandBytes);
        Command command = Command.fromLogString(logLine);
        
        if (command == null) {
            System.err.println("Непозната команда: " + logLine);
            return;
        }
        
        if (command instanceof RegisterElectionCommand regCmd) {
            electionService.registerElection(regCmd.toElection());
        } else if (command instanceof SubmitVotesCommand voteCmd) {
            electionService.submitVotes(
                voteCmd.getElectionId(),
                voteCmd.getStationId(),
                voteCmd.getControllerId(),
                voteCmd.getTotalVoters(),
                voteCmd.getInvalidBallots(),
                voteCmd.getVotesByCandidateId()
            );
        }
    }
    
    // =================== Пословне операције ===================
    
    /**
     * Регистрација нових избора (само лидер)
     */
    public OperationResult<Void> registerElection(Election election, boolean asLeader) {
        if (asLeader && !myReplicaNode.isLeader()) {
            return new OperationResult<>(ExecutionStatus.UPDATE_REJECTED_NOT_LEADER, null, 
                "Операција одбијена - нисам лидер");
        }
        
        if (asLeader) {
            RegisterElectionCommand cmd = new RegisterElectionCommand(
                election.getElectionId(),
                election.getType(),
                election.getTotalPollingStations(),
                election.getControllersPerStation(),
                election.getCandidates(),
                election.getRegisteredVotersPerStation()
            );
            
            try {
                myReplicaNode.getReplicatedLog().appendAndReplicate(cmd.toLogString().getBytes());
            } catch (IOException e) {
                e.printStackTrace();
                return new OperationResult<>(ExecutionStatus.LOG_ERROR, null, 
                    "Грешка при упису у лог: " + e.getMessage());
            }
        }
        
        // Ако није лидер, само примени команду (follower)
        if (!asLeader) {
            electionService.registerElection(election);
        }
        
        return new OperationResult<>(ExecutionStatus.SUCCESS, null, 
            "Избори " + election.getElectionId() + " су регистровани");
    }
    
    /**
     * Подношење резултата гласања (само лидер)
     */
    public OperationResult<ElectionServiceImpl.SubmissionResult> submitVotes(
            String electionId, int stationId, int controllerId,
            int totalVoters, int invalidBallots, Map<Integer, Integer> votes, 
            boolean asLeader) {
        
        if (asLeader && !myReplicaNode.isLeader()) {
            return new OperationResult<>(ExecutionStatus.UPDATE_REJECTED_NOT_LEADER, null,
                "Операција одбијена - нисам лидер");
        }
        
        if (asLeader) {
            SubmitVotesCommand cmd = new SubmitVotesCommand(
                electionId, stationId, controllerId, totalVoters, invalidBallots, votes);
            
            try {
                myReplicaNode.getReplicatedLog().appendAndReplicate(cmd.toLogString().getBytes());
            } catch (IOException e) {
                e.printStackTrace();
                return new OperationResult<>(ExecutionStatus.LOG_ERROR, null,
                    "Грешка при упису у лог: " + e.getMessage());
            }
        }
        
        // Ако није лидер, само примени команду (follower)
        if (!asLeader) {
            ElectionServiceImpl.SubmissionResult result = electionService.submitVotes(
                electionId, stationId, controllerId, totalVoters, invalidBallots, votes);
            return new OperationResult<>(ExecutionStatus.SUCCESS, result, null);
        }
        
        return new OperationResult<>(ExecutionStatus.SUCCESS, null, "Резултати примљени");
    }
    
    /**
     * Добијање статистике (може и follower ако је синхронизован)
     */
    public OperationResult<List<ElectionServiceImpl.ElectionStatistics>> getStatistics(
            String electionId, boolean allowFromFollower) {
        
        // Провера да ли follower може да одговори
        if (!myReplicaNode.isLeader() && allowFromFollower) {
            if (!myReplicaNode.isFollowerSynced()) {
                return new OperationResult<>(ExecutionStatus.NOT_SYNCED, null,
                    "Follower није синхронизован");
            }
        }
        
        List<ElectionServiceImpl.ElectionStatistics> stats = electionService.getStatistics(electionId);
        return new OperationResult<>(ExecutionStatus.SUCCESS, stats, null);
    }
    
    /**
     * Добијање изборних места за поновни унос (може и follower)
     */
    public OperationResult<List<PollingStationResult>> getStationsRequiringReentry(
            String electionId, boolean allowFromFollower) {
        
        if (!myReplicaNode.isLeader() && allowFromFollower) {
            if (!myReplicaNode.isFollowerSynced()) {
                return new OperationResult<>(ExecutionStatus.NOT_SYNCED, null,
                    "Follower није синхронизован");
            }
        }
        
        List<PollingStationResult> stations = electionService.getStationsRequiringReentry(electionId);
        return new OperationResult<>(ExecutionStatus.SUCCESS, stations, null);
    }
    
    /**
     * Добијање конфигурације избора (може и follower)
     */
    public OperationResult<Collection<Election>> getElectionConfig(boolean allowFromFollower) {
        if (!myReplicaNode.isLeader() && allowFromFollower) {
            if (!myReplicaNode.isFollowerSynced()) {
                return new OperationResult<>(ExecutionStatus.NOT_SYNCED, null,
                    "Follower није синхронизован");
            }
        }
        
        Collection<Election> elections = electionService.getAllElections();
        return new OperationResult<>(ExecutionStatus.SUCCESS, elections, null);
    }
    
    /**
     * Добијање детаљних резултата (може и follower)
     */
    public OperationResult<Map<Integer, PollingStationResult>> getElectionResults(
            String electionId, boolean allowFromFollower) {
        
        if (!myReplicaNode.isLeader() && allowFromFollower) {
            if (!myReplicaNode.isFollowerSynced()) {
                return new OperationResult<>(ExecutionStatus.NOT_SYNCED, null,
                    "Follower није синхронизован");
            }
        }
        
        Map<Integer, PollingStationResult> results = electionService.getElectionResults(electionId);
        if (results == null) {
            return new OperationResult<>(ExecutionStatus.INTERNAL_ERROR, null,
                "Избори " + electionId + " не постоје");
        }
        return new OperationResult<>(ExecutionStatus.SUCCESS, results, null);
    }
    
    // =================== Покретање сервера ===================
    
    public static void main(String[] args) throws IOException, InterruptedException {
        if (args.length < 3) {
            System.out.println("Употреба: java -cp IzboriApp-1.0.jar;lib/* " +
                "rs.raf.pds.faulttolerance.izbori.ElectionAppServer " +
                "<zookeeper_host:port> <gRPC_port> <log_file_name> [config_file]");
            System.exit(1);
        }
        
        String zkConnectionString = args[0];
        int gRPCPort = Integer.parseInt(args[1]);
        String logFileName = args[2];
        String configFile = args.length > 3 ? args[3] : null;
        
        String myGRPCaddress = InetAddress.getLocalHost().getHostName() + ":" + gRPCPort;
        
        ElectionServiceImpl electionService = new ElectionServiceImpl();
        ElectionAppServer appServer = new ElectionAppServer(
            electionService, zkConnectionString, APP_ROOT_NODE, myGRPCaddress, logFileName);
        
        Server gRPCServer = ServerBuilder
            .forPort(gRPCPort)
            .addService(new ElectionServiceGRPCServer(appServer))
            .addService(appServer.getReplicaNode())
            .build();
        
        gRPCServer.start();
        System.out.println("Сервер покренут на порту " + gRPCPort);
        
        try {
            appServer.getReplicaNode().leaderElection();
            appServer.getReplicaNode().start();
            
            // Ако је лидер и има конфиг фајл, учитај почетне изборе
            if (configFile != null && appServer.getReplicaNode().isLeader()) {
                loadInitialElections(appServer, configFile);
            }
            
            gRPCServer.awaitTermination();
            appServer.getReplicaNode().stop();
            
        } catch (KeeperException e) {
            System.err.println("ZooKeeper грешка: " + e.getMessage());
        }
    }
    
    /**
     * Учитава почетну конфигурацију избора из JSON фајла
     */
    private static void loadInitialElections(ElectionAppServer server, String configFile) {
        try {
            System.out.println("Учитавање избора из конфиг фајла: " + configFile);
            
            File file = new File(configFile);
            if (!file.exists()) {
                System.out.println("Конфиг фајл не постоји: " + configFile);
                loadDefaultElections(server);
                return;
            }
            
            // Учитај JSON конфигурацију
            com.google.gson.Gson gson = new com.google.gson.GsonBuilder()
                    .setObjectToNumberStrategy(com.google.gson.ToNumberPolicy.LONG_OR_DOUBLE)
                    .create();
            
            String jsonContent = new String(java.nio.file.Files.readAllBytes(file.toPath()));
            ElectionsConfig config = gson.fromJson(jsonContent, ElectionsConfig.class);
            
            // Генериши регистроване гласаче (исто за свакконфиг)
            Map<Integer, Integer> registeredVoters = generateRegisteredVoters(1000);
            
            // Учитај сваке изборе из конфиг-а
            for (ElectionConfigEntry entry : config.elections) {
                System.out.println("Учитавање избора: " + entry.electionId);
                
                List<Candidate> candidates = new ArrayList<>();
                for (CandidateEntry ce : entry.candidates) {
                    candidates.add(new Candidate(ce.candidateId, ce.name, ce.party));
                }
                
                Election election = new Election(
                    entry.electionId,
                    Election.ElectionType.valueOf(entry.type),
                    entry.totalPollingStations,
                    entry.controllersPerStation,
                    candidates,
                    registeredVoters
                );
                
                server.registerElection(election, true);
                System.out.println("  ✓ Унесени избори: " + entry.electionId);
            }
            
            System.out.println("Избори успешно учитани из конфиг фајла.");
            
        } catch (Exception e) {
            System.err.println("Грешка при учитавању конфиг фајла: " + e.getMessage());
            e.printStackTrace();
            loadDefaultElections(server);
        }
    }
    
    /**
     * Учитава подразумеване изборе (fallback ако конфиг нема или је неважећ)
     */
    private static void loadDefaultElections(ElectionAppServer server) {
        System.out.println("Учитавање подразумеваних избора...");
        
        Map<Integer, Integer> registeredVoters = generateRegisteredVoters(1000);
        
        // Парламентарни избори
        List<Candidate> parliamentaryCandidates = Arrays.asList(
            new Candidate(1, "Листа А - За бољу будућност", "Странка А"),
            new Candidate(2, "Листа Б - Нови почетак", "Странка Б"),
            new Candidate(3, "Листа В - Уједињени", "Странка В"),
            new Candidate(4, "Листа Г - Народна воља", "Странка Г"),
            new Candidate(5, "Листа Д - Демократски савез", "Странка Д")
        );
        
        Election parliamentary = new Election(
            "parliamentary_2024",
            ElectionType.PARLIAMENTARY,
            1000,
            2,
            parliamentaryCandidates,
            registeredVoters
        );
        
        server.registerElection(parliamentary, true);
        
        // Председнички избори
        List<Candidate> presidentialCandidates = Arrays.asList(
            new Candidate(1, "Петар Петровић", ""),
            new Candidate(2, "Марко Марковић", ""),
            new Candidate(3, "Јована Јовановић", "")
        );
        
        Election presidential = new Election(
            "presidential_2024",
            ElectionType.PRESIDENTIAL,
            1000,
            2,
            presidentialCandidates,
            registeredVoters
        );
        
        server.registerElection(presidential, true);
        
        System.out.println("✓ Подразумевани избори учитани.");
    }
    
    /**
     * Генерише регистроване гласаче за свако изборно место
     */
    private static Map<Integer, Integer> generateRegisteredVoters(int totalStations) {
        Map<Integer, Integer> voters = new HashMap<>();
        Random random = new Random(42); // Фиксни seed за репродуцибилност
        for (int i = 1; i <= totalStations; i++) {
            voters.put(i, 500 + random.nextInt(1500)); // 500-2000 гласача
        }
        return voters;
    }
    
    /**
     * GSON класе за парсирање JSON конфиг фајла
     */
    static class ElectionsConfig {
        public java.util.List<ElectionConfigEntry> elections;
    }
    
    static class ElectionConfigEntry {
        public String electionId;
        public String type;
        public int totalPollingStations;
        public int controllersPerStation;
        public java.util.List<CandidateEntry> candidates;
    }
    
    static class CandidateEntry {
        public int candidateId;
        public String name;
        public String party;
    }

}
