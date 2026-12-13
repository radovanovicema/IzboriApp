package rs.raf.pds.faulttolerance.izbori.commands;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import rs.raf.pds.faulttolerance.izbori.model.*;
import rs.raf.pds.faulttolerance.izbori.model.Election.ElectionType;

import java.util.*;

/**
 * Команда за регистрацију нових избора
 */
public class RegisterElectionCommand extends Command {
    private static final long serialVersionUID = 1L;
    private static final Gson gson = new GsonBuilder().create();
    
    private final String electionId;
    private final ElectionType type;
    private final int totalPollingStations;
    private final int controllersPerStation;
    private final List<Candidate> candidates;
    private final Map<Integer, Integer> registeredVotersPerStation;
    
    public RegisterElectionCommand(String electionId, ElectionType type, 
                                   int totalPollingStations, int controllersPerStation,
                                   List<Candidate> candidates, 
                                   Map<Integer, Integer> registeredVotersPerStation) {
        this.electionId = electionId;
        this.type = type;
        this.totalPollingStations = totalPollingStations;
        this.controllersPerStation = controllersPerStation;
        this.candidates = new ArrayList<>(candidates);
        this.registeredVotersPerStation = new HashMap<>(registeredVotersPerStation);
    }
    
    @Override
    public String getType() {
        return CMD_REGISTER_ELECTION;
    }
    
    @Override
    public String toLogString() {
        // Серијализација у JSON за комплексније податке
        ElectionData data = new ElectionData();
        data.electionId = electionId;
        data.type = type.name();
        data.totalPollingStations = totalPollingStations;
        data.controllersPerStation = controllersPerStation;
        data.candidates = candidates;
        data.registeredVotersPerStation = registeredVotersPerStation;
        
        return CMD_REGISTER_ELECTION + "|" + gson.toJson(data);
    }
    
    public static RegisterElectionCommand parse(String data) {
        try {
            ElectionData ed = gson.fromJson(data, ElectionData.class);
            return new RegisterElectionCommand(
                ed.electionId,
                ElectionType.valueOf(ed.type),
                ed.totalPollingStations,
                ed.controllersPerStation,
                ed.candidates,
                ed.registeredVotersPerStation
            );
        } catch (Exception e) {
            System.err.println("Грешка при парсирању RegisterElectionCommand: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Креира Election објекат из ове команде
     */
    public Election toElection() {
        return new Election(electionId, type, totalPollingStations, 
                           controllersPerStation, candidates, registeredVotersPerStation);
    }
    
    // Getters
    public String getElectionId() {
        return electionId;
    }
    
    public ElectionType getElectionType() {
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
    
    public Map<Integer, Integer> getRegisteredVotersPerStation() {
        return Collections.unmodifiableMap(registeredVotersPerStation);
    }
    
    // Помоћна класа за JSON серијализацију
    private static class ElectionData {
        String electionId;
        String type;
        int totalPollingStations;
        int controllersPerStation;
        List<Candidate> candidates;
        Map<Integer, Integer> registeredVotersPerStation;
    }
}
