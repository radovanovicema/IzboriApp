package rs.raf.pds.faulttolerance.core;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Унапређена имплементација репликованог лога са подршком за:
 * - Snapshot механизам (снимање стања)
 * - Опоравак од лога/snapshot-а при рестарту
 * - Слање недостајућих улаза follower-има
 */
public class ReplicatedLog {

    public static interface LogReplicator {
        void replicateOnFollowers(Long entryAtIndex, byte[] data);
    }
    
    public static interface SnapshotProvider {
        /**
         * Враћа тренутно стање апликације за снимање у snapshot
         */
        byte[] createSnapshot();
        
        /**
         * Примењује snapshot - враћа апликацију у сачувано стање
         */
        void applySnapshot(byte[] snapshotData);
    }
    
    public static interface CommandApplier {
        /**
         * Примењује команду из лога на стање апликације
         */
        void applyLogCommand(byte[] commandData);
    }

    private Long lastLogEntryIndex = 0L;
    private final LogReplicator leaderReplicaNode;
    private final SnapshotProvider snapshotProvider;
    private final CommandApplier commandApplier;
    
    private final String logFileName;
    private final String snapshotFileName;
    private DataOutputStream logDos;
    private FileOutputStream logFs;
    // Compatibility: text-mode WAL like PDS-FT1 classroom project
    private OutputStreamWriter logWriter;
    private boolean useTextLog = false;
    
    // Меморија лога за брзи приступ при репликацији
    private final List<byte[]> logEntries = new ArrayList<>();
    
    // Параметри за snapshot
    private static final int SNAPSHOT_INTERVAL = 100; // На сваких 100 улаза прави snapshot
    private Long lastSnapshotIndex = 0L;
    
    // За трекирање када је логирана последња операција (за heartbeat)
    private volatile long lastLogWriteTime = System.currentTimeMillis();
    
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    
    public ReplicatedLog(String logFileName, LogReplicator node, 
                         SnapshotProvider snapshotProvider, CommandApplier commandApplier) throws FileNotFoundException {
        this.leaderReplicaNode = node;
        this.snapshotProvider = snapshotProvider;
        this.commandApplier = commandApplier;
        this.logFileName = logFileName;
        this.snapshotFileName = logFileName + ".snapshot";

        // Compatibility mode: check system property or env var
        String prop = System.getProperty("pds.useTextLog");
        if (prop == null || prop.isEmpty()) prop = System.getenv("USE_TEXT_LOG");
        if (prop != null && (prop.equals("1") || prop.equalsIgnoreCase("true"))) {
            this.useTextLog = true;
        }

        // Иницијализација при старту
        initializeFromPersistentStorage();

        // Отварање лога за писање (append mode)
        this.logFs = new FileOutputStream(logFileName, true);
        if (useTextLog) {
            this.logWriter = new OutputStreamWriter(logFs);
        } else {
            this.logDos = new DataOutputStream(logFs);
        }
    }
    
    /**
     * Иницијализује стање сервера из постојећег snapshot-а и лога
     */
    private void initializeFromPersistentStorage() {
        try {
            // 1. Прво учитај snapshot ако постоји
            File snapshotFile = new File(snapshotFileName);
            if (snapshotFile.exists() && snapshotFile.length() > 0) {
                loadSnapshot();
            }
            
            // 2. Затим примени све улазе из лога након snapshot-а
            File logFile = new File(logFileName);
            if (logFile.exists() && logFile.length() > 0) {
                replayLog();
            }
            
            System.out.println("Иницијализација завршена. Последњи индекс лога: " + lastLogEntryIndex);
            
        } catch (Exception e) {
            System.err.println("Грешка при иницијализацији из трајне меморије: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Учитава snapshot са диска
     */
    private void loadSnapshot() throws IOException {
        try (DataInputStream dis = new DataInputStream(new FileInputStream(snapshotFileName))) {
            lastSnapshotIndex = dis.readLong();
            int snapshotLength = dis.readInt();
            byte[] snapshotData = new byte[snapshotLength];
            dis.readFully(snapshotData);
            
            if (snapshotProvider != null) {
                snapshotProvider.applySnapshot(snapshotData);
            }
            
            lastLogEntryIndex = lastSnapshotIndex;
            System.out.println("Snapshot учитан. Индекс: " + lastSnapshotIndex);
        }
    }
    
    /**
     * Поновно пролази кроз лог и примењује команде
     * 
     * BINARY WAL FORMAT:
     * [INDEX:8B][LENGTH:4B][DATA:variableB]...
     * 
     * Индекси морају бити последователни и почињу од 1.
     */
    private void replayLog() throws IOException {
        if (useTextLog) {
            long entriesApplied = 0;
            long entryIndex = 0;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(logFileName)))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    entryIndex++;
                    byte[] commandBytes = line.getBytes();

                    // Ensure list capacity
                    while (logEntries.size() < entryIndex) logEntries.add(null);
                    logEntries.set((int)(entryIndex - 1), commandBytes);

                    if (entryIndex <= lastSnapshotIndex) continue;

                    if (commandApplier != null) {
                        try {
                            commandApplier.applyLogCommand(commandBytes);
                            entriesApplied++;
                        } catch (Exception e) {
                            System.err.println("Грешка при примени команде на индексу " + entryIndex + ": " + e.getMessage());
                        }
                    }
                    lastLogEntryIndex = entryIndex;
                }
            }
            System.out.println("Репроизвођење (text) лога завршено. Примењено " + entriesApplied + " команди.");
        } else {
            try (DataInputStream dis = new DataInputStream(new FileInputStream(logFileName))) {
                long entriesApplied = 0;
                long entryIndex = 0;

                while (dis.available() > 0) {
                    try {
                        long expectedIndex = dis.readLong();
                        int dataLength = dis.readInt();

                        if (dataLength < 0 || dataLength > 10_000_000) {
                            System.err.println("Невалидна дужина улаза на индексу " + expectedIndex + ": " + dataLength + " bytes. Прекидање replay-а.");
                            break;
                        }

                        byte[] commandBytes = new byte[dataLength];
                        dis.readFully(commandBytes);

                        entryIndex = expectedIndex;

                        while (logEntries.size() < entryIndex) {
                            logEntries.add(null);
                        }
                        logEntries.set((int)(entryIndex - 1), commandBytes);

                        if (entryIndex <= lastSnapshotIndex) continue;

                        if (commandApplier != null) {
                            try {
                                commandApplier.applyLogCommand(commandBytes);
                                entriesApplied++;
                            } catch (Exception e) {
                                System.err.println("Грешка при примени команде на индексу " + entryIndex + ": " + e.getMessage());
                            }
                        }

                        lastLogEntryIndex = entryIndex;

                    } catch (EOFException e) {
                        break;
                    }
                }

                System.out.println("Репроизвођење (binary) лога завршено. Примењено " + entriesApplied + " команди (укупно улаза у лог: " + lastLogEntryIndex + ").");
            }
        }
    }
    
    /**
     * Додаје улаз у лог и репликује га на follower-е (за лидера)
     */
    public synchronized void appendAndReplicate(byte[] commandBytes) throws IOException {
        lock.writeLock().lock();
        try {
            Long newIndex = appendToLocalLog(commandBytes);
            leaderReplicaNode.replicateOnFollowers(newIndex, commandBytes);
            
            // Провера да ли треба направити snapshot
            checkAndCreateSnapshot();
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * Додаје улаз само у локални лог (за follower-е или интерну употребу)
     * 
     * BINARY WAL FORMAT:
     * [INDEX:8B][LENGTH:4B][DATA:variableB]
     */
    public Long appendToLocalLog(byte[] data) throws IOException {
        lock.writeLock().lock();
        try {
            ++lastLogEntryIndex;
            logEntries.add(data);
            if (useTextLog) {
                String line = new String(data);
                logWriter.write(line);
                logWriter.write(System.lineSeparator());
                logWriter.flush();
                logFs.getFD().sync();
            } else {
                // Запиши у WAL формату: INDEX (8B) | LENGTH (4B) | DATA (variable)
                logDos.writeLong(lastLogEntryIndex);      // Index - 8 bytes
                logDos.writeInt(data.length);              // Data length - 4 bytes  
                logDos.write(data);                        // Actual data
                logDos.flush();
                logFs.getFD().sync();
            }
            
            lastLogWriteTime = System.currentTimeMillis();
            
            System.out.println("Log #" + lastLogEntryIndex + ": " + data.length + " bytes");
            
            return lastLogEntryIndex;
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * Проверава да ли follower има претходни улаз и враћа одговарајући статус
     */
    public boolean hasEntryAt(Long index) {
        lock.readLock().lock();
        try {
            return index <= lastLogEntryIndex;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * Враћа улаз на датом индексу
     */
    public byte[] getEntryAt(Long index) {
        lock.readLock().lock();
        try {
            if (index < 1 || index > logEntries.size()) {
                return null;
            }
            return logEntries.get((int)(index - 1));
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * Враћа све улазе од датог индекса до краја
     */
    public List<byte[]> getEntriesFrom(Long fromIndex) {
        lock.readLock().lock();
        try {
            List<byte[]> entries = new ArrayList<>();
            if (fromIndex < 1) fromIndex = 1L;
            
            for (long i = fromIndex; i <= logEntries.size(); i++) {
                entries.add(logEntries.get((int)(i - 1)));
            }
            return entries;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * Враћа улазе у датом опсегу
     */
    public List<byte[]> getEntriesInRange(Long fromIndex, Long toIndex) {
        lock.readLock().lock();
        try {
            List<byte[]> entries = new ArrayList<>();
            if (fromIndex < 1) fromIndex = 1L;
            if (toIndex > logEntries.size()) toIndex = (long) logEntries.size();
            
            for (long i = fromIndex; i <= toIndex; i++) {
                entries.add(logEntries.get((int)(i - 1)));
            }
            return entries;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * Провера и креирање snapshot-а ако је потребно
     */
    private void checkAndCreateSnapshot() {
        if (lastLogEntryIndex - lastSnapshotIndex >= SNAPSHOT_INTERVAL) {
            createSnapshot();
        }
    }
    
    /**
     * Креира snapshot тренутног стања
     */
    public void createSnapshot() {
        if (snapshotProvider == null) return;
        
        lock.writeLock().lock();
        try {
            byte[] snapshotData = snapshotProvider.createSnapshot();
            
            try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(snapshotFileName))) {
                dos.writeLong(lastLogEntryIndex);
                dos.writeInt(snapshotData.length);
                dos.write(snapshotData);
                dos.flush();
            }
            
            lastSnapshotIndex = lastLogEntryIndex;
            System.out.println("Snapshot креиран на индексу: " + lastSnapshotIndex);
            
            // Скраћивање лог фајла - обучити улазе до snapshot-а
            truncateLogAfterSnapshot();
            
        } catch (Exception e) {
            System.err.println("Грешка при креирању snapshot-а: " + e.getMessage());
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * Скраћује лог фајл - бришиће улазе до последњег snapshot-а
     * Чува само улазе после snapshot индекса
     */
    private void truncateLogAfterSnapshot() {
        try {
            // Затвори тренутне stream-ове
            if (logWriter != null) logWriter.close();
            if (logDos != null) logDos.close();
            if (logFs != null) logFs.close();
            
            String tmpFileName = logFileName + ".tmp";
            
            // Прочитај лог и запиши само улазе после snapshot-а
            if (useTextLog) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(logFileName)));
                     BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(tmpFileName)))) {
                    String line;
                    long idx = 0;
                    while ((line = reader.readLine()) != null) {
                        idx++;
                        if (idx > lastSnapshotIndex) {
                            writer.write(line);
                            writer.write(System.lineSeparator());
                        }
                    }
                    writer.flush();
                }
            } else {
                try (DataInputStream dis = new DataInputStream(new FileInputStream(logFileName));
                     DataOutputStream dos = new DataOutputStream(new FileOutputStream(tmpFileName))) {
                    
                    while (dis.available() > 0) {
                        try {
                            long entryIndex = dis.readLong();
                            int dataLength = dis.readInt();
                            byte[] data = new byte[dataLength];
                            dis.readFully(data);
                            
                            // Задржи само улазе после snapshot-а
                            if (entryIndex > lastSnapshotIndex) {
                                dos.writeLong(entryIndex);
                                dos.writeInt(dataLength);
                                dos.write(data);
                            }
                        } catch (EOFException e) {
                            break;
                        }
                    }
                    
                    dos.flush();
                }
            }
            
            // Замене стари лог новим
            Files.move(Paths.get(tmpFileName), Paths.get(logFileName), 
                      StandardCopyOption.REPLACE_EXISTING);
            
            System.out.println("Лог скраћен: задржани улази након индекса " + lastSnapshotIndex);
            
        } catch (Exception e) {
            System.err.println("Грешка при скраћивању лога: " + e.getMessage());
        } finally {
            // Поново отвори лог за даљи рад
            try {
                this.logFs = new FileOutputStream(logFileName, true);
                if (useTextLog) {
                    this.logWriter = new OutputStreamWriter(logFs);
                    this.logDos = null;
                } else {
                    this.logDos = new DataOutputStream(logFs);
                    this.logWriter = null;
                }
            } catch (FileNotFoundException e) {
                System.err.println("Грешка при поновном отварању лога: " + e.getMessage());
            }
        }
    }
    
    public Long getLastLogEntryIndex() {
        lock.readLock().lock();
        try {
            return lastLogEntryIndex;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    public Long getLastSnapshotIndex() {
        return lastSnapshotIndex;
    }
    
    /**
     * Враћа време задње логиране операције (користи се за heartbeat)
     */
    public long getLastLogWriteTime() {
        return lastLogWriteTime;
    }
    
    /**
     * Проверава да ли је follower синхронизован са лидером
     * (има све улазе до одређеног прага)
     */
    public boolean isSyncedWithLeader(Long leaderLastIndex, int maxLag) {
        lock.readLock().lock();
        try {
            return (leaderLastIndex - lastLogEntryIndex) <= maxLag;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    public void close() {
        try {
            if (logWriter != null) logWriter.close();
            if (logFs != null) logFs.close();
        } catch (IOException e) {
            System.err.println("Грешка при затварању лога: " + e.getMessage());
        }
    }
}
