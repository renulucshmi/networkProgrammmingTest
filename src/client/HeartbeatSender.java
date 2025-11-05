package client;

import java.io.IOException;
import java.net.*;

/**
 * Client-side UDP heartbeat sender.
 * Sends periodic "alive" signals to the server.
 */
public class HeartbeatSender extends Thread {
    
    private static final int HEARTBEAT_INTERVAL_MS = 2000; // 2 seconds
    private String studentName;
    private String serverHost;
    private int serverPort;
    private volatile boolean running = true;
    
    public HeartbeatSender(String studentName, String serverHost, int serverPort) {
        this.studentName = studentName;
        this.serverHost = serverHost;
        this.serverPort = serverPort;
        setDaemon(true);
    }
    
    @Override
    public void run() {
        try (DatagramSocket socket = new DatagramSocket()) {
            InetAddress serverAddress = InetAddress.getByName(serverHost);
            
            System.out.println("[Heartbeat] Started sending to " + serverHost + ":" + serverPort);
            
            while (running) {
                try {
                    // Send student name as heartbeat
                    byte[] data = studentName.getBytes("UTF-8");
                    DatagramPacket packet = new DatagramPacket(
                        data, 
                        data.length, 
                        serverAddress, 
                        serverPort
                    );
                    socket.send(packet);
                    
                    // Wait before next heartbeat
                    Thread.sleep(HEARTBEAT_INTERVAL_MS);
                    
                } catch (InterruptedException e) {
                    break;
                } catch (IOException e) {
                    if (running) {
                        System.err.println("[Heartbeat] Send failed: " + e.getMessage());
                    }
                }
            }
            
        } catch (IOException e) {
            System.err.println("[Heartbeat] Error: " + e.getMessage());
        }
        
        System.out.println("[Heartbeat] Sender stopped");
    }
    
    /**
     * Stop sending heartbeats.
     */
    public void shutdown() {
        running = false;
        interrupt();
    }
}
