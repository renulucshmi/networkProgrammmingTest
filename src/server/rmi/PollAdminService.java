package server.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;

/**
 * RMI Remote interface for poll administration.
 * Enables distributed management of polls from remote locations.
 */
public interface PollAdminService extends Remote {
    
    /**
     * Create a new poll.
     * @return Poll ID of the created poll
     */
    String createPoll(String question, String[] options, int correctIndex, int timeoutSeconds) 
        throws RemoteException;
    
    /**
     * Start an existing poll.
     */
    boolean startPoll(String pollId) throws RemoteException;
    
    /**
     * End an active poll.
     */
    boolean endPoll(String pollId) throws RemoteException;
    
    /**
     * Reveal the correct answer.
     */
    boolean revealAnswer(String pollId) throws RemoteException;
    
    /**
     * Get current poll statistics.
     */
    PollStatistics getStatistics() throws RemoteException;
    
    /**
     * Get detailed results with individual student answers.
     */
    List<StudentAnswerData> getDetailedResults(String pollId) throws RemoteException;
    
    /**
     * Get list of connected students.
     */
    List<String> getConnectedStudents() throws RemoteException;
    
    /**
     * Get current poll information.
     */
    PollInfo getCurrentPoll() throws RemoteException;
    
    /**
     * Export results to CSV file on server.
     * @return File path where results were saved
     */
    String exportResultsToCSV(String pollId) throws RemoteException;
    
    /**
     * Check server health status.
     */
    ServerStatus getServerStatus() throws RemoteException;
}
