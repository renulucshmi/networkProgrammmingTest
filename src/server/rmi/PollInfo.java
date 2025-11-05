package server.rmi;

import java.io.Serializable;

/**
 * Poll information for RMI transmission.
 */
public class PollInfo implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public String pollId;
    public String question;
    public String[] options;
    public boolean active;
    public boolean revealed;
    public int correctIndex;
    
    public PollInfo() {}
}
