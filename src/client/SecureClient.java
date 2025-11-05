package client;

import javax.net.ssl.*;
import java.io.*;
import java.security.cert.X509Certificate;

/**
 * SSL/TLS-enabled secure client for encrypted server communication.
 */
public class SecureClient {
    
    private String host;
    private int port;
    private SSLSocket socket;
    private BufferedReader in;
    private PrintWriter out;
    
    public SecureClient(String host, int port) {
        this.host = host;
        this.port = port;
    }
    
    /**
     * Connect to the secure server.
     */
    public void connect() throws Exception {
        // Create trust manager that trusts all certificates (for testing)
        TrustManager[] trustAllCerts = new TrustManager[]{
            new X509TrustManager() {
                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[0];
                }
                public void checkClientTrusted(X509Certificate[] certs, String authType) {
                }
                public void checkServerTrusted(X509Certificate[] certs, String authType) {
                }
            }
        };
        
        // Initialize SSL context
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, trustAllCerts, new java.security.SecureRandom());
        
        // Create socket factory
        SSLSocketFactory factory = sslContext.getSocketFactory();
        socket = (SSLSocket) factory.createSocket(host, port);
        
        // Start SSL handshake
        socket.startHandshake();
        
        // Get session info
        SSLSession session = socket.getSession();
        System.out.println("[SSL] Connected to: " + host + ":" + port);
        System.out.println("[SSL] Protocol: " + session.getProtocol());
        System.out.println("[SSL] Cipher: " + session.getCipherSuite());
        
        // Setup I/O streams
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);
    }
    
    /**
     * Send a message to the server.
     */
    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }
    
    /**
     * Receive a message from the server.
     */
    public String receiveMessage() throws IOException {
        if (in != null) {
            return in.readLine();
        }
        return null;
    }
    
    /**
     * Close the connection.
     */
    public void close() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
            System.out.println("[SSL] Connection closed");
        } catch (IOException e) {
            System.err.println("[SSL] Error closing connection: " + e.getMessage());
        }
    }
}
