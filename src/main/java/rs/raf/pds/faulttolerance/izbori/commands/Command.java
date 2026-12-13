package rs.raf.pds.faulttolerance.izbori.commands;

import java.io.Serializable;

/**
 * Базна класа за све команде
 */
public abstract class Command implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public static final String CMD_REGISTER_ELECTION = "REGISTER_ELECTION";
    public static final String CMD_SUBMIT_VOTES = "SUBMIT_VOTES";
    
    public abstract String getType();
    
    /**
     * Серијализује команду у стринг за лог
     */
    public abstract String toLogString();
    
    /**
     * Парсира команду из стринга
     */
    public static Command fromLogString(String logLine) {
        if (logLine == null || logLine.isEmpty()) return null;
        
        String[] parts = logLine.split("\\|", 2);
        if (parts.length < 2) return null;
        
        String type = parts[0];
        String data = parts[1];
        
        switch (type) {
            case CMD_REGISTER_ELECTION:
                return RegisterElectionCommand.parse(data);
            case CMD_SUBMIT_VOTES:
                return SubmitVotesCommand.parse(data);
            default:
                return null;
        }
    }
}
