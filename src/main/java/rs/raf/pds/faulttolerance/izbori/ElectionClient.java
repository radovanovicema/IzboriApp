package rs.raf.pds.faulttolerance.izbori;

import java.util.*;
import java.util.concurrent.*;

import org.apache.zookeeper.KeeperException;
import org.apache.zookeeper.WatchedEvent;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import rs.raf.pds.faulttolerance.core.ReplicaNode;
import rs.raf.pds.faulttolerance.core.SyncPrimitive;
import rs.raf.pds.faulttolerance.gRPC.*;

/**
 * Клијент за симулацију уноса резултата гласања
 * Подржава конкурентни унос од више контролора
 */
public class ElectionClient extends SyncPrimitive {
    
    private final String appRoot;
    private String leaderNodeName = null;
    private String leaderHostNamePort;
    private final Object zkNotifier = new Object();
    
    private ManagedChannel channel = null;
    private ElectionServiceGrpc.ElectionServiceBlockingStub blockingStub = null;
    
    // Thread pool за конкурентне контролоре
    private final ExecutorService controllerExecutor;
    
    public ElectionClient(String zkAddress, String appRoot, int concurrentControllers) 
            throws KeeperException, InterruptedException {
        super(zkAddress);
        this.appRoot = appRoot;
        this.controllerExecutor = Executors.newFixedThreadPool(concurrentControllers);
    }
    
    @Override
    public void process(WatchedEvent event) {
        System.out.println("Стигла нотификација од ZooKeeper-а!");
        synchronized (zkNotifier) {
            zkNotifier.notify();
        }
    }
    
    protected void newLeaderAwaiting() throws InterruptedException, KeeperException {
        System.out.println("Тражење новог лидера!");
        synchronized (zkNotifier) {
            zkNotifier.wait();
        }
        checkLeader();
    }
    
    public synchronized void checkLeader() throws KeeperException, InterruptedException {
        List<String> list = zk.getChildren(appRoot, false);
        System.out.println("Укупно " + list.size() + " реплика у систему!");
        
        if (list.isEmpty()) {
            System.out.println("Нема доступних сервера!");
            return;
        }
        
        Integer minValue = Integer.parseInt(list.get(0).substring(ReplicaNode.REPLICA_NODE_SEQUENCE_INDEX));
        String minNodeName = list.get(0);
        
        for (int i = 1; i < list.size(); i++) {
            Integer tempValue = Integer.parseInt(list.get(i).substring(ReplicaNode.REPLICA_NODE_SEQUENCE_INDEX));
            if (minValue > tempValue) {
                minValue = tempValue;
                minNodeName = list.get(i);
            }
        }
        
        if (leaderNodeName == null || !minNodeName.equals(leaderNodeName)) {
            leaderNodeName = minNodeName;
            byte[] b = zk.getData(appRoot + "/" + leaderNodeName, true, null);
            leaderHostNamePort = new String(b);
            
            System.out.println("Лидер је " + leaderNodeName + " на " + leaderHostNamePort);
            
            blockingStub = getBlockingStub(leaderHostNamePort);
        }
    }
    
    private ElectionServiceGrpc.ElectionServiceBlockingStub getBlockingStub(String hostNamePort) {
        String[] splits = hostNamePort.split(":");
        channel = ManagedChannelBuilder.forAddress(splits[0], Integer.parseInt(splits[1]))
            .usePlaintext()
            .build();
        return ElectionServiceGrpc.newBlockingStub(channel);
    }
    
    /**
     * Симулира унос резултата гласања на одређеном броју изборних места
     */
    public void simulateVoting(String electionId, int fromStation, int toStation, 
                               int controllersPerStation) throws InterruptedException, KeeperException {
        
        System.out.println("=== ПОЧИЊЕ СИМУЛАЦИЈА ГЛАСАЊА ===");
        System.out.println("Избори: " + electionId);
        System.out.println("Изборна места: " + fromStation + " - " + toStation);
        System.out.println("Контролора по месту: " + controllersPerStation);
        
        // Добијање конфигурације избора
        ElectionConfig config = null;
        try {
            config = blockingStub.getElectionConfig(ConfigRequest.newBuilder()
                .setRequestId(0).build());
        } catch (Exception e) {
            System.err.println("Грешка при добијању конфигурације: " + e.getMessage());
            newLeaderAwaiting();
            config = blockingStub.getElectionConfig(ConfigRequest.newBuilder()
                .setRequestId(0).build());
        }
        
        if (config.getStatus() != ResponseStatus.SUCCESS) {
            System.err.println("Конфигурација није доступна");
            return;
        }
        
        // Проналажење информација о изборима
        ElectionInfo electionInfo = null;
        for (ElectionInfo info : config.getElectionsList()) {
            if (info.getElectionId().equals(electionId)) {
                electionInfo = info;
                break;
            }
        }
        
        if (electionInfo == null) {
            System.err.println("Избори " + electionId + " не постоје!");
            return;
        }
        
        List<Integer> candidateIds = new ArrayList<>();
        for (CandidateInfo c : electionInfo.getCandidatesList()) {
            candidateIds.add(c.getCandidateId());
            System.out.println("  Кандидат " + c.getCandidateId() + ": " + c.getName());
        }
        
        // Листа задатака за конкурентно извршавање
        List<Callable<Boolean>> tasks = new ArrayList<>();
        Random random = new Random();
        
        for (int stationId = fromStation; stationId <= toStation; stationId++) {
            final int station = stationId;
            
            for (int controllerId = 1; controllerId <= controllersPerStation; controllerId++) {
                final int controller = controllerId;
                
                tasks.add(() -> {
                    return submitVotesForStation(electionId, station, controller, candidateIds, random);
                });
            }
        }
        
        // Извршавање свих задатака
        System.out.println("\nПокретање " + tasks.size() + " задатака уноса...\n");
        List<Future<Boolean>> futures = controllerExecutor.invokeAll(tasks);
        
        // Чекање завршетка
        int successful = 0;
        int failed = 0;
        for (Future<Boolean> future : futures) {
            try {
                if (future.get()) successful++;
                else failed++;
            } catch (ExecutionException e) {
                failed++;
            }
        }
        
        System.out.println("\n=== РЕЗУЛТАТИ СИМУЛАЦИЈЕ ===");
        System.out.println("Успешних уноса: " + successful);
        System.out.println("Неуспешних уноса: " + failed);
        
        // Приказ статистике
        printStatistics(electionId);
    }
    
    /**
     * Подноси резултате за једно изборно место од једног контролора
     */
    private boolean submitVotesForStation(String electionId, int stationId, int controllerId,
                                          List<Integer> candidateIds, Random random) {
        try {
            // Генерисање случајних резултата
            int totalVoters = 300 + random.nextInt(700); // 300-1000 гласача
            int invalidBallots = random.nextInt(totalVoters / 20); // до 5% неважећих
            int validBallots = totalVoters - invalidBallots;
            
            // Распоређивање гласова по кандидатима
            List<CandidateVotes> votes = new ArrayList<>();
            int remainingVotes = validBallots;
            
            for (int i = 0; i < candidateIds.size(); i++) {
                int candidateId = candidateIds.get(i);
                int voteCount;
                
                if (i == candidateIds.size() - 1) {
                    // Последњи кандидат добија преостале гласове
                    voteCount = remainingVotes;
                } else {
                    // Случајан број гласова (али тако да остане за остале)
                    voteCount = random.nextInt(remainingVotes / (candidateIds.size() - i) + 1);
                    voteCount = Math.min(voteCount, remainingVotes);
                }
                
                remainingVotes -= voteCount;
                votes.add(CandidateVotes.newBuilder()
                    .setCandidateId(candidateId)
                    .setVoteCount(voteCount)
                    .build());
            }
            
            // Подношење гласова
            VoteSubmission submission = VoteSubmission.newBuilder()
                .setRequestId(stationId * 100 + controllerId)
                .setElectionId(electionId)
                .setPollingStationId(stationId)
                .setControllerId(controllerId)
                .setTotalVoters(totalVoters)
                .setInvalidBallots(invalidBallots)
                .addAllVotes(votes)
                .build();
            
            VoteSubmissionResponse response;
            try {
                response = blockingStub.submitVotes(submission);
            } catch (Exception e) {
                System.err.println("Грешка - покушај поновног повезивања...");
                try {
                    checkLeader();
                    response = blockingStub.submitVotes(submission);
                } catch (Exception e2) {
                    System.err.println("Није могуће повезивање: " + e2.getMessage());
                    return false;
                }
            }
            
            if (response.getStatus() == ResponseStatus.SUCCESS) {
                System.out.println("✓ Место " + stationId + ", Контролор " + controllerId + 
                    ": " + response.getMessage());
                return true;
            } else if (response.getStatus() == ResponseStatus.ERROR_NOT_LEADER) {
                System.out.println("✗ Место " + stationId + ": Сервер није лидер");
                return false;
            } else {
                System.out.println("✗ Место " + stationId + ", Контролор " + controllerId + 
                    ": " + response.getMessage());
                return false;
            }
            
        } catch (Exception e) {
            System.err.println("Грешка за место " + stationId + ": " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Приказује статистику избора
     */
    public void printStatistics(String electionId) throws KeeperException, InterruptedException {
        System.out.println("\n=== СТАТИСТИКА ИЗБОРА ===");
        
        StatisticsRequest request = StatisticsRequest.newBuilder()
            .setRequestId(1)
            .setElectionId(electionId)
            .build();
        
        ElectionStatistics stats;
        try {
            stats = blockingStub.getStatistics(request);
        } catch (Exception e) {
            checkLeader();
            stats = blockingStub.getStatistics(request);
        }
        
        if (stats.getStatus() != ResponseStatus.SUCCESS) {
            System.out.println("Грешка при добијању статистике");
            return;
        }
        
        for (ElectionStat stat : stats.getElectionStatsList()) {
            System.out.println("\nИзбори: " + stat.getElectionId());
            System.out.println("Тип: " + stat.getType());
            System.out.printf("Проценат унетих гласова: %.2f%%\n", stat.getPercentageEntered());
            System.out.printf("Излазност: %.2f%%\n", stat.getVoterTurnout());
            System.out.println("Верификованих места: " + stat.getVerifiedStations() + 
                              "/" + stat.getTotalPollingStations());
            System.out.println("Места за поновни унос: " + stat.getStationsRequiringReentry());
            System.out.println("Блокираних места: " + stat.getBlockedStations());
            
            System.out.println("\nРезултати по кандидатима:");
            for (CandidateResult result : stat.getResultsList()) {
                System.out.printf("  %s: %d гласова (%.2f%%)\n", 
                    result.getCandidateName(), result.getTotalVotes(), result.getPercentage());
            }
        }
    }
    
    /**
     * Приказује изборна места која захтевају поновни унос
     */
    public void printStationsRequiringReentry(String electionId) throws KeeperException, InterruptedException {
        System.out.println("\n=== МЕСТА ЗА ПОНОВНИ УНОС ===");
        
        ReentryRequest request = ReentryRequest.newBuilder()
            .setRequestId(1)
            .setElectionId(electionId)
            .build();
        
        ReentryResponse response;
        try {
            response = blockingStub.getStationsRequiringReentry(request);
        } catch (Exception e) {
            checkLeader();
            response = blockingStub.getStationsRequiringReentry(request);
        }
        
        if (response.getStatus() != ResponseStatus.SUCCESS) {
            System.out.println("Грешка при добијању листе");
            return;
        }
        
        if (response.getStationsList().isEmpty()) {
            System.out.println("Нема изборних места за поновни унос.");
        } else {
            for (StationReentryInfo info : response.getStationsList()) {
                System.out.printf("  Избори: %s, Место: %d, Покушаји: %d, Блокирано: %s\n",
                    info.getElectionId(), info.getStationId(), 
                    info.getReentryAttempts(), info.getIsBlocked() ? "ДА" : "НЕ");
            }
        }
    }
    
    public void close() {
        controllerExecutor.shutdown();
        if (channel != null) {
            channel.shutdown();
        }
    }
    
    // =================== Main метода ===================
    
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Употреба: java -cp IzboriApp-1.0.jar;lib/* " +
                "rs.raf.pds.faulttolerance.izbori.ElectionClient " +
                "<zookeeper_host:port> [election_id] [from_station] [to_station]");
            System.exit(1);
        }
        
        String zkAddress = args[0];
        String electionId = args.length > 1 ? args[1] : "parliamentary_2024";
        int fromStation = args.length > 2 ? Integer.parseInt(args[2]) : 1;
        int toStation = args.length > 3 ? Integer.parseInt(args[3]) : 100;
        
        try {
            ElectionClient client = new ElectionClient(zkAddress, ElectionAppServer.APP_ROOT_NODE, 10);
            client.checkLeader();
            
            // Симулација гласања
            client.simulateVoting(electionId, fromStation, toStation, 2);
            
            // Приказ места за поновни унос
            client.printStationsRequiringReentry(electionId);
            
            client.close();
            
        } catch (KeeperException | InterruptedException e) {
            e.printStackTrace();
        }
    }
}
