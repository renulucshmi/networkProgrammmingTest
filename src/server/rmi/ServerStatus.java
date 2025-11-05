package server.rmi;

import java.io.Serializable;

/**
 * Server status information for RMI transmission.
 */
public class ServerStatus implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public boolean running;
    public int connectedStudents;
    public int tcpPort;
    public int httpPort;
    public long uptimeMillis;
    public String currentPollId;
    
    public ServerStatus() {}
}
