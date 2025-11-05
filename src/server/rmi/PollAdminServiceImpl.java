package server.rmi;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import server.Models.Poll;
import server.Models.Student;
import server.PollManager;
import server.SerializationManager;

/**
 * Implementation of RMI Poll Administration Service.
 * Extends UnicastRemoteObject to enable RMI functionality.
 * 
 * This class provides remote administration capabilities for the polling system,
 * allowing instructors to manage polls from different machines over the network.
 * Uses Java RMI (Remote Method Invocation) to expose methods that can be called
 * remotely as if they were local method calls.
 */
public class PollAdminServiceImpl extends UnicastRemoteObject implements PollAdminService {
    
    // Required for Java serialization of remote objects
    private static final long serialVersionUID = 1L;
    
    // Reference to the poll management system
    private final PollManager pollManager;
    
    // Thread-safe map of all connected students
    private final ConcurrentHashMap<String, Student> students;
    
    // Manager for saving/loading poll state to disk
    private final SerializationManager serializationManager;
    
    // Server start time for calculating uptime
    private final long startTime;
    
    // TCP port for student connections
    private final int tcpPort;
    
    // HTTP port for web dashboard
    private final int httpPort;
    
    /**
     * Constructor: Initialize the RMI service with server components.
     * 
     * @param pollManager - Manages poll lifecycle (create, start, end, reveal)
     * @param students - Thread-safe map of connected students
     * @param tcpPort - Port where TCP server accepts student connections
     * @param httpPort - Port where HTTP dashboard is accessible
     * @throws RemoteException if RMI initialization fails
     */
    public PollAdminServiceImpl(PollManager pollManager, 
                               ConcurrentHashMap<String, Student> students,
                               int tcpPort,
                               int httpPort) throws RemoteException {
        super(); // Export this object to make it available for remote calls
        this.pollManager = pollManager;
        this.students = students;
        this.serializationManager = new SerializationManager();
        this.startTime = System.currentTimeMillis();
        this.tcpPort = tcpPort;
        this.httpPort = httpPort;
    }
    
    /**
     * Remotely create a new poll with specified parameters.
     * 
     * This method allows remote clients to create polls without direct access
     * to the server console. The poll is created but not automatically started.
     * 
     * @param question - The poll question text
     * @param options - Array of answer choices (e.g., ["A", "B", "C", "D"])
     * @param correctIndex - Index of the correct answer (0-based)
     * @param timeoutSeconds - Time limit for students to answer (in seconds)
     * @return The unique ID of the created poll
     * @throws RemoteException if poll creation fails or network error occurs
     */
    @Override
    public String createPoll(String question, String[] options, int correctIndex, int timeoutSeconds) 
            throws RemoteException {
        try {
            // Delegate to PollManager to create the poll
            Poll poll = pollManager.createPoll(question, options, correctIndex, timeoutSeconds);
            System.out.println("[RMI] Poll created remotely: " + poll.id);
            return poll.id;
        } catch (Exception e) {
            // Wrap any exception in RemoteException for RMI protocol
            throw new RemoteException("Failed to create poll", e);
        }
    }
    
    /**
     * Remotely start an existing poll by its ID.
     * 
     * Starting a poll makes it active for students to submit answers.
     * Only the current poll can be started.
     * 
     * @param pollId - The ID of the poll to start
     * @return true if poll was started successfully, false otherwise
     * @throws RemoteException if network error occurs
     */
    @Override
    public boolean startPoll(String pollId) throws RemoteException {
        try {
            Poll current = pollManager.getCurrentPoll();
            if (current != null && current.id.equals(pollId)) {
                pollManager.startPoll();
                System.out.println("[RMI] Poll started remotely: " + pollId);
                return true;
            }
            return false;
        } catch (Exception e) {
            throw new RemoteException("Failed to start poll", e);
        }
    }
    
    /**
     * Remotely end an active poll.
     * 
     * Ending a poll prevents students from submitting new answers.
     * The poll results are preserved but no new votes are accepted.
     * 
     * @param pollId - The ID of the poll to end
     * @return true if poll was ended successfully, false otherwise
     * @throws RemoteException if network error occurs
     */
    @Override
    public boolean endPoll(String pollId) throws RemoteException {
        try {
            Poll current = pollManager.getCurrentPoll();
            if (current != null && current.id.equals(pollId)) {
                pollManager.endPoll();
                System.out.println("[RMI] Poll ended remotely: " + pollId);
                return true;
            }
            return false;
        } catch (Exception e) {
            throw new RemoteException("Failed to end poll", e);
        }
    }
    
    /**
     * Remotely reveal the correct answer of a poll.
     * 
     * After revealing, students can see whether their answer was correct.
     * The instructor dashboard also color-codes student responses.
     * 
     * @param pollId - The ID of the poll whose answer to reveal
     * @return true if answer was revealed successfully, false otherwise
     * @throws RemoteException if network error occurs
     */
    @Override
    public boolean revealAnswer(String pollId) throws RemoteException {
        try {
            Poll current = pollManager.getCurrentPoll();
            if (current != null && current.id.equals(pollId)) {
                pollManager.revealAnswer();
                System.out.println("[RMI] Answer revealed remotely: " + pollId);
                return true;
            }
            return false;
        } catch (Exception e) {
            throw new RemoteException("Failed to reveal answer", e);
        }
    }
    
    /**
     * Get comprehensive statistics about the current poll.
     * 
     * Returns aggregated data including vote counts, total voters,
     * connected students, and poll status (active/revealed).
     * 
     * @return PollStatistics object containing all poll metrics
     * @throws RemoteException if network error occurs
     */
    @Override
    public PollStatistics getStatistics() throws RemoteException {
        try {
            Poll current = pollManager.getCurrentPoll();
            PollStatistics stats = new PollStatistics();
            
            if (current != null) {
                // Basic poll information
                stats.pollId = current.id;
                stats.question = current.question;
                stats.active = current.active;
                stats.revealed = current.revealed;
                stats.totalVotes = current.getTotalVotes();
                
                // Only show correct answer after reveal
                stats.correctAnswer = current.revealed ? current.getCorrectChoice() : null;
                stats.connectedStudents = students.size();
                
                // Count votes for each option (A, B, C, D, etc.)
                stats.voteCounts = new int[current.options.length];
                for (int i = 0; i < current.options.length; i++) {
                    stats.voteCounts[i] = current.getCount(i);
                }
            } else {
                // No active poll - just return student count
                stats.connectedStudents = students.size();
            }
            
            return stats;
        } catch (Exception e) {
            throw new RemoteException("Failed to get statistics", e);
        }
    }
    
    /**
     * Get detailed results showing each student's individual answer.
     * 
     * This provides granular data useful for tracking who answered what,
     * and whether each student got the correct answer.
     * 
     * @param pollId - The ID of the poll to get results for
     * @return List of StudentAnswerData objects (name, answer, isCorrect)
     * @throws RemoteException if network error occurs
     */
    @Override
    public List<StudentAnswerData> getDetailedResults(String pollId) throws RemoteException {
        try {
            Poll current = pollManager.getCurrentPoll();
            List<StudentAnswerData> results = new ArrayList<>();
            
            if (current != null && current.id.equals(pollId)) {
                // Iterate through all connected students
                for (Student student : students.values()) {
                    // Get the answer index (0=A, 1=B, 2=C, etc.)
                    Integer answerIndex = current.getStudentAnswer(student.name);
                    if (answerIndex != null) {
                        // Convert index to letter (0 -> "A", 1 -> "B", etc.)
                        String answer = Poll.indexToChoice(answerIndex);
                        boolean isCorrect = answerIndex == current.correctIndex;
                        results.add(new StudentAnswerData(student.name, answer, isCorrect));
                    }
                }
            }
            
            System.out.println("[RMI] Detailed results requested: " + results.size() + " students");
            return results;
        } catch (Exception e) {
            throw new RemoteException("Failed to get detailed results", e);
        }
    }
    
    /**
     * Get list of all currently connected student names.
     * 
     * Useful for checking attendance and seeing who is available to answer polls.
     * 
     * @return List of student names currently connected to the server
     * @throws RemoteException if network error occurs
     */
    @Override
    public List<String> getConnectedStudents() throws RemoteException {
        try {
            List<String> studentNames = new ArrayList<>();
            for (Student student : students.values()) {
                studentNames.add(student.name);
            }
            return studentNames;
        } catch (Exception e) {
            throw new RemoteException("Failed to get student list", e);
        }
    }
    
    /**
     * Get information about the current active poll.
     * 
     * Returns null if no poll is currently active.
     * Includes question, options, and status but not results.
     * 
     * @return PollInfo object with poll details, or null if no active poll
     * @throws RemoteException if network error occurs
     */
    @Override
    public PollInfo getCurrentPoll() throws RemoteException {
        try {
            Poll current = pollManager.getCurrentPoll();
            PollInfo info = new PollInfo();
            
            if (current != null) {
                info.pollId = current.id;
                info.question = current.question;
                info.options = current.options.clone(); // Clone to prevent modification
                info.active = current.active;
                info.revealed = current.revealed;
                info.correctIndex = current.correctIndex;
            }
            
            return info;
        } catch (Exception e) {
            throw new RemoteException("Failed to get current poll", e);
        }
    }
    
    /**
     * Export poll results to a CSV file on the server.
     * 
     * Creates a CSV file with columns: Student Name, Answer, Correct, Timestamp.
     * File is saved on the server machine, not transferred to client.
     * 
     * @param pollId - The ID of the poll to export
     * @return Filename where results were saved, or null if export failed
     * @throws RemoteException if network error occurs
     */
    @Override
    public String exportResultsToCSV(String pollId) throws RemoteException {
        try {
            Poll current = pollManager.getCurrentPoll();
            if (current != null && current.id.equals(pollId)) {
                // Generate unique filename with timestamp
                String filename = "poll_results_" + pollId + "_" + 
                                System.currentTimeMillis() + ".csv";
                
                boolean success = serializationManager.exportToCSV(current, students, filename);
                
                if (success) {
                    System.out.println("[RMI] Results exported remotely: " + filename);
                    return filename;
                }
            }
            return null;
        } catch (Exception e) {
            throw new RemoteException("Failed to export results", e);
        }
    }
    
    /**
     * Get comprehensive server status information.
     * 
     * Includes uptime, connected students, ports in use, and current poll ID.
     * Useful for monitoring and diagnostics.
     * 
     * @return ServerStatus object with all server metrics
     * @throws RemoteException if network error occurs
     */
    @Override
    public ServerStatus getServerStatus() throws RemoteException {
        try {
            ServerStatus status = new ServerStatus();
            status.running = true;
            status.connectedStudents = students.size();
            status.tcpPort = tcpPort;
            status.httpPort = httpPort;
            
            // Calculate uptime in milliseconds
            status.uptimeMillis = System.currentTimeMillis() - startTime;
            
            Poll current = pollManager.getCurrentPoll();
            status.currentPollId = (current != null) ? current.id : null;
            
            return status;
        } catch (Exception e) {
            throw new RemoteException("Failed to get server status", e);
        }
    }
}
