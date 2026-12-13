package rs.raf.pds.faulttolerance.izbori.model;

import java.io.Serializable;

/**
 * Представља кандидата или изборну листу
 */
public class Candidate implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final int candidateId;
    private final String name;
    private final String party; // За парламентарне изборе - име странке/листе
    
    public Candidate(int candidateId, String name, String party) {
        this.candidateId = candidateId;
        this.name = name;
        this.party = party;
    }
    
    public int getCandidateId() {
        return candidateId;
    }
    
    public String getName() {
        return name;
    }
    
    public String getParty() {
        return party;
    }
    
    @Override
    public String toString() {
        return "Candidate{" +
                "id=" + candidateId +
                ", name='" + name + '\'' +
                ", party='" + party + '\'' +
                '}';
    }
}
