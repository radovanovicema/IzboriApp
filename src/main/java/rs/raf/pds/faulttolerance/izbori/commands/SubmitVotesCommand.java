package rs.raf.pds.faulttolerance.izbori.commands;

import java.util.*;

/**
 * Команда за подношење резултата гласања
 */
public class SubmitVotesCommand extends Command {
    private static final long serialVersionUID = 1L;
    
    private final String electionId;
    private final int stationId;
    private final int controllerId;
    private final int totalVoters;
    private final int invalidBallots;
    private final Map<Integer, Integer> votesByCandidateId;
    
    public SubmitVotesCommand(String electionId, int stationId, int controllerId,
                              int totalVoters, int invalidBallots, 
                              Map<Integer, Integer> votesByCandidateId) {
        this.electionId = electionId;
        this.stationId = stationId;
        this.controllerId = controllerId;
        this.totalVoters = totalVoters;
        this.invalidBallots = invalidBallots;
        this.votesByCandidateId = new HashMap<>(votesByCandidateId);
    }
    
    @Override
    public String getType() {
        return CMD_SUBMIT_VOTES;
    }
    
    @Override
    public String toLogString() {
        StringBuilder sb = new StringBuilder();
        sb.append(CMD_SUBMIT_VOTES).append("|");
        sb.append(electionId).append(";");
        sb.append(stationId).append(";");
        sb.append(controllerId).append(";");
        sb.append(totalVoters).append(";");
        sb.append(invalidBallots).append(";");
        
        // Формат гласова: candidateId1:votes1,candidateId2:votes2,...
        StringJoiner votesJoiner = new StringJoiner(",");
        for (Map.Entry<Integer, Integer> entry : votesByCandidateId.entrySet()) {
            votesJoiner.add(entry.getKey() + ":" + entry.getValue());
        }
        sb.append(votesJoiner.toString());
        
        return sb.toString();
    }
    
    public static SubmitVotesCommand parse(String data) {
        try {
            String[] parts = data.split(";");
            if (parts.length < 6) return null;
            
            String electionId = parts[0];
            int stationId = Integer.parseInt(parts[1]);
            int controllerId = Integer.parseInt(parts[2]);
            int totalVoters = Integer.parseInt(parts[3]);
            int invalidBallots = Integer.parseInt(parts[4]);
            
            Map<Integer, Integer> votes = new HashMap<>();
            if (parts.length > 5 && !parts[5].isEmpty()) {
                String[] voteParts = parts[5].split(",");
                for (String votePart : voteParts) {
                    String[] voteEntry = votePart.split(":");
                    if (voteEntry.length == 2) {
                        votes.put(Integer.parseInt(voteEntry[0]), Integer.parseInt(voteEntry[1]));
                    }
                }
            }
            
            return new SubmitVotesCommand(electionId, stationId, controllerId, 
                                         totalVoters, invalidBallots, votes);
        } catch (Exception e) {
            System.err.println("Грешка при парсирању SubmitVotesCommand: " + e.getMessage());
            return null;
        }
    }
    
    // Getters
    public String getElectionId() {
        return electionId;
    }
    
    public int getStationId() {
        return stationId;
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
    
    public Map<Integer, Integer> getVotesByCandidateId() {
        return Collections.unmodifiableMap(votesByCandidateId);
    }
}
