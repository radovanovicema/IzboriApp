package rs.raf.pds.faulttolerance.core;

import rs.raf.pds.faulttolerance.gRPC.ReplicatedLogServiceGrpc;

/**
 * Класа која чува gRPC канал ка follower-у
 * Прати синхронизацију и стање connectивности
 */
public class FollowerGRPCChannel {
    
    private final String nodeName;
    private final String grpcAddress;
    private final ReplicatedLogServiceGrpc.ReplicatedLogServiceBlockingStub blockingStub;
    private Long lastKnownLogIndex = 0L;
    private boolean isSynced = false;
    
    // Време задњег успешног контакта (heartbeat или replikacija)
    private volatile long lastSyncTime = System.currentTimeMillis();
    
    public FollowerGRPCChannel(String nodeName, String grpcAddress, 
                               ReplicatedLogServiceGrpc.ReplicatedLogServiceBlockingStub blockingStub) {
        this.nodeName = nodeName;
        this.grpcAddress = grpcAddress;
        this.blockingStub = blockingStub;
        this.lastSyncTime = System.currentTimeMillis();
    }
    
    public String getNodeName() {
        return nodeName;
    }
    
    public String getGrpcAddress() {
        return grpcAddress;
    }
    
    public ReplicatedLogServiceGrpc.ReplicatedLogServiceBlockingStub getBlockingStub() {
        return blockingStub;
    }
    
    public Long getLastKnownLogIndex() {
        return lastKnownLogIndex;
    }
    
    public void setLastKnownLogIndex(Long lastKnownLogIndex) {
        this.lastKnownLogIndex = lastKnownLogIndex;
        updateLastSyncTime();
    }
    
    public boolean isSynced() {
        return isSynced;
    }
    
    public void setSynced(boolean synced) {
        isSynced = synced;
        if (synced) {
            updateLastSyncTime();
        }
    }
    
    /**
     * Враћа време задњег успешног контакта
     */
    public long getLastSyncTime() {
        return lastSyncTime;
    }
    
    /**
     * Ажурира време задњег успешног контакта
     */
    public void updateLastSyncTime() {
        this.lastSyncTime = System.currentTimeMillis();
    }
    
    /**
     * Проверава да ли је follower синхронизован у разумном временском року
     */
    public boolean isRecentlySynced(long timeoutMs) {
        long timeSinceSync = System.currentTimeMillis() - lastSyncTime;
        return timeSinceSync < timeoutMs;
    }
}
