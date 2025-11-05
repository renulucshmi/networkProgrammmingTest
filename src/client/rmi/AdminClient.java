package client.rmi;

import java.rmi.Naming;
import java.util.List;
import java.util.Scanner;
import server.rmi.*;

/**
 * Remote Administration Client using Java RMI.
 * 
 * This client allows instructors to manage the polling system remotely from
 * any machine on the network. It uses Java RMI (Remote Method Invocation) to
 * call methods on the server as if they were local method calls.
 * 
 * Key Features:
 * - Connect to remote poll server via RMI registry
 * - Create, start, end, and reveal polls remotely
 * - View real-time statistics and student lists
 * - Export results to CSV files
 * - Monitor server status and uptime
 * 
 * Usage:
 *   java -cp out client.rmi.AdminClient <hostname> <port>
 *   Example: java -cp out client.rmi.AdminClient localhost 1099
 */
public class AdminClient {
    
    // Reference to the remote poll administration service
    private PollAdminService adminService;
    
    // Hostname of the server running the RMI service
    private String serverHost;
    
    // Port where RMI registry is listening (default: 1099)
    private int rmiPort;
    
    // Connection status flag
    private boolean connected = false;
    
    /**
     * Constructor: Initialize client with server connection details.
     * 
     * @param serverHost - Hostname or IP address of the server (e.g., "localhost", "192.168.1.100")
     * @param rmiPort - Port where RMI registry is running (typically 1099)
     */
    public AdminClient(String serverHost, int rmiPort) {
        this.serverHost = serverHost;
        this.rmiPort = rmiPort;
    }
    
    /**
     * Connect to the RMI service on the remote server.
     * 
     * This method performs the following steps:
     * 1. Constructs the RMI URL (rmi://hostname:port/ServiceName)
     * 2. Looks up the service in the RMI registry
     * 3. Retrieves the remote stub object
     * 4. Tests the connection by getting server status
     * 
     * @return true if connection successful, false otherwise
     */
    public boolean connect() {
        try {
            // Construct RMI URL: rmi://hostname:port/ServiceName
            String url = "rmi://" + serverHost + ":" + rmiPort + "/PollAdminService";
            System.out.println("[RMI Client] Connecting to: " + url);
            
            // Lookup the remote service in the RMI registry
            // This returns a stub (proxy) that forwards method calls to the server
            adminService = (PollAdminService) Naming.lookup(url);
            connected = true;
            
            System.out.println("[RMI Client] Connected successfully!");
            
            // Test connection by making a remote method call
            ServerStatus status = adminService.getServerStatus();
            System.out.println("[RMI Client] Server uptime: " + 
                             (status.uptimeMillis / 1000) + " seconds");
            System.out.println("[RMI Client] Connected students: " + status.connectedStudents);
            
            return true;
            
        } catch (Exception e) {
            System.err.println("[RMI Client] Connection failed: " + e.getMessage());
            connected = false;
            return false;
        }
    }
    
    /**
     * Start the interactive command-line interface.
     * 
     * Provides a menu-driven interface for administrators to:
     * - Check server status
     * - Create and manage polls
     * - View statistics and results
     * - Export data
     * - Monitor connected students
     * 
     * Must be connected to server before calling this method.
     */
    public void startCLI() {
        if (!connected) {
            System.err.println("[RMI Client] Not connected to server");
            return;
        }
        
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║   Remote Poll Administration Client                      ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝\n");
        
        showHelp();
        
        while (running) {
            System.out.print("\nAdmin> ");
            String input = scanner.nextLine().trim();
            
            if (input.isEmpty()) continue;
            
            // Parse command and arguments
            String[] parts = input.split("\\s+", 2);
            String command = parts[0].toLowerCase();
            
            try {
                switch (command) {
                    case "create":
                        handleCreatePoll(scanner);
                        break;
                        
                    case "start":
                        handleStartPoll();
                        break;
                        
                    case "end":
                        handleEndPoll();
                        break;
                        
                    case "reveal":
                        handleRevealAnswer();
                        break;
                        
                    case "stats":
                        handleGetStats();
                        break;
                        
                    case "results":
                        handleGetResults();
                        break;
                        
                    case "students":
                        handleListStudents();
                        break;
                        
                    case "export":
                        handleExportResults();
                        break;
                        
                    case "status":
                        handleServerStatus();
                        break;
                        
                    case "help":
                        showHelp();
                        break;
                        
                    case "exit":
                    case "quit":
                        running = false;
                        break;
                        
                    default:
                        System.out.println("Unknown command. Type 'help' for available commands.");
                }
                
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
        
        scanner.close();
        System.out.println("[RMI Client] Goodbye!");
    }
    
    private void handleCreatePoll(Scanner scanner) throws Exception {
        System.out.println("\n=== Create New Poll ===");
        System.out.print("Question: ");
        String question = scanner.nextLine().trim();
        
        String[] options = new String[4];
        for (int i = 0; i < 4; i++) {
            System.out.print("Option " + (char)('A' + i) + ": ");
            options[i] = scanner.nextLine().trim();
        }
        
        System.out.print("Correct answer (A/B/C/D): ");
        String correct = scanner.nextLine().trim().toUpperCase();
        int correctIndex = correct.charAt(0) - 'A';
        
        String pollId = adminService.createPoll(question, options, correctIndex, 300);
        System.out.println("✓ Poll created successfully! ID: " + pollId);
    }
    
    private void handleStartPoll() throws Exception {
        PollInfo poll = adminService.getCurrentPoll();
        if (poll.pollId != null) {
            adminService.startPoll(poll.pollId);
            System.out.println("✓ Poll started: " + poll.pollId);
        } else {
            System.out.println("No poll to start. Create one first.");
        }
    }
    
    private void handleEndPoll() throws Exception {
        PollInfo poll = adminService.getCurrentPoll();
        if (poll.pollId != null) {
            adminService.endPoll(poll.pollId);
            System.out.println("✓ Poll ended: " + poll.pollId);
        } else {
            System.out.println("No active poll.");
        }
    }
    
    private void handleRevealAnswer() throws Exception {
        PollInfo poll = adminService.getCurrentPoll();
        if (poll.pollId != null) {
            adminService.revealAnswer(poll.pollId);
            System.out.println("✓ Answer revealed for: " + poll.pollId);
        } else {
            System.out.println("No poll to reveal.");
        }
    }
    
    private void handleGetStats() throws Exception {
        PollStatistics stats = adminService.getStatistics();
        
        System.out.println("\n=== Poll Statistics ===");
        if (stats.pollId != null) {
            System.out.println("Poll ID: " + stats.pollId);
            System.out.println("Question: " + stats.question);
            System.out.println("Status: " + (stats.active ? "ACTIVE" : "INACTIVE"));
            System.out.println("Total Votes: " + stats.totalVotes);
            
            if (stats.voteCounts != null) {
                System.out.println("\nVote Distribution:");
                for (int i = 0; i < stats.voteCounts.length; i++) {
                    char letter = (char)('A' + i);
                    double percentage = stats.totalVotes > 0 ? 
                                      (stats.voteCounts[i] * 100.0 / stats.totalVotes) : 0;
                    System.out.printf("  %c: %d votes (%.1f%%)\n", 
                                    letter, stats.voteCounts[i], percentage);
                }
            }
            
            if (stats.revealed && stats.correctAnswer != null) {
                System.out.println("Correct Answer: " + stats.correctAnswer);
            }
        } else {
            System.out.println("No active poll.");
        }
        
        System.out.println("Connected Students: " + stats.connectedStudents);
    }
    
    private void handleGetResults() throws Exception {
        PollInfo poll = adminService.getCurrentPoll();
        if (poll.pollId == null) {
            System.out.println("No poll available.");
            return;
        }
        
        List<StudentAnswerData> results = adminService.getDetailedResults(poll.pollId);
        
        System.out.println("\n=== Detailed Results ===");
        System.out.println("Poll: " + poll.question);
        System.out.println("Total Responses: " + results.size());
        System.out.println();
        
        if (results.isEmpty()) {
            System.out.println("No student responses yet.");
        } else {
            for (StudentAnswerData data : results) {
                String status = data.isCorrect ? "✓ CORRECT" : "✗ INCORRECT";
                System.out.printf("%-20s | Answer: %s | %s\n", 
                                data.studentName, data.answer, status);
            }
        }
    }
    
    private void handleListStudents() throws Exception {
        List<String> students = adminService.getConnectedStudents();
        
        System.out.println("\n=== Connected Students ===");
        System.out.println("Total: " + students.size());
        
        if (students.isEmpty()) {
            System.out.println("No students connected.");
        } else {
            for (int i = 0; i < students.size(); i++) {
                System.out.println((i + 1) + ". " + students.get(i));
            }
        }
    }
    
    private void handleExportResults() throws Exception {
        PollInfo poll = adminService.getCurrentPoll();
        if (poll.pollId != null) {
            String filename = adminService.exportResultsToCSV(poll.pollId);
            if (filename != null) {
                System.out.println("✓ Results exported to: " + filename);
            } else {
                System.out.println("Export failed.");
            }
        } else {
            System.out.println("No poll to export.");
        }
    }
    
    private void handleServerStatus() throws Exception {
        ServerStatus status = adminService.getServerStatus();
        
        System.out.println("\n=== Server Status ===");
        System.out.println("Status: " + (status.running ? "RUNNING" : "STOPPED"));
        System.out.println("TCP Port: " + status.tcpPort);
        System.out.println("HTTP Port: " + status.httpPort);
        System.out.println("Uptime: " + (status.uptimeMillis / 1000) + " seconds");
        System.out.println("Connected Students: " + status.connectedStudents);
        System.out.println("Current Poll: " + 
                         (status.currentPollId != null ? status.currentPollId : "None"));
    }
    
    private void showHelp() {
        System.out.println("╔═══ Remote Admin Commands ═════════════════════════════════╗");
        System.out.println("║ create   - Create a new poll                              ║");
        System.out.println("║ start    - Start the current poll                         ║");
        System.out.println("║ end      - End the current poll                           ║");
        System.out.println("║ reveal   - Reveal the correct answer                      ║");
        System.out.println("║ stats    - View poll statistics                           ║");
        System.out.println("║ results  - View detailed student results                  ║");
        System.out.println("║ students - List connected students                        ║");
        System.out.println("║ export   - Export results to CSV                          ║");
        System.out.println("║ status   - Check server status                            ║");
        System.out.println("║ help     - Show this help                                 ║");
        System.out.println("║ exit     - Quit admin client                              ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
    }
    
    /**
     * Main method for standalone execution.
     */
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 1099;
        
        AdminClient client = new AdminClient(host, port);
        
        if (client.connect()) {
            client.startCLI();
        } else {
            System.err.println("Failed to connect to RMI service");
            System.exit(1);
        }
    }
}
