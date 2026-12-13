package rs.raf.pds.faulttolerance.core;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;

import org.apache.zookeeper.CreateMode;
import org.apache.zookeeper.KeeperException;
import org.apache.zookeeper.ZooDefs.Ids;
import org.apache.zookeeper.ZooKeeper;
import org.apache.zookeeper.data.Stat;

import com.google.protobuf.ByteString;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import rs.raf.pds.faulttolerance.gRPC.*;

/**
 * Унапређени ReplicaNode са подршком за:
 * - Слање недостајућих улаза follower-има
 * - Провера синхронизације follower-а
 * - Дозвољавање GET захтева на синхронизованим follower-има
 */
public class ReplicaNode extends ReplicatedLogServiceGrpc.ReplicatedLogServiceImplBase 
        implements Runnable, ReplicatedLog.LogReplicator {

    public static interface LogCommandExecutor {
        /**
         * Прво примени команду, а затим је упиши у лог (за follower)
         */
        void executeReplicatedLogCommand(byte[] data);
    }
    
    public static interface SnapshotHandler extends 
            ReplicatedLog.SnapshotProvider, ReplicatedLog.CommandApplier {}

    public static final String REPLICA_NODE_NAME = "/candid";
    public static final int REPLICA_NODE_SEQUENCE_INDEX = REPLICA_NODE_NAME.length() - 1;
    
    // Максимално кашњење за синхронизованог follower-а (број улаза)
    public static final int MAX_SYNC_LAG = 5;
    
    // Време након којег се follower сматра несинхронизованим (ms)
    public static final long SYNC_TIMEOUT_MS = 5000;

    public enum State { FOLLOWER, LEADER }

    private final String root;
    private final ZooKeeper zk;
    private final Integer zkNotifier = Integer.valueOf(-1);

    private int myId = -1;
    private volatile State myState = State.FOLLOWER;
    private final String myGRPCAddress;

    private Map<String, FollowerGRPCChannel> followersChannelMap = new HashMap<>();
    private String leaderGRPCAddress = null;
    private volatile Long leaderLastLogIndex = 0L;
    private volatile long lastSyncTime = 0L;

    protected ReplicatedLog replicatedLog;
    
    private LogCommandExecutor logCommandExecutor = null;
    private final ExecutorService commandThreadPoolExecutor = Executors.newSingleThreadExecutor();
    private final ScheduledExecutorService syncScheduler = Executors.newSingleThreadScheduledExecutor();

    private volatile boolean running = false;
    private Thread thread = null;

    public ReplicaNode(String zkAddress, String zkRoot, String myGRPCAddress, 
                       String logFileName, LogCommandExecutor logCommandExecutor,
                       SnapshotHandler snapshotHandler) throws FileNotFoundException {
        this.logCommandExecutor = logCommandExecutor;
        this.root = zkRoot;
        this.myGRPCAddress = myGRPCAddress;

        initReplicatedLog(logFileName, snapshotHandler);

        SyncPrimitive sp = new SyncPrimitive(zkAddress, zkNotifier);
        this.zk = sp.getZk();

        // Креирање чвора за лидер избор
        if (zk != null) {
            try {
                Stat s = zk.exists(zkRoot, false);
                if (s == null) {
                    zk.create(zkRoot, new byte[0], Ids.OPEN_ACL_UNSAFE, CreateMode.PERSISTENT);
                }

                String myNodeName = zk.create(zkRoot + REPLICA_NODE_NAME, myGRPCAddress.getBytes(),
                        Ids.OPEN_ACL_UNSAFE, CreateMode.EPHEMERAL_SEQUENTIAL);

                System.out.println("Мој чвор за избор: " + myNodeName);
                int tempIndex = myNodeName.indexOf(REPLICA_NODE_NAME) + REPLICA_NODE_NAME.length();
                this.myId = Integer.parseInt(myNodeName.substring(tempIndex));

                System.out.println("ID за избор = " + myId);

            } catch (KeeperException | InterruptedException e) {
                System.out.println("Грешка при конекцији на ZooKeeper: " + e.toString());
            }
        }
    }

    protected void initReplicatedLog(String logFileName, SnapshotHandler snapshotHandler) 
            throws FileNotFoundException {
        this.replicatedLog = new ReplicatedLog(logFileName, this, snapshotHandler, snapshotHandler);
    }

    public ReplicatedLog getReplicatedLog() {
        return replicatedLog;
    }

    protected void setLeader(List<String> nodeList) throws KeeperException, InterruptedException {
        myState = State.LEADER;
        setFollowersGRPCChannels(nodeList);
        
        // Лидер поставља Watcher на корен за праћење промена
        zk.getChildren(root, true);

        System.out.println("ЈА САМ ЛИДЕР!");
        
        // Покретање периодичне синхронизације follower-а
        startFollowerSyncCheck();
    }

    /**
     * Креира gRPC канале ка свим follower-има
     */
    protected void setFollowersGRPCChannels(List<String> nodeList) {
        Map<String, FollowerGRPCChannel> oldMap = followersChannelMap;
        followersChannelMap = new HashMap<>();

        for (int i = 1; i < nodeList.size(); i++) {
            String nodeName = nodeList.get(i);
            FollowerGRPCChannel followerChannel = oldMap.get(nodeName);
            
            try {
                if (followerChannel == null) {
                    byte[] b = zk.getData(root + "/" + nodeName, false, null);
                    String grpcConnection = new String(b);
                    String[] tokens = grpcConnection.split(":");
                    
                    ManagedChannel channel = ManagedChannelBuilder
                            .forAddress(tokens[0], Integer.parseInt(tokens[1]))
                            .usePlaintext()
                            .build();

                    ReplicatedLogServiceGrpc.ReplicatedLogServiceBlockingStub blockingStub = 
                            ReplicatedLogServiceGrpc.newBlockingStub(channel);
                    followerChannel = new FollowerGRPCChannel(nodeName, grpcConnection, blockingStub);
                }
                
                followersChannelMap.put(nodeName, followerChannel);

            } catch (KeeperException | InterruptedException e) {
                e.printStackTrace();
            }
        }
        oldMap.clear();
    }

    public void logAndReplicateCommandToFollowers(byte[] commandInBytes) throws IOException {
        replicatedLog.appendAndReplicate(commandInBytes);
    }

    /**
     * Репликује команду на све follower-е
     */
    @Override
    public void replicateOnFollowers(Long entryAtIndex, byte[] data) {
        LogEntry logEntry = LogEntry.newBuilder()
                .setEntryAtIndex(entryAtIndex)
                .setLogEntryData(ByteString.copyFrom(data))
                .build();

        for (FollowerGRPCChannel grpcChannel : followersChannelMap.values()) {
            try {
                LogResponse response = grpcChannel.getBlockingStub().appendLog(logEntry);
                
                if (response.getStatus() == LogStatus.LOG_HASNT_LAST_ENTRY) {
                    // Follower нема претходни улаз - треба му послати недостајуће
                    sendMissingEntries(grpcChannel, response.getLastEntryIndex(), entryAtIndex);
                } else if (response.getStatus() == LogStatus.LOG_OK) {
                    grpcChannel.setLastKnownLogIndex(entryAtIndex);
                    grpcChannel.setSynced(true);
                }
            } catch (Exception e) {
                System.err.println("Грешка при репликацији на " + grpcChannel.getGrpcAddress() + ": " + e.getMessage());
                grpcChannel.setSynced(false);
            }
        }
    }

    /**
     * Шаље недостајуће улазе follower-у
     */
    private void sendMissingEntries(FollowerGRPCChannel followerChannel, Long followerLastIndex, Long upToIndex) {
        System.out.println("Шаљем недостајуће улазе [" + (followerLastIndex + 1) + "-" + upToIndex + "] " +
                          "ка " + followerChannel.getGrpcAddress());
        
        List<byte[]> missingEntries = replicatedLog.getEntriesInRange(followerLastIndex + 1, upToIndex);
        
        long currentIndex = followerLastIndex + 1;
        for (byte[] entry : missingEntries) {
            LogEntry logEntry = LogEntry.newBuilder()
                    .setEntryAtIndex(currentIndex)
                    .setLogEntryData(ByteString.copyFrom(entry))
                    .build();
            
            try {
                LogResponse response = followerChannel.getBlockingStub().appendLog(logEntry);
                if (response.getStatus() != LogStatus.LOG_OK) {
                    System.err.println("Грешка при слању улаза " + currentIndex);
                    break;
                }
                currentIndex++;
            } catch (Exception e) {
                System.err.println("Грешка при слању недостајућих улаза: " + e.getMessage());
                break;
            }
        }
        
        followerChannel.setLastKnownLogIndex(currentIndex - 1);
        followerChannel.setSynced(currentIndex - 1 >= upToIndex);
    }

    /**
     * gRPC метода: Follower прима улаз од лидера
     */
    @Override
    public void appendLog(LogEntry request, StreamObserver<LogResponse> responseObserver) {
        byte[] commandBytes = request.getLogEntryData().toByteArray();
        Long entryIndex = request.getEntryAtIndex();
        LogResponse response;

        Long myLastIndex = replicatedLog.getLastLogEntryIndex();
        
        // Провера да ли follower има претходни улаз
        if (myLastIndex < (entryIndex - 1)) {
            // Нема претходни улаз - одбија и враћа свој последњи индекс
            response = LogResponse.newBuilder()
                    .setStatus(LogStatus.LOG_HASNT_LAST_ENTRY)
                    .setLastEntryIndex(myLastIndex)
                    .setEntryAtIndex(entryIndex)
                    .build();
            
            System.out.println("Недостаје претходни улаз. Мој последњи: " + myLastIndex + 
                              ", тражени: " + entryIndex);
        } else {
            try {
                replicatedLog.appendToLocalLog(commandBytes);

                // Извршавање команде у посебном thread-у
                commandThreadPoolExecutor.submit(() -> 
                    logCommandExecutor.executeReplicatedLogCommand(commandBytes));

                response = LogResponse.newBuilder()
                        .setStatus(LogStatus.LOG_OK)
                        .setEntryAtIndex(entryIndex)
                        .build();
                
                // Ажурирање времена синхронизације
                lastSyncTime = System.currentTimeMillis();

            } catch (IOException e) {
                response = LogResponse.newBuilder()
                        .setStatus(LogStatus.IO_ERROR)
                        .setEntryAtIndex(entryIndex)
                        .build();
            }
        }

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    /**
     * gRPC метода: Враћа информације о лидеру
     */
    @Override
    public void getLeaderInfo(LeaderRequest req, StreamObserver<LeaderInfo> response) {
        LeaderInfo leader;
        if (isLeader()) {
            leader = LeaderInfo.newBuilder()
                    .setImLeader(true)
                    .setHostnamePort(getMyGRPCAddress())
                    .setLastLogIndex(replicatedLog.getLastLogEntryIndex())
                    .build();
        } else {
            leader = LeaderInfo.newBuilder()
                    .setImLeader(false)
                    .setHostnamePort(leaderGRPCAddress != null ? leaderGRPCAddress : "")
                    .setLastLogIndex(replicatedLog.getLastLogEntryIndex())
                    .build();
        }
        response.onNext(leader);
        response.onCompleted();
    }

    /**
     * gRPC метода: Провера синхронизације follower-а
     */
    @Override
    public void checkSyncStatus(SyncStatusRequest request, StreamObserver<SyncStatusResponse> responseObserver) {
        Long followerLastIndex = request.getFollowerLastIndex();
        Long myLastIndex = replicatedLog.getLastLogEntryIndex();
        long lag = myLastIndex - followerLastIndex;
        
        SyncStatusResponse response = SyncStatusResponse.newBuilder()
                .setIsSynced(lag <= MAX_SYNC_LAG)
                .setLeaderLastIndex(myLastIndex)
                .setLagEntries(Math.max(0, lag))
                .build();
        
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    /**
     * gRPC метода: Шаље недостајуће улазе follower-у (streaming)
     */
    @Override
    public void requestMissingEntries(MissingEntriesRequest request, 
                                      StreamObserver<LogEntry> responseObserver) {
        Long fromIndex = request.getFromIndex();
        Long toIndex = request.getToIndex();
        
        List<byte[]> entries = replicatedLog.getEntriesInRange(fromIndex, toIndex);
        
        long currentIndex = fromIndex;
        for (byte[] entry : entries) {
            LogEntry logEntry = LogEntry.newBuilder()
                    .setEntryAtIndex(currentIndex)
                    .setLogEntryData(ByteString.copyFrom(entry))
                    .build();
            responseObserver.onNext(logEntry);
            currentIndex++;
        }
        
        responseObserver.onCompleted();
    }

    /**
     * Проверава да ли је follower синхронизован
     * ФИКСИРАНО: Сада користи STVARNI LAG од лидера, не само време
     */
    public boolean isFollowerSynced() {
        if (isLeader()) return true;
        
        // Ако нијесмо позиваш лидера, не можемо да знамо его статус
        if (leaderGRPCAddress == null) {
            // Функциони као fallback: провера времена
            long timeSinceSync = System.currentTimeMillis() - lastSyncTime;
            return timeSinceSync < SYNC_TIMEOUT_MS;
        }
        
        try {
            // Добиј информације од лидера
            String[] leaderParts = leaderGRPCAddress.split(":");
            ManagedChannel channel = ManagedChannelBuilder
                    .forAddress(leaderParts[0], Integer.parseInt(leaderParts[1]))
                    .usePlaintext()
                    .build();
            
            ReplicatedLogServiceGrpc.ReplicatedLogServiceBlockingStub stub = 
                    ReplicatedLogServiceGrpc.newBlockingStub(channel);
            
            LeaderInfo leaderInfo = stub.getLeaderInfo(LeaderRequest.newBuilder().build());
            channel.shutdown();
            
            // Провера STVARNOG lag-а
            long leaderLastIndex = leaderInfo.getLastLogIndex();
            long myLastIndex = replicatedLog.getLastLogEntryIndex();
            long lag = leaderLastIndex - myLastIndex;
            
            boolean synced = lag <= MAX_SYNC_LAG;
            
            if (synced) {
                lastSyncTime = System.currentTimeMillis();
            }
            
            return synced;
            
        } catch (Exception e) {
            // На грешку, провери време
            long timeSinceSync = System.currentTimeMillis() - lastSyncTime;
            return timeSinceSync < SYNC_TIMEOUT_MS;
        }
    }

    /**
     * Покреће периодичну проверу синхронизације follower-а (лидер)
     * И шаље heartbeat пингове за одржавање синхронизације
     */
    private void startFollowerSyncCheck() {
        if (!isLeader()) return;
        
        // 1. Periодички heartbeat - шаљи пинг свих follower-а
        syncScheduler.scheduleAtFixedRate(this::sendHeartbeatToFollowers, 
                                         500, 1000, TimeUnit.MILLISECONDS);
        
        // 2. Периодична синхронизација - проверява стање и шаље недостајуће улазе
        syncScheduler.scheduleAtFixedRate(this::checkAndSyncFollowers, 
                                         2, 3, TimeUnit.SECONDS);
    }

    /**
     * Шаље heartbeat пингове свим follower-има
     * Ово осигурава да су followерски живи и синхронизовани
     */
    private void sendHeartbeatToFollowers() {
        if (!isLeader()) return;
        
        long myLastIndex = replicatedLog.getLastLogEntryIndex();
        
        for (FollowerGRPCChannel channel : followersChannelMap.values()) {
            try {
                // Шаљи heartbeat са информацијама о лидеру
                LeaderInfo heartbeat = LeaderInfo.newBuilder()
                        .setImLeader(true)
                        .setHostnamePort(myGRPCAddress)
                        .setLastLogIndex(myLastIndex)
                        .build();
                
                // Овде би требало да додамо gRPC метод за heartbeat
                // За сада, користимо getLeaderInfo као heartbeat
                LeaderInfo response = channel.getBlockingStub()
                        .getLeaderInfo(LeaderRequest.newBuilder().build());
                
                // Ажурирање времена задњег контакта
                channel.setSynced(true);
                
            } catch (Exception e) {
                System.err.println("Heartbeat неуспешан ка " + channel.getGrpcAddress() + ": " + e.getMessage());
                channel.setSynced(false);
            }
        }
    }

    /**
     * Проверава и синхронизује follower-е - шаље недостајуће улазе
     */
    private void checkAndSyncFollowers() {
        if (!isLeader()) return;
        
        long myLastIndex = replicatedLog.getLastLogEntryIndex();
        
        for (FollowerGRPCChannel channel : followersChannelMap.values()) {
            try {
                // Добиј статус follower-а
                LeaderInfo info = channel.getBlockingStub()
                        .getLeaderInfo(LeaderRequest.newBuilder().build());
                
                long followerLastIndex = info.getLastLogIndex();
                long lag = myLastIndex - followerLastIndex;
                
                // Ако је follower позади, шаљи недостајуће улазе
                if (lag > 0) {
                    System.out.println("Follower " + channel.getGrpcAddress() + 
                                     " је позади " + lag + " улаза. Слање недостајућих улаза...");
                    
                    sendMissingEntries(channel, followerLastIndex, myLastIndex);
                } else {
                    // Follower је синхронизован
                    channel.setSynced(true);
                    channel.setLastKnownLogIndex(myLastIndex);
                }
                
            } catch (Exception e) {
                System.err.println("Грешка при синхронизацији " + channel.getGrpcAddress() + ": " + e.getMessage());
                channel.setSynced(false);
            }
        }
    }

    private void checkReplicaCandidate() throws KeeperException, InterruptedException {
        List<String> list = zk.getChildren(root, false);
        System.out.println("Укупно " + list.size() + " реплика за избор!");
        for (String node : list) {
            System.out.print("ЧВОР: " + node + ", ");
        }
        System.out.println();

        if (list.isEmpty()) {
            System.out.println("0 елемената? А ја???");
        } else {
            Collections.sort(list);
            int myIndex = -1;

            for (int i = 0; i < list.size(); i++) {
                Integer tempValue = Integer.parseInt(list.get(i).substring(REPLICA_NODE_SEQUENCE_INDEX));
                if (myId == tempValue) {
                    myIndex = i;
                    break;
                }
            }
            
            if (myIndex == 0) {
                System.out.println("Припрема за постављање лидера!");
                setLeader(list);
            } else {
                String totalLeader = list.get(0);
                byte[] b = zk.getData(root + "/" + totalLeader, false, null);
                leaderGRPCAddress = new String(b);

                int prevNodeIndex = myIndex - 1;
                while (true) {
                    String myNodeToWatch = list.get(prevNodeIndex);
                    Stat stat = zk.exists(root + "/" + myNodeToWatch, true);
                    
                    if (stat == null) {
                        if (prevNodeIndex == 0) {
                            setLeader(list);
                            break;
                        } else {
                            prevNodeIndex--;
                        }
                    } else {
                        System.out.println("Пратим чвор " + myNodeToWatch);
                        break;
                    }
                }
            }
        }
    }

    public void leaderElection() throws KeeperException, InterruptedException {
        checkReplicaCandidate();
    }

    @Override
    public void run() {
        while (running) {
            synchronized (zkNotifier) {
                try {
                    zkNotifier.wait();
                    System.out.println("Стигла нотификација промене конфигурације");
                    checkReplicaCandidate();
                } catch (InterruptedException | KeeperException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void start() {
        if (!running) {
            thread = new Thread(this, "Node");
            running = true;
            thread.start();
        }
    }

    public void stop() {
        Thread stopThread = thread;
        thread = null;
        running = false;
        if (stopThread != null) {
            stopThread.interrupt();
        }
        commandThreadPoolExecutor.shutdown();
        syncScheduler.shutdown();
        if (replicatedLog != null) {
            replicatedLog.close();
        }
    }

    public boolean isLeader() {
        return myState == State.LEADER;
    }

    public String getMyGRPCAddress() {
        return myGRPCAddress;
    }

    public String getLeaderGRPCAddress() {
        return leaderGRPCAddress;
    }
    
    public Long getLeaderLastLogIndex() {
        return leaderLastLogIndex;
    }
    
    public void setLeaderLastLogIndex(Long index) {
        this.leaderLastLogIndex = index;
    }
}
