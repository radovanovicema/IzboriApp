package rs.raf.pds.faulttolerance.core;

import org.apache.zookeeper.WatchedEvent;
import org.apache.zookeeper.Watcher;
import org.apache.zookeeper.ZooKeeper;

import java.io.IOException;

/**
 * Основна класа за синхронизацију преко ZooKeeper-а
 */
public class SyncPrimitive implements Watcher {

    protected static ZooKeeper zk = null;
    protected static Object mutex = new Object();
    
    protected final Object zkNotifier;

    protected String root;

    public SyncPrimitive(String address) {
        this(address, null);
    }
    
    public SyncPrimitive(String address, Object zkNotifier) {
        this.zkNotifier = zkNotifier;
        
        if (zk == null) {
            try {
                System.out.println("Повезивање на ZooKeeper: " + address);
                zk = new ZooKeeper(address, 3000, this);
            } catch (IOException e) {
                System.out.println("Грешка при повезивању на ZooKeeper: " + e.getMessage());
                zk = null;
            }
        }
    }

    @Override
    public synchronized void process(WatchedEvent event) {
        System.out.println("ZooKeeper догађај: " + event.getType() + " - " + event.getPath());
        
        synchronized (mutex) {
            mutex.notify();
        }
        
        if (zkNotifier != null) {
            synchronized (zkNotifier) {
                zkNotifier.notify();
            }
        }
    }
    
    public ZooKeeper getZk() {
        return zk;
    }
    
    public void close() {
        if (zk != null) {
            try {
                zk.close();
            } catch (InterruptedException e) {
                System.err.println("Грешка при затварању ZooKeeper везе: " + e.getMessage());
            }
        }
    }
}
