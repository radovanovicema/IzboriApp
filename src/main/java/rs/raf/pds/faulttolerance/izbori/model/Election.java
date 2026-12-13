package rs.raf.pds.faulttolerance.izbori.model;

import java.io.Serializable;
import java.util.*;

/**
 * Представља један изборни процес (парламентарни, председнички, локални)
 */
public class Election implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum ElectionType {
        LOCAL,
        PARLIAMENTARY,
        PRESIDENTIAL
    }
    
    private final String electionId;
    private final ElectionType type;
    private final int totalPollingStations;
    private final int controllersPerStation;
    private final List<Candidate> candidates;
    private final Map<Integer, Integer> registeredVotersPerStation; // stationId -> broj upisanih glasača
    
    public Election(String electionId, ElectionType type, int totalPollingStations, 
                    int controllersPerStation, List<Candidate> candidates,
                    Map<Integer, Integer> registeredVotersPerStation) {
        this.electionId = electionId;
        this.type = type;
        this.totalPollingStations = totalPollingStations;
        this.controllersPerStation = controllersPerStation;
        this.candidates = new ArrayList<>(candidates);
        this.registeredVotersPerStation = new HashMap<>(registeredVotersPerStation);
    }
    
    public String getElectionId() {
        return electionId;
    }
    
    public ElectionType getType() {
        return type;
    }
    
    public int getTotalPollingStations() {
        return totalPollingStations;
    }
    
    public int getControllersPerStation() {
        return controllersPerStation;
    }
    
    public List<Candidate> getCandidates() {
        return Collections.unmodifiableList(candidates);
    }
    
    public int getRegisteredVoters(int stationId) {
        return registeredVotersPerStation.getOrDefault(stationId, 0);
    }
    
    public int getTotalRegisteredVoters() {
        return registeredVotersPerStation.values().stream().mapToInt(Integer::intValue).sum();
    }
    
    public Map<Integer, Integer> getRegisteredVotersPerStation() {
        return Collections.unmodifiableMap(registeredVotersPerStation);
    }
}
