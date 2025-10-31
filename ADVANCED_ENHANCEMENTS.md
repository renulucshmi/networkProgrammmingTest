# Advanced Network Programming Enhancements

## Remote Classroom Polling System - Future Improvements

### Course Module: IN3111 – Network Programming

---

## 1. UDP-Based Real-Time Poll Notifications

**What it does:** Implement a lightweight UDP multicast channel to broadcast live poll updates (new questions, answer reveals) to all connected clients simultaneously without maintaining persistent TCP connections for notifications.

**Network Concept:** **UDP (User Datagram Protocol) & IP Multicasting**

**Academic Benefit:** Demonstrates understanding of connectionless protocols and the trade-off between reliability (TCP) and speed (UDP). Shows practical use of multicast groups for efficient one-to-many communication in classroom scenarios.

**Functional Benefit:** Reduces server load by eliminating the need for the server to individually notify each client. Enables instant poll broadcasts to hundreds of students without connection overhead.

**Implementation Approach:**

```java
// Server side - MulticastNotifier.java
public class MulticastNotifier {
    private static final String MULTICAST_ADDRESS = "230.0.0.1";
    private static final int PORT = 4446;
    private MulticastSocket socket;
    private InetAddress group;

    public void broadcastPollUpdate(String pollData) throws IOException {
        socket = new MulticastSocket();
        group = InetAddress.getByName(MULTICAST_ADDRESS);
        byte[] buffer = pollData.getBytes();
        DatagramPacket packet = new DatagramPacket(
            buffer, buffer.length, group, PORT
        );
        socket.send(packet);
    }
}

// Client side - MulticastReceiver.java
public class MulticastReceiver extends Thread {
    public void run() {
        try (MulticastSocket socket = new MulticastSocket(4446)) {
            InetAddress group = InetAddress.getByName("230.0.0.1");
            socket.joinGroup(group);

            while (true) {
                byte[] buffer = new byte[1024];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                handlePollNotification(new String(packet.getData()));
            }
        }
    }
}
```

**Integration Point:** Use UDP for broadcasting poll state changes while maintaining TCP for reliable answer submission.

---

## 2. Non-Blocking I/O with Java NIO Selector

**What it does:** Refactor the server to use Java NIO (New I/O) with `Selector` and `SocketChannel` to handle thousands of concurrent student connections in a single thread without blocking.

**Network Concept:** **Non-Blocking I/O (NIO) & Scalability**

**Academic Benefit:** Demonstrates advanced I/O multiplexing using the Reactor pattern. Shows understanding of how operating systems handle concurrent connections efficiently without dedicating one thread per connection.

**Functional Benefit:** Dramatically improves scalability—from handling ~100 students (thread-per-client) to 10,000+ students with minimal threads. Reduces memory footprint and context-switching overhead.

**Implementation Approach:**

```java
// NIOServer.java
public class NIOServer {
    private Selector selector;
    private ServerSocketChannel serverChannel;

    public void start(int port) throws IOException {
        selector = Selector.open();
        serverChannel = ServerSocketChannel.open();
        serverChannel.bind(new InetSocketAddress(port));
        serverChannel.configureBlocking(false);
        serverChannel.register(selector, SelectionKey.OP_ACCEPT);

        System.out.println("[NIO] Server started on port " + port);

        while (true) {
            selector.select(); // Blocks until events occur
            Set<SelectionKey> selectedKeys = selector.selectedKeys();
            Iterator<SelectionKey> iterator = selectedKeys.iterator();

            while (iterator.hasNext()) {
                SelectionKey key = iterator.next();
                iterator.remove();

                if (key.isAcceptable()) {
                    handleAccept(key);
                } else if (key.isReadable()) {
                    handleRead(key);
                }
            }
        }
    }

    private void handleAccept(SelectionKey key) throws IOException {
        ServerSocketChannel server = (ServerSocketChannel) key.channel();
        SocketChannel client = server.accept();
        client.configureBlocking(false);
        client.register(selector, SelectionKey.OP_READ);
        System.out.println("[NIO] Client connected: " + client.getRemoteAddress());
    }

    private void handleRead(SelectionKey key) throws IOException {
        SocketChannel client = (SocketChannel) key.channel();
        ByteBuffer buffer = ByteBuffer.allocate(1024);
        int bytesRead = client.read(buffer);

        if (bytesRead == -1) {
            client.close();
            return;
        }

        buffer.flip();
        String message = new String(buffer.array(), 0, buffer.limit());
        processPollMessage(message, client);
    }
}
```

**Integration Point:** Replace `ClientHandler` threads with NIO channels; maintain existing protocol (JSON over sockets).

---

## 3. SSL/TLS Encrypted Communication

**What it does:** Secure the TCP socket communication between students and server using SSL/TLS encryption to protect poll answers and student credentials from network eavesdropping.

**Network Concept:** **Secure Sockets Layer (SSL/TLS) & Network Security**

**Academic Benefit:** Demonstrates practical implementation of cryptographic protocols in network applications. Shows understanding of X.509 certificates, handshake protocols, and secure channel establishment.

**Functional Benefit:** Ensures data confidentiality and integrity, preventing man-in-the-middle attacks. Essential for protecting student privacy and exam integrity in real-world deployment.

**Implementation Approach:**

```java
// SecureServer.java
public class SecureServer {
    public void start(int port) throws Exception {
        // Load keystore with server certificate
        KeyStore keyStore = KeyStore.getInstance("JKS");
        keyStore.load(new FileInputStream("server.keystore"),
                     "password".toCharArray());

        KeyManagerFactory kmf = KeyManagerFactory.getInstance("SunX509");
        kmf.init(keyStore, "password".toCharArray());

        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(kmf.getKeyManagers(), null, null);

        SSLServerSocketFactory factory = sslContext.getServerSocketFactory();
        SSLServerSocket serverSocket =
            (SSLServerSocket) factory.createServerSocket(port);

        // Enable strong cipher suites
        serverSocket.setEnabledCipherSuites(
            new String[]{"TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"}
        );

        System.out.println("[SSL] Secure server started on port " + port);

        while (true) {
            SSLSocket clientSocket = (SSLSocket) serverSocket.accept();
            new SecureClientHandler(clientSocket, pollManager).start();
        }
    }
}

// SecureClient.java
public class SecureClient {
    public void connect(String host, int port) throws Exception {
        // Trust server certificate
        TrustManagerFactory tmf = TrustManagerFactory.getInstance("SunX509");
        tmf.init((KeyStore) null);

        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, tmf.getTrustManagers(), null);

        SSLSocketFactory factory = sslContext.getSocketFactory();
        SSLSocket socket = (SSLSocket) factory.createSocket(host, port);

        // Verify server identity
        socket.startHandshake();
        System.out.println("[SSL] Secure connection established");
    }
}

// Generate keystore (command line):
// keytool -genkeypair -alias serverkey -keyalg RSA -keysize 2048
//         -keystore server.keystore -validity 365
```

**Integration Point:** Add SSL layer before existing JSON protocol; minimal changes to application logic.

---

## 4. Java RMI for Distributed Administration

**What it does:** Implement a Java RMI (Remote Method Invocation) interface that allows administrators to remotely manage polls, view analytics, and export results from separate machines without HTTP dependencies.

**Network Concept:** **Java RMI (Remote Method Invocation) & Distributed Objects**

**Academic Benefit:** Demonstrates understanding of distributed computing paradigms where remote objects appear as local objects. Shows mastery of Java serialization, stub/skeleton architecture, and RMI registry.

**Functional Benefit:** Enables headless server deployment with remote administration. Allows teaching assistants to manage polls from different locations using a dedicated admin client application.

**Implementation Approach:**

```java
// Remote interface - PollAdminService.java
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface PollAdminService extends Remote {
    String createPoll(String question, String[] options, int correctIndex)
        throws RemoteException;

    boolean startPoll(String pollId) throws RemoteException;

    boolean endPoll(String pollId) throws RemoteException;

    PollStats getStatistics(String pollId) throws RemoteException;

    List<StudentAnswer> getDetailedResults(String pollId)
        throws RemoteException;

    void exportResultsToCSV(String pollId, String filepath)
        throws RemoteException;
}

// Server implementation - PollAdminServiceImpl.java
import java.rmi.server.UnicastRemoteObject;
import java.rmi.RemoteException;

public class PollAdminServiceImpl extends UnicastRemoteObject
                                  implements PollAdminService {
    private PollManager pollManager;

    public PollAdminServiceImpl(PollManager pollManager) throws RemoteException {
        super();
        this.pollManager = pollManager;
    }

    @Override
    public String createPoll(String question, String[] options, int correctIndex) {
        Poll poll = pollManager.createPoll(question, options, correctIndex, 300);
        return poll.id;
    }

    @Override
    public PollStats getStatistics(String pollId) {
        return pollManager.getStats();
    }

    // Additional methods...
}

// Server registration - MainServer.java
public void startRMIService() throws Exception {
    PollAdminService service = new PollAdminServiceImpl(pollManager);
    LocateRegistry.createRegistry(1099); // Default RMI port
    Naming.rebind("rmi://localhost/PollAdmin", service);
    System.out.println("[RMI] Administration service bound to registry");
}

// Admin client - AdminClient.java
public class AdminClient {
    public static void main(String[] args) throws Exception {
        PollAdminService service = (PollAdminService)
            Naming.lookup("rmi://server-ip:1099/PollAdmin");

        // Create poll remotely
        String pollId = service.createPoll(
            "What is the capital of France?",
            new String[]{"London", "Paris", "Berlin", "Madrid"},
            1
        );

        service.startPoll(pollId);
        System.out.println("Poll started: " + pollId);

        // Get live statistics
        PollStats stats = service.getStatistics(pollId);
        System.out.println("Total votes: " + stats.totalVotes);
    }
}
```

**Integration Point:** Run RMI service parallel to TCP/HTTP servers; expose administrative functions only.

---

## 5. UDP Heartbeat & Connection Health Monitoring

**What it does:** Implement a lightweight UDP-based heartbeat mechanism where clients periodically send small "alive" packets to detect disconnections faster than TCP timeouts allow.

**Network Concept:** **UDP Reliability Patterns & Connection Management**

**Academic Benefit:** Demonstrates how to add application-level reliability to unreliable protocols. Shows understanding of keepalive mechanisms and failure detection in distributed systems.

**Functional Benefit:** Detects student disconnections within 2-3 seconds (vs. TCP's 30+ seconds), allowing instructors to identify connectivity issues during live polls and potentially extend deadlines.

**Implementation Approach:**

```java
// Server side - HeartbeatMonitor.java
public class HeartbeatMonitor {
    private final Map<String, Long> lastHeartbeat = new ConcurrentHashMap<>();
    private final int TIMEOUT_MS = 5000; // 5 seconds
    private DatagramSocket udpSocket;

    public void start(int udpPort) throws IOException {
        udpSocket = new DatagramSocket(udpPort);

        // Receiver thread
        new Thread(() -> {
            byte[] buffer = new byte[256];
            while (true) {
                try {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    udpSocket.receive(packet);

                    String studentId = new String(packet.getData(), 0, packet.getLength());
                    lastHeartbeat.put(studentId, System.currentTimeMillis());

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }).start();

        // Checker thread
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(2000);
                    long now = System.currentTimeMillis();

                    for (Map.Entry<String, Long> entry : lastHeartbeat.entrySet()) {
                        if (now - entry.getValue() > TIMEOUT_MS) {
                            System.out.println("[Heartbeat] Student timeout: " + entry.getKey());
                            handleDisconnection(entry.getKey());
                            lastHeartbeat.remove(entry.getKey());
                        }
                    }
                } catch (InterruptedException e) {
                    break;
                }
            }
        }).start();
    }

    private void handleDisconnection(String studentId) {
        // Notify instructor dashboard
        // Mark student as disconnected
    }
}

// Client side - HeartbeatSender.java
public class HeartbeatSender extends Thread {
    private String studentId;
    private String serverHost;
    private int serverUdpPort;

    public void run() {
        try (DatagramSocket socket = new DatagramSocket()) {
            InetAddress serverAddress = InetAddress.getByName(serverHost);

            while (!interrupted()) {
                byte[] data = studentId.getBytes();
                DatagramPacket packet = new DatagramPacket(
                    data, data.length, serverAddress, serverUdpPort
                );
                socket.send(packet);

                Thread.sleep(2000); // Send every 2 seconds
            }
        } catch (Exception e) {
            System.out.println("[Heartbeat] Error: " + e.getMessage());
        }
    }
}
```

**Integration Point:** Run UDP heartbeat parallel to TCP data channel; update student "last seen" timestamps.

---

## 6. Asynchronous NIO File Export for Large Result Sets

**What it does:** Use Java NIO's `AsynchronousFileChannel` to export poll results to CSV/JSON files without blocking the main server thread, enabling concurrent exports while polls are active.

**Network Concept:** **Asynchronous I/O & Non-Blocking Operations**

**Academic Benefit:** Demonstrates the difference between synchronous, non-blocking, and asynchronous I/O models. Shows practical use of `CompletableFuture` and callback-based programming.

**Functional Benefit:** Prevents server freezing when exporting large datasets (1000+ student responses). Allows instructors to trigger exports during live polls without affecting performance.

**Implementation Approach:**

```java
// AsyncExporter.java
import java.nio.channels.AsynchronousFileChannel;
import java.nio.ByteBuffer;
import java.nio.file.*;
import java.util.concurrent.CompletableFuture;

public class AsyncExporter {

    public CompletableFuture<Void> exportPollResultsAsync(
            Poll poll,
            List<StudentAnswer> answers,
            String filepath) {

        return CompletableFuture.runAsync(() -> {
            try {
                Path path = Paths.get(filepath);
                AsynchronousFileChannel channel = AsynchronousFileChannel.open(
                    path,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE
                );

                // Build CSV content
                StringBuilder csv = new StringBuilder();
                csv.append("Student Name,Answer,Correct,Timestamp\n");

                for (StudentAnswer answer : answers) {
                    csv.append(String.format("%s,%s,%s,%s\n",
                        answer.studentName,
                        answer.choice,
                        answer.isCorrect() ? "Yes" : "No",
                        answer.timestamp
                    ));
                }

                ByteBuffer buffer = ByteBuffer.wrap(csv.toString().getBytes());

                // Asynchronous write with callback
                channel.write(buffer, 0, buffer, new CompletionHandler<Integer, ByteBuffer>() {
                    @Override
                    public void completed(Integer result, ByteBuffer attachment) {
                        System.out.println("[Export] Successfully wrote " + result + " bytes");
                        try {
                            channel.close();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void failed(Throwable exc, ByteBuffer attachment) {
                        System.err.println("[Export] Failed: " + exc.getMessage());
                    }
                });

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    // Usage in HTTP endpoint
    public void handleExportRequest(HttpExchange exchange) {
        Poll poll = pollManager.getCurrentPoll();
        List<StudentAnswer> answers = getStudentAnswers(poll);

        asyncExporter.exportPollResultsAsync(poll, answers, "results.csv")
            .thenRun(() -> {
                System.out.println("[Export] File ready for download");
                notifyInstructor("Export completed");
            })
            .exceptionally(ex -> {
                System.err.println("[Export] Error: " + ex.getMessage());
                return null;
            });

        // Respond immediately without waiting
        sendResponse(exchange, 202, "Export started in background");
    }
}
```

**Integration Point:** Add export button to instructor dashboard; returns immediately with "processing" status.

---

## 7. Object Serialization for Poll State Persistence

**What it does:** Use Java Object Serialization to save and restore complete poll states (questions, answers, student data) to disk, enabling server restarts without losing active poll data.

**Network Concept:** **Java Serialization & Network Data Persistence**

**Academic Benefit:** Demonstrates understanding of object serialization protocols and how network objects can be marshalled/unmarshalled for storage or transmission over networks (foundation for RMI).

**Functional Benefit:** Provides crash recovery—if the server restarts during an active poll, students can reconnect and continue. Enables poll history archival for later analysis.

**Implementation Approach:**

```java
// SerializationManager.java
import java.io.*;

public class SerializationManager {
    private static final String STATE_FILE = "poll_state.ser";

    // Save poll state
    public void savePollState(Poll poll, Map<String, Student> students) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(STATE_FILE))) {

            PollSnapshot snapshot = new PollSnapshot(poll, students);
            oos.writeObject(snapshot);

            System.out.println("[Serialization] State saved: " + poll.id);

        } catch (IOException e) {
            System.err.println("[Serialization] Save failed: " + e.getMessage());
        }
    }

    // Restore poll state
    public PollSnapshot loadPollState() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(STATE_FILE))) {

            PollSnapshot snapshot = (PollSnapshot) ois.readObject();
            System.out.println("[Serialization] State restored: " + snapshot.poll.id);
            return snapshot;

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[Serialization] Load failed: " + e.getMessage());
            return null;
        }
    }
}

// Serializable snapshot class
class PollSnapshot implements Serializable {
    private static final long serialVersionUID = 1L;

    public final Poll poll;
    public final Map<String, Student> students;
    public final long snapshotTime;

    public PollSnapshot(Poll poll, Map<String, Student> students) {
        this.poll = poll;
        this.students = new HashMap<>(students);
        this.snapshotTime = System.currentTimeMillis();
    }
}

// Update Models.java to implement Serializable
public static class Poll implements Serializable {
    private static final long serialVersionUID = 1L;
    // Existing fields...

    // Mark transient fields that shouldn't be serialized
    private transient ConcurrentHashMap<Integer, AtomicInteger> counts;
}

// Integration in MainServer.java
public void startServer() {
    // Try to restore state on startup
    PollSnapshot snapshot = serializationManager.loadPollState();
    if (snapshot != null) {
        pollManager.restorePoll(snapshot.poll);
        students.putAll(snapshot.students);
        System.out.println("[Server] Restored previous poll state");
    }

    // Auto-save every 30 seconds
    new Timer().scheduleAtFixedRate(new TimerTask() {
        @Override
        public void run() {
            Poll current = pollManager.getCurrentPoll();
            if (current != null && current.active) {
                serializationManager.savePollState(current, students);
            }
        }
    }, 30000, 30000);
}
```

**Integration Point:** Auto-save on poll state changes; restore on server startup.

---

## 8. WebSocket Integration Using NIO for Real-Time Updates

**What it does:** Implement WebSocket protocol (RFC 6455) using Java NIO to provide full-duplex, real-time communication with the web dashboard, eliminating the need for HTTP polling.

**Network Concept:** **WebSocket Protocol & Full-Duplex Communication**

**Academic Benefit:** Demonstrates understanding of protocol upgrade mechanisms, frame-based communication, and the evolution from HTTP request-response to bidirectional streaming.

**Functional Benefit:** Reduces server load by 90% (no more polling every 1-2 seconds). Provides instant updates—students see poll questions the moment they're created, and instructors see answers in real-time.

**Implementation Approach:**

```java
// WebSocketHandler.java
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.security.MessageDigest;
import java.util.Base64;

public class WebSocketHandler {
    private static final String WS_GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";

    // Upgrade HTTP to WebSocket
    public boolean handleWebSocketUpgrade(SocketChannel client, String request)
            throws Exception {

        // Extract Sec-WebSocket-Key from HTTP headers
        String key = extractHeader(request, "Sec-WebSocket-Key");
        if (key == null) return false;

        // Compute accept key
        String acceptKey = computeAcceptKey(key);

        // Send upgrade response
        String response = "HTTP/1.1 101 Switching Protocols\r\n" +
                         "Upgrade: websocket\r\n" +
                         "Connection: Upgrade\r\n" +
                         "Sec-WebSocket-Accept: " + acceptKey + "\r\n\r\n";

        client.write(ByteBuffer.wrap(response.getBytes()));
        return true;
    }

    private String computeAcceptKey(String key) throws Exception {
        String concat = key + WS_GUID;
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] hash = md.digest(concat.getBytes());
        return Base64.getEncoder().encodeToString(hash);
    }

    // Send WebSocket frame
    public void sendMessage(SocketChannel client, String message) throws IOException {
        byte[] payload = message.getBytes();
        ByteBuffer frame = ByteBuffer.allocate(payload.length + 10);

        // Frame format (simplified)
        frame.put((byte) 0x81); // FIN + Text frame

        if (payload.length <= 125) {
            frame.put((byte) payload.length);
        } else if (payload.length <= 65535) {
            frame.put((byte) 126);
            frame.putShort((short) payload.length);
        }

        frame.put(payload);
        frame.flip();
        client.write(frame);
    }

    // Parse incoming WebSocket frame
    public String receiveMessage(SocketChannel client) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(1024);
        client.read(buffer);
        buffer.flip();

        // Skip frame header and mask
        buffer.get(); // Opcode
        int length = buffer.get() & 0x7F;
        byte[] mask = new byte[4];
        buffer.get(mask);

        // Unmask payload
        byte[] payload = new byte[length];
        for (int i = 0; i < length; i++) {
            payload[i] = (byte) (buffer.get() ^ mask[i % 4]);
        }

        return new String(payload);
    }
}

// WebSocketManager.java - Manage WebSocket clients
public class WebSocketManager {
    private Set<SocketChannel> wsClients = ConcurrentHashMap.newKeySet();

    public void registerWebSocketClient(SocketChannel client) {
        wsClients.add(client);
        System.out.println("[WS] Client connected: " + client);
    }

    // Broadcast to all connected WebSocket clients
    public void broadcastPollUpdate(String jsonUpdate) {
        wsClients.forEach(client -> {
            try {
                if (client.isOpen()) {
                    webSocketHandler.sendMessage(client, jsonUpdate);
                } else {
                    wsClients.remove(client);
                }
            } catch (IOException e) {
                System.err.println("[WS] Send failed: " + e.getMessage());
                wsClients.remove(client);
            }
        });
    }
}

// Client-side JavaScript
const ws = new WebSocket('ws://localhost:8090/poll-updates');

ws.onopen = () => {
    console.log('[WS] Connected to server');
};

ws.onmessage = (event) => {
    const update = JSON.parse(event.data);
    if (update.type === 'new_poll') {
        displayPoll(update.poll);
    } else if (update.type === 'answer_update') {
        updateVoteCounts(update.counts);
    }
};

ws.onerror = (error) => {
    console.error('[WS] Error:', error);
};
```

**Integration Point:** Replace HTTP polling endpoints with WebSocket connections; server pushes updates instead of clients pulling.

---

## Summary Comparison Table

| Enhancement                 | Network Concept      | Complexity | Academic Value | Practical Impact       |
| --------------------------- | -------------------- | ---------- | -------------- | ---------------------- |
| UDP Multicast Notifications | UDP, Multicasting    | Medium     | High           | Instant broadcasts     |
| NIO Selector Server         | Non-blocking I/O     | High       | Very High      | 100x scalability       |
| SSL/TLS Encryption          | Network Security     | Medium     | High           | Data protection        |
| Java RMI Admin              | Distributed Objects  | Medium     | Very High      | Remote management      |
| UDP Heartbeat               | Reliability Patterns | Low        | Medium         | Fast failure detection |
| Async File Export           | Async I/O            | Medium     | High           | Non-blocking exports   |
| Object Serialization        | Data Persistence     | Low        | Medium         | Crash recovery         |
| WebSocket Integration       | Full-Duplex Protocol | High       | Very High      | Real-time updates      |

---

## Implementation Priority Recommendation

**For Academic Demonstration (Report/Presentation):**

1. **Java RMI** - Shows distributed computing mastery
2. **SSL/TLS** - Demonstrates security awareness
3. **NIO Selector** - Proves scalability understanding

**For Functional Enhancement (Practical Use):**

1. **WebSocket** - Dramatically improves user experience
2. **UDP Multicast** - Reduces server load significantly
3. **Object Serialization** - Provides data persistence

**Quick Wins (Easy to Implement):**

1. **UDP Heartbeat** - Simple, immediate benefit
2. **Object Serialization** - Few lines of code
3. **Async File Export** - Demonstrates async concepts

---

## Course Alignment Matrix

| IN3111 Topic          | Enhancement             | Implementation Class        |
| --------------------- | ----------------------- | --------------------------- |
| UDP Programming       | Multicast Notifications | `MulticastNotifier.java`    |
| Non-blocking I/O      | NIO Selector Server     | `NIOServer.java`            |
| Network Security      | SSL/TLS                 | `SecureServer.java`         |
| Distributed Computing | Java RMI                | `PollAdminServiceImpl.java` |
| Socket Programming    | Heartbeat Monitor       | `HeartbeatMonitor.java`     |
| Async Programming     | File Export             | `AsyncExporter.java`        |
| Protocol Design       | WebSocket               | `WebSocketHandler.java`     |

---

## Conclusion

Each enhancement directly addresses advanced networking concepts from your module while adding genuine value to the polling system. The implementations demonstrate theoretical understanding through practical application—exactly what's expected in a university-level network programming project.

**Recommendation:** Implement 2-3 enhancements for your final submission, focusing on those that best showcase your understanding of course concepts and provide clear demonstrations during your presentation.

---

**Document Version:** 1.0  
**Date:** October 31, 2025  
**Module:** IN3111 – Network Programming
