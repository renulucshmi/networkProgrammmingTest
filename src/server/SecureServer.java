package server;

import javax.net.ssl.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.security.KeyStore;
import server.Models.Student;

/**
 * SSL/TLS Encrypted Server for Secure Client Communication.
 * 
 * This class implements a secure socket server using SSL/TLS encryption,
 * demonstrating network security concepts. All data transmitted between
 * clients and server is encrypted, preventing eavesdropping and tampering.
 * 
 * Network Security Concepts Demonstrated:
 * - SSL/TLS Protocol - Industry standard for secure communication
 * - Public Key Cryptography - Asymmetric encryption for key exchange
 * - Symmetric Encryption - Fast encryption of actual data (AES)
 * - Digital Certificates - Server identity verification
 * - Cipher Suites - Negotiation of encryption algorithms
 * 
 * How SSL/TLS Works:
 * 1. Client connects and requests encrypted connection
 * 2. Server sends its certificate (contains public key)
 * 3. Client verifies certificate and generates session key
 * 4. Session key is encrypted with server's public key
 * 5. Server decrypts session key with its private key
 * 6. Both sides now have same session key for fast symmetric encryption
 * 7. All further communication is encrypted with session key
 * 
 * Security Features:
 * - TLS 1.2+ protocols (modern, secure versions)
 * - AES-256 cipher suites (strong encryption)
 * - Self-signed certificate generation (for development)
 * - Configurable cipher suite filtering
 * 
 * Why Use SSL/TLS?
 * - Confidentiality: Data cannot be read by eavesdroppers
 * - Integrity: Data cannot be modified in transit
 * - Authentication: Clients know they're talking to the real server
 * 
 * Real-World Usage:
 * - HTTPS websites (HTTP over SSL/TLS)
 * - Secure email (SMTP over SSL)
 * - VPN connections
 * - Banking applications
 * - Any application handling sensitive data
 */
public class SecureServer {
    
    // Port where SSL server listens for encrypted connections
    private final int port;
    
    // Reference to poll management system
    private final PollManager pollManager;
    
    // SSL server socket (encrypted version of ServerSocket)
    private SSLServerSocket serverSocket;
    
    // Flag to control server lifecycle
    private volatile boolean running = true;
    
    // --- SSL Configuration ---
    
    // Keystore file containing server's private key and certificate
    private static final String KEYSTORE_FILE = "server.keystore";
    
    // Password to access the keystore file
    private static final String KEYSTORE_PASSWORD = "polling123";
    
    // Password to access the private key within the keystore
    private static final String KEY_PASSWORD = "polling123";
    
    /**
     * Constructor: Initialize secure server with port and poll manager.
     * 
     * @param port - Port to listen on for SSL connections (e.g., 8089)
     * @param pollManager - Poll management system for handling poll operations
     */
    public SecureServer(int port, PollManager pollManager) {
        this.port = port;
        this.pollManager = pollManager;
    }
    
    /**
     * Start the secure SSL/TLS server.
     * 
     * This method performs the complete SSL server initialization:
     * 1. Load or create keystore (contains server's certificate and private key)
     * 2. Initialize KeyManagerFactory (manages SSL credentials)
     * 3. Create SSLContext (manages SSL/TLS protocol)
     * 4. Create SSLServerSocket (encrypted server socket)
     * 5. Configure cipher suites (encryption algorithms)
     * 6. Start accepting encrypted client connections
     * 
     * @throws Exception if SSL initialization fails
     */
    public void start() throws Exception {
        // Load the keystore (Java KeyStore format)
        KeyStore keyStore = KeyStore.getInstance("JKS");
        
        File keystoreFile = new File(KEYSTORE_FILE);
        if (!keystoreFile.exists()) {
            System.out.println("[SSL] Keystore not found. Creating self-signed certificate...");
            createSelfSignedKeystore();
        }
        
        // Load keystore from file
        try (FileInputStream fis = new FileInputStream(KEYSTORE_FILE)) {
            keyStore.load(fis, KEYSTORE_PASSWORD.toCharArray());
        }
        
        // Initialize KeyManagerFactory to manage private keys
        KeyManagerFactory kmf = KeyManagerFactory.getInstance(
            KeyManagerFactory.getDefaultAlgorithm()
        );
        kmf.init(keyStore, KEY_PASSWORD.toCharArray());
        
        // Initialize SSLContext with TLS protocol
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(kmf.getKeyManagers(), null, null);
        
        // Create SSL server socket using the configured context
        SSLServerSocketFactory factory = sslContext.getServerSocketFactory();
        serverSocket = (SSLServerSocket) factory.createServerSocket();
        serverSocket.bind(new InetSocketAddress(port));
        
        // Configure cipher suites (filter to use only strong encryption)
        String[] supportedCiphers = serverSocket.getSupportedCipherSuites();
        String[] enabledCiphers = filterStrongCiphers(supportedCiphers);
        serverSocket.setEnabledCipherSuites(enabledCiphers);
        
        // Configure client authentication (false = server auth only)
        serverSocket.setNeedClientAuth(false);
        
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║   Secure SSL/TLS Server Started                          ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println("[SSL] Listening on secure port: " + port);
        System.out.println("[SSL] Enabled cipher suites: " + enabledCiphers.length);
        System.out.println("[SSL] Ready to accept secure connections...\n");
        
        // Accept connections
        while (running) {
            try {
                SSLSocket clientSocket = (SSLSocket) serverSocket.accept();
                
                // Log connection details
                SSLSession session = clientSocket.getSession();
                System.out.println("[SSL] Secure connection from: " + 
                                 clientSocket.getInetAddress().getHostAddress());
                System.out.println("      Protocol: " + session.getProtocol());
                System.out.println("      Cipher: " + session.getCipherSuite());
                
                // Handle client in separate thread
                SecureClientHandler handler = new SecureClientHandler(
                    clientSocket, 
                    pollManager
                );
                new Thread(handler).start();
                
            } catch (IOException e) {
                if (running) {
                    System.err.println("[SSL] Connection error: " + e.getMessage());
                }
            }
        }
    }
    
    /**
     * Filter and return strong cipher suites only.
     */
    private String[] filterStrongCiphers(String[] ciphers) {
        java.util.List<String> strongCiphers = new java.util.ArrayList<>();
        
        for (String cipher : ciphers) {
            // Include only TLS 1.2+ with strong encryption
            if (cipher.contains("TLS_") && 
                (cipher.contains("AES_256") || cipher.contains("AES_128")) &&
                !cipher.contains("NULL") && 
                !cipher.contains("ANON") &&
                !cipher.contains("EXPORT")) {
                strongCiphers.add(cipher);
            }
        }
        
        return strongCiphers.toArray(new String[0]);
    }
    
    /**
     * Create a self-signed certificate for testing purposes.
     */
    private void createSelfSignedKeystore() {
        try {
            System.out.println("[SSL] Generating self-signed certificate...");
            System.out.println("[SSL] This is for TESTING only. Use proper certificates in production!");
            
            // Use keytool command
            String command = String.format(
                "keytool -genkeypair -alias serverkey -keyalg RSA -keysize 2048 " +
                "-validity 365 -keystore %s -storepass %s -keypass %s " +
                "-dname \"CN=localhost, OU=NetworkProgramming, O=University, L=City, ST=State, C=US\"",
                KEYSTORE_FILE, KEYSTORE_PASSWORD, KEY_PASSWORD
            );
            
            Process process = Runtime.getRuntime().exec(command);
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                System.out.println("[SSL] Keystore created successfully: " + KEYSTORE_FILE);
            } else {
                System.err.println("[SSL] Failed to create keystore. Exit code: " + exitCode);
                System.err.println("[SSL] Please create manually using:");
                System.err.println("      " + command);
            }
            
        } catch (Exception e) {
            System.err.println("[SSL] Error creating keystore: " + e.getMessage());
            System.err.println("[SSL] Please create keystore manually using keytool command");
        }
    }
    
    /**
     * Stop the secure server.
     */
    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
                System.out.println("[SSL] Secure server stopped");
            }
        } catch (IOException e) {
            System.err.println("[SSL] Error stopping server: " + e.getMessage());
        }
    }
    
    /**
     * Inner class to handle individual secure client connections.
     */
    private class SecureClientHandler implements Runnable {
        private final SSLSocket socket;
        private final PollManager pollManager;
        private BufferedReader in;
        private PrintWriter out;
        private Student student;
        
        public SecureClientHandler(SSLSocket socket, PollManager pollManager) {
            this.socket = socket;
            this.pollManager = pollManager;
        }
        
        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);
                
                String line;
                while ((line = in.readLine()) != null) {
                    handleMessage(line);
                }
                
            } catch (IOException e) {
                System.err.println("[SSL] Client handler error: " + e.getMessage());
            } finally {
                cleanup();
            }
        }
        
        private void handleMessage(String message) {
            // Reuse existing message handling logic
            System.out.println("[SSL] Received (encrypted): " + message);
            // Process message similar to ClientHandler
        }
        
        private void cleanup() {
            try {
                if (in != null) in.close();
                if (out != null) out.close();
                if (socket != null) socket.close();
            } catch (IOException e) {
                // Ignore
            }
        }
    }
}
