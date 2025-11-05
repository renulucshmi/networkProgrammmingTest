package client;

import java.io.IOException;
import java.net.*;

/**
 * UDP Multicast receiver for clients to receive real-time poll updates.
 * Runs in a separate thread to listen for broadcast notifications.
 */
public class MulticastReceiver extends Thread {
    
    private static final String MULTICAST_ADDRESS = "230.0.0.1";
    private static final int MULTICAST_PORT = 4446;
    private MulticastSocket socket;
    private InetAddress group;
    private volatile boolean running = true;
    private MulticastListener listener;
    
    /**
     * Interface for handling multicast notifications.
     */
    public interface MulticastListener {
        void onNewPoll(String pollId, String question);
        void onPollStart(String pollId);
        void onPollEnd(String pollId);
        void onAnswerReveal(String pollId, String correctAnswer);
    }
    
    public MulticastReceiver(MulticastListener listener) {
        this.listener = listener;
        setDaemon(true); // Don't prevent JVM shutdown
    }
    
    @Override
    public void run() {
        try {
            // Join multicast group
            socket = new MulticastSocket(MULTICAST_PORT);
            group = InetAddress.getByName(MULTICAST_ADDRESS);
            
            // For Java 14+, use NetworkInterface
            NetworkInterface netIf = NetworkInterface.getByInetAddress(
                InetAddress.getLocalHost()
            );
            
            if (netIf == null) {
                // Fallback: get default network interface
                netIf = NetworkInterface.getNetworkInterfaces().nextElement();
            }
            
            socket.joinGroup(new InetSocketAddress(group, MULTICAST_PORT), netIf);
            System.out.println("[Multicast] Joined group " + MULTICAST_ADDRESS + ":" + MULTICAST_PORT);
            
            // Listen for broadcasts
            byte[] buffer = new byte[2048];
            
            while (running) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                
                String message = new String(packet.getData(), 0, packet.getLength(), "UTF-8");
                handleMulticastMessage(message);
            }
            
        } catch (IOException e) {
            if (running) {
                System.err.println("[Multicast] Error: " + e.getMessage());
            }
        } finally {
            cleanup();
        }
    }
    
    /**
     * Parse and handle multicast message.
     */
    private void handleMulticastMessage(String message) {
        try {
            // Simple JSON parsing
            String type = extractValue(message, "type");
            String pollId = extractValue(message, "pollId");
            
            if (listener == null) return;
            
            switch (type) {
                case "NEW_POLL":
                    String question = extractValue(message, "question");
                    listener.onNewPoll(pollId, question);
                    System.out.println("[Multicast] New poll received: " + pollId);
                    break;
                    
                case "POLL_START":
                    listener.onPollStart(pollId);
                    System.out.println("[Multicast] Poll started: " + pollId);
                    break;
                    
                case "POLL_END":
                    listener.onPollEnd(pollId);
                    System.out.println("[Multicast] Poll ended: " + pollId);
                    break;
                    
                case "ANSWER_REVEAL":
                    String correct = extractValue(message, "correct");
                    listener.onAnswerReveal(pollId, correct);
                    System.out.println("[Multicast] Answer revealed: " + correct);
                    break;
                    
                default:
                    System.out.println("[Multicast] Unknown message type: " + type);
            }
            
        } catch (Exception e) {
            System.err.println("[Multicast] Failed to parse message: " + e.getMessage());
        }
    }
    
    /**
     * Simple JSON value extractor.
     */
    private String extractValue(String json, String key) {
        String searchKey = "\"" + key + "\":\"";
        int start = json.indexOf(searchKey);
        if (start == -1) return null;
        
        start += searchKey.length();
        int end = json.indexOf("\"", start);
        if (end == -1) return null;
        
        return json.substring(start, end);
    }
    
    /**
     * Stop the multicast receiver.
     */
    public void shutdown() {
        running = false;
        cleanup();
    }
    
    /**
     * Clean up resources.
     */
    private void cleanup() {
        try {
            if (socket != null && !socket.isClosed()) {
                if (group != null) {
                    NetworkInterface netIf = NetworkInterface.getByInetAddress(
                        InetAddress.getLocalHost()
                    );
                    if (netIf == null) {
                        netIf = NetworkInterface.getNetworkInterfaces().nextElement();
                    }
                    socket.leaveGroup(new InetSocketAddress(group, MULTICAST_PORT), netIf);
                }
                socket.close();
                System.out.println("[Multicast] Receiver closed");
            }
        } catch (IOException e) {
            System.err.println("[Multicast] Cleanup error: " + e.getMessage());
        }
    }
}
