package server.rmi;

import java.io.Serializable;

/**
 * Poll statistics data for RMI transmission.
 */
public class PollStatistics implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public String pollId;
    public String question;
    public boolean active;
    public boolean revealed;
    public int totalVotes;
    public int[] voteCounts;
    public String correctAnswer;
    public int connectedStudents;
    
    public PollStatistics() {}
}
