package server;

import java.io.IOException;
import java.net.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * UDP-based Heartbeat Monitor for Client Connection Health.
 * 
 * This class implements a heartbeat mechanism to detect when clients disconnect
 * without properly closing their connection. Unlike TCP which can take minutes
 * to detect disconnections, this UDP heartbeat system detects failures within
 * seconds.
 * 
 * Network Concepts Demonstrated:
 * - UDP (User Datagram Protocol) - Fast, lightweight protocol
 * - Heartbeat Pattern - Periodic "I'm alive" messages
 * - Timeout Detection - Identifying silent failures
 * - Connection Health Monitoring - Tracking client availability
 * 
 * How It Works:
 * 1. Clients send UDP heartbeat packets every 2 seconds
 * 2. Server records the timestamp of each heartbeat
 * 3. Server checks all timestamps every 2 seconds
 * 4. If no heartbeat received for 5 seconds, client is considered disconnected
 * 5. Listener is notified to clean up client resources
 * 
 * Why UDP for Heartbeats?
 * - Low overhead (no connection setup)
 * - Fast (no acknowledgments or retransmissions)
 * - Simple (just send/receive packets)
 * - Suitable for "best effort" health checks
 * 
 * Real-World Usage:
 * - Gaming servers detect player disconnects
 * - Chat applications show "online" status
 * - Distributed systems monitor node health
 * - Load balancers detect failed servers
 */
public class HeartbeatMonitor extends Thread {
    
    // UDP port for receiving heartbeat packets
    private static final int HEARTBEAT_PORT = 4447;
    
    // If no heartbeat received for 5 seconds, consider client dead
    private static final int TIMEOUT_MS = 5000;
    
    // Check for timeouts every 2 seconds
    private static final int CHECK_INTERVAL_MS = 2000;
    
    // Map: clientId -> timestamp of last heartbeat received
    private final Map<String, Long> lastHeartbeat = new ConcurrentHashMap<>();
    
    // Map: clientId -> student name (for logging)
    private final Map<String, String> studentNames = new ConcurrentHashMap<>();
    
    // UDP socket for receiving heartbeat datagrams
    private DatagramSocket udpSocket;
    
    // Flag to control monitor lifecycle
    private volatile boolean running = true;
    
    // Callback interface for disconnection events
    private DisconnectionListener listener;
    
    /**
     * Interface for handling disconnection events.
     * 
     * Implement this interface to receive notifications when clients
     * disconnect (timeout) or reconnect (heartbeat resumes).
     */
    public interface DisconnectionListener {
        /**
         * Called when a client has not sent heartbeat for TIMEOUT_MS milliseconds.
         * @param studentName - Name of the disconnected student
         */
        void onStudentDisconnected(String studentName);
        
        /**
         * Called when a previously disconnected client sends a heartbeat again.
         * @param studentName - Name of the reconnected student
         */
        void onStudentReconnected(String studentName);
    }
    
    /**
     * Constructor: Initialize heartbeat monitor with disconnection listener.
     * 
     * @param listener - Callback interface to notify about disconnection events
     */
    public HeartbeatMonitor(DisconnectionListener listener) {
        this.listener = listener;
        setDaemon(true); // Thread dies when main program exits
    }
    
    /**
     * Main thread method: Start the heartbeat monitoring system.
     * 
     * This method:
     * 1. Creates a UDP socket on HEARTBEAT_PORT
     * 2. Starts a receiver thread to listen for heartbeat packets
     * 3. Starts a checker thread to detect timeouts
     * 4. Keeps running until shutdown
     */
    @Override
    public void run() {
        try {
            // Create UDP socket to receive heartbeat packets
            udpSocket = new DatagramSocket(HEARTBEAT_PORT);
            System.out.println("[Heartbeat] Monitor started on UDP port " + HEARTBEAT_PORT);
            
            // Start receiver thread to handle incoming heartbeat packets
            Thread receiverThread = new Thread(this::receiveHeartbeats);
            receiverThread.setDaemon(true);
            receiverThread.start();
            
            // Start checker thread to detect timeouts
            Thread checkerThread = new Thread(this::checkTimeouts);
            checkerThread.setDaemon(true);
            checkerThread.start();
            
            // Keep main thread alive
            while (running) {
                Thread.sleep(1000);
            }
            
        } catch (Exception e) {
            System.err.println("[Heartbeat] Error: " + e.getMessage());
        } finally {
            cleanup();
        }
    }
    
    /**
     * Receiver Thread: Continuously receive heartbeat packets from clients.
     * 
     * This method runs in a separate thread and:
     * 1. Creates a buffer to receive UDP packets
     * 2. Blocks waiting for packets (udpSocket.receive())
     * 3. Parses the packet data (format: "HEARTBEAT|clientId|studentName")
     * 4. Updates the lastHeartbeat timestamp for that client
     * 5. Repeats forever until shutdown
     */
    private void receiveHeartbeats() {
        byte[] buffer = new byte[256];
        
        while (running) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                udpSocket.receive(packet);
                
                String data = new String(packet.getData(), 0, packet.getLength());
                handleHeartbeat(data);
                
            } catch (IOException e) {
                if (running) {
                    System.err.println("[Heartbeat] Receive error: " + e.getMessage());
                }
            }
        }
    }
    
    /**
     * Process received heartbeat.
     */
    private void handleHeartbeat(String data) {
        // Format: "studentName"
        String studentName = data.trim();
        
        long currentTime = System.currentTimeMillis();
        Long previousTime = lastHeartbeat.put(studentName, currentTime);
        
        // Check if this is a reconnection
        if (previousTime != null && (currentTime - previousTime) > TIMEOUT_MS) {
            System.out.println("[Heartbeat] Student reconnected: " + studentName);
            if (listener != null) {
                listener.onStudentReconnected(studentName);
            }
        }
        
        studentNames.put(studentName, studentName);
    }
    
    /**
     * Periodically check for timed-out clients.
     */
    private void checkTimeouts() {
        while (running) {
            try {
                Thread.sleep(CHECK_INTERVAL_MS);
                
                long now = System.currentTimeMillis();
                
                for (Map.Entry<String, Long> entry : lastHeartbeat.entrySet()) {
                    String studentName = entry.getKey();
                    long lastSeen = entry.getValue();
                    
                    if (now - lastSeen > TIMEOUT_MS) {
                        System.out.println("[Heartbeat] Student timeout: " + studentName);
                        
                        // Notify listener
                        if (listener != null) {
                            listener.onStudentDisconnected(studentName);
                        }
                        
                        // Remove from tracking
                        lastHeartbeat.remove(studentName);
                        studentNames.remove(studentName);
                    }
                }
                
            } catch (InterruptedException e) {
                break;
            }
        }
    }
    
    /**
     * Register a new student for heartbeat monitoring.
     */
    public void registerStudent(String studentName) {
        lastHeartbeat.put(studentName, System.currentTimeMillis());
        studentNames.put(studentName, studentName);
        System.out.println("[Heartbeat] Registered: " + studentName);
    }
    
    /**
     * Manually remove a student from monitoring.
     */
    public void unregisterStudent(String studentName) {
        lastHeartbeat.remove(studentName);
        studentNames.remove(studentName);
        System.out.println("[Heartbeat] Unregistered: " + studentName);
    }
    
    /**
     * Get all currently active students.
     */
    public Map<String, Long> getActiveStudents() {
        return new ConcurrentHashMap<>(lastHeartbeat);
    }
    
    /**
     * Check if a student is currently active.
     */
    public boolean isStudentActive(String studentName) {
        Long lastSeen = lastHeartbeat.get(studentName);
        if (lastSeen == null) return false;
        
        long timeSinceLastSeen = System.currentTimeMillis() - lastSeen;
        return timeSinceLastSeen < TIMEOUT_MS;
    }
    
    /**
     * Get the heartbeat port for clients to send to.
     */
    public static int getHeartbeatPort() {
        return HEARTBEAT_PORT;
    }
    
    /**
     * Shutdown the heartbeat monitor.
     */
    public void shutdown() {
        running = false;
        cleanup();
    }
    
    /**
     * Clean up resources.
     */
    private void cleanup() {
        if (udpSocket != null && !udpSocket.isClosed()) {
            udpSocket.close();
            System.out.println("[Heartbeat] Monitor closed");
        }
    }
}
