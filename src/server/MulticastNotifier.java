package server;

import java.io.IOException;
import java.net.*;
import server.Models.Poll;

/**
 * UDP Multicast Notifier for Broadcasting Poll Events.
 * 
 * This class implements IP multicasting to efficiently broadcast poll events
 * to all connected clients simultaneously. Unlike TCP which requires individual
 * connections to each client, multicast sends one packet that reaches all
 * subscribed clients on the network.
 * 
 * Network Concepts Demonstrated:
 * - UDP (User Datagram Protocol) - Connectionless protocol
 * - IP Multicasting - One-to-many communication
 * - Multicast Groups - Clients subscribe to a group address
 * - Datagram Sockets - Packet-based communication
 * 
 * How Multicasting Works:
 * 1. Server sends one packet to a multicast group address (230.0.0.1)
 * 2. Network routers replicate the packet to all subscribers
 * 3. All clients listening on that group receive the same message
 * 4. Much more efficient than sending individual messages to each client
 * 
 * Multicast Address Range:
 * - Class D IP addresses: 224.0.0.0 to 239.255.255.255
 * - We use 230.0.0.1 (administratively scoped multicast)
 */
public class MulticastNotifier {
    
    // Multicast group address (Class D IP address range)
    private static final String MULTICAST_ADDRESS = "230.0.0.1";
    
    // Port where clients listen for multicast messages
    private static final int MULTICAST_PORT = 4446;
    
    // UDP socket for sending multicast datagrams
    private MulticastSocket socket;
    
    // InetAddress object representing the multicast group
    private InetAddress group;
    
    // Flag to control broadcaster lifecycle
    private boolean running = true;
    
    /**
     * Initialize the multicast notifier.
     * 
     * Creates a MulticastSocket and resolves the multicast group address.
     * The socket will be used to send UDP datagrams to the multicast group.
     * 
     * @throws IOException if socket creation or address resolution fails
     */
    public MulticastNotifier() throws IOException {
        // Create a MulticastSocket for sending datagrams
        socket = new MulticastSocket();
        
        // Resolve the multicast group address (230.0.0.1)
        group = InetAddress.getByName(MULTICAST_ADDRESS);
        
        System.out.println("[Multicast] Notifier initialized on " + MULTICAST_ADDRESS + ":" + MULTICAST_PORT);
    }
    
    /**
     * Broadcast that a new poll has been created.
     * 
     * Sends a UDP multicast message to all clients informing them that a new
     * poll is available. Clients can display the question and options immediately.
     * 
     * Message Format (JSON):
     * {
     *   "type": "NEW_POLL",
     *   "pollId": "poll_12345",
     *   "question": "What is 2+2?",
     *   "options": ["3", "4", "5", "6"]
     * }
     * 
     * @param poll - The newly created poll to broadcast
     */
    public void broadcastNewPoll(Poll poll) {
        String message = JsonUtil.buildObject(
            "type", "NEW_POLL",
            "pollId", poll.id,
            "question", poll.question,
            "options", poll.options
        );
        broadcast(message);
        System.out.println("[Multicast] Broadcasted new poll: " + poll.id);
    }
    
    /**
     * Broadcast that a poll has started and is now accepting answers.
     * 
     * Notifies all clients that they can now submit their answers to the poll.
     * Clients should enable their answer buttons upon receiving this message.
     * 
     * Message Format (JSON):
     * {
     *   "type": "POLL_START",
     *   "pollId": "poll_12345"
     * }
     * 
     * @param pollId - The ID of the poll that has started
     */
    public void broadcastPollStart(String pollId) {
        String message = JsonUtil.buildObject(
            "type", "POLL_START",
            "pollId", pollId
        );
        broadcast(message);
        System.out.println("[Multicast] Broadcasted poll start: " + pollId);
    }
    
    /**
     * Broadcast that a poll has ended and is no longer accepting answers.
     * 
     * Notifies all clients that the poll is closed. Clients should disable
     * their answer buttons and wait for the results to be revealed.
     * 
     * Message Format (JSON):
     * {
     *   "type": "POLL_END",
     *   "pollId": "poll_12345"
     * }
     * 
     * @param pollId - The ID of the poll that has ended
     */
    public void broadcastPollEnd(String pollId) {
        String message = JsonUtil.buildObject(
            "type", "POLL_END",
            "pollId", pollId
        );

        broadcast(message);
        System.out.println("[Multicast] Broadcasted poll end: " + pollId);
    }
    
    /**
     * Broadcast that answers have been revealed.
     */
    public void broadcastAnswerReveal(String pollId, String correctAnswer) {
        String message = JsonUtil.buildObject(
            "type", "ANSWER_REVEAL",
            "pollId", pollId,
            "correct", correctAnswer
        );
        broadcast(message);
        System.out.println("[Multicast] Broadcasted answer reveal: " + correctAnswer);
    }
    
    /**
     * Send a multicast datagram packet.
     */
    private void broadcast(String message) {
        if (!running) return;
        
        try {
            byte[] buffer = message.getBytes("UTF-8");
            DatagramPacket packet = new DatagramPacket(
                buffer, 
                buffer.length, 
                group, 
                MULTICAST_PORT
            );
            socket.send(packet);
        } catch (IOException e) {
            System.err.println("[Multicast] Broadcast failed: " + e.getMessage());
        }
    }
    
    /**
     * Close the multicast socket.
     */
    public void close() {
        running = false;
        if (socket != null && !socket.isClosed()) {
            socket.close();
            System.out.println("[Multicast] Notifier closed");
        }
    }
    
    /**
     * Get multicast address for clients to join.
     */
    public static String getMulticastAddress() {
        return MULTICAST_ADDRESS;
    }
    
    /**
     * Get multicast port for clients to join.
     */
    public static int getMulticastPort() {
        return MULTICAST_PORT;
    }
}
