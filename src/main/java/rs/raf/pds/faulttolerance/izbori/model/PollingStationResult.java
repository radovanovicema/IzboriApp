package rs.raf.pds.faulttolerance.izbori.model;

import java.io.Serializable;
import java.util.*;

/**
 * Резултати гласања на једном изборном месту
 */
public class PollingStationResult implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum Status {
        NOT_SUBMITTED,          // Још нису унети резултати
        PENDING_VERIFICATION,   // Чека се верификација (унео један контролор)
        VERIFIED,               // Верификовано (подударање резултата већине контролора)
        REENTRY_REQUIRED,       // Потребан поновни унос
        BLOCKED                 // Забрањен даљи унос (више неуспешних покушаја)
    }
    
    private final String electionId;
    private final int stationId;
    private Status status;
    private int reentryAttempts;
    
    // Резултати унети од контролора (controllerId -> VoteEntry)
    private final Map<Integer, VoteEntry> controllerEntries;
    
    // Верификовани/коначни резултати
    private VoteEntry verifiedResult;
    
    public PollingStationResult(String electionId, int stationId) {
        this.electionId = electionId;
        this.stationId = stationId;
        this.status = Status.NOT_SUBMITTED;
        this.reentryAttempts = 0;
        this.controllerEntries = new HashMap<>();
        this.verifiedResult = null;
    }
    
    /**
     * Унос гласања
     */
    public static class VoteEntry implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private final int controllerId;
        private final int totalVoters;
        private final int invalidBallots;
        private final Map<Integer, Integer> votesByCandidateId; // candidateId -> broj glasova
        private final long timestamp;
        
        public VoteEntry(int controllerId, int totalVoters, int invalidBallots, 
                        Map<Integer, Integer> votesByCandidateId) {
            this.controllerId = controllerId;
            this.totalVoters = totalVoters;
            this.invalidBallots = invalidBallots;
            this.votesByCandidateId = new HashMap<>(votesByCandidateId);
            this.timestamp = System.currentTimeMillis();
        }
        
        public int getControllerId() {
            return controllerId;
        }
        
        public int getTotalVoters() {
            return totalVoters;
        }
        
        public int getInvalidBallots() {
            return invalidBallots;
        }
        
        public int getValidBallots() {
            return totalVoters - invalidBallots;
        }
        
        public Map<Integer, Integer> getVotesByCandidateId() {
            return Collections.unmodifiableMap(votesByCandidateId);
        }
        
        public int getVotesForCandidate(int candidateId) {
            return votesByCandidateId.getOrDefault(candidateId, 0);
        }
        
        public int getTotalCandidateVotes() {
            return votesByCandidateId.values().stream().mapToInt(Integer::intValue).sum();
        }
        
        public long getTimestamp() {
            return timestamp;
        }
        
        /**
         * Проверава да ли је унос валидан (укупан број гласова == важећи листићи)
         */
        public boolean isValid() {
            return getTotalCandidateVotes() == getValidBallots();
        }
        
        /**
         * Проверава да ли се два уноса поклапају
         */
        public boolean matches(VoteEntry other) {
            if (other == null) return false;
            if (this.totalVoters != other.totalVoters) return false;
            if (this.invalidBallots != other.invalidBallots) return false;
            return this.votesByCandidateId.equals(other.votesByCandidateId);
        }
        
        @Override
        public String toString() {
            return "VoteEntry{" +
                    "controller=" + controllerId +
                    ", voters=" + totalVoters +
                    ", invalid=" + invalidBallots +
                    ", votes=" + votesByCandidateId +
                    '}';
        }
    }
    
    // Getters
    public String getElectionId() {
        return electionId;
    }
    
    public int getStationId() {
        return stationId;
    }
    
    public Status getStatus() {
        return status;
    }
    
    public void setStatus(Status status) {
        this.status = status;
    }
    
    public int getReentryAttempts() {
        return reentryAttempts;
    }
    
    public void incrementReentryAttempts() {
        this.reentryAttempts++;
    }
    
    public void resetForReentry() {
        this.controllerEntries.clear();
        this.status = Status.REENTRY_REQUIRED;
    }
    
    public Map<Integer, VoteEntry> getControllerEntries() {
        return Collections.unmodifiableMap(controllerEntries);
    }
    
    public void addControllerEntry(VoteEntry entry) {
        controllerEntries.put(entry.getControllerId(), entry);
    }
    
    public int getControllerEntriesCount() {
        return controllerEntries.size();
    }
    
    public VoteEntry getVerifiedResult() {
        return verifiedResult;
    }
    
    public void setVerifiedResult(VoteEntry verifiedResult) {
        this.verifiedResult = verifiedResult;
        this.status = Status.VERIFIED;
    }
    
    /**
     * Проналази унос који се поклапа код већине контролора
     * @param totalControllers укупан број контролора потребан за верификацију
     * @return унос ако постоји већинско слагање, null иначе
     */
    public VoteEntry findMajorityEntry(int totalControllers) {
        if (controllerEntries.size() < totalControllers) {
            return null; // Нема довољно уноса
        }
        
        int majority = totalControllers / 2 + 1;
        
        // Провера да ли постоји унос који има подршку већине
        for (VoteEntry entry : controllerEntries.values()) {
            int matchCount = 0;
            for (VoteEntry other : controllerEntries.values()) {
                if (entry.matches(other)) {
                    matchCount++;
                }
            }
            if (matchCount >= majority) {
                return entry;
            }
        }
        
        return null;
    }
}
