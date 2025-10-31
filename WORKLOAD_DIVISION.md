# Workload Division - Remote Classroom Polling System

## Project Overview

**Application:** Remote Classroom Polling System  
**Description:** A real-time quiz/poll application using Java Network Programming concepts including TCP sockets, multithreading, HTTP server, and client-server communication.

---

## Member 1: TCP Server & Multithreading Architecture

### Network Programming Concepts:

- **TCP Server Socket Programming**
- **Thread Pool Management (ExecutorService)**
- **Concurrent Connection Handling**

### Responsibilities:

1. **Main TCP Server Implementation** (`MainServer.java`)

   - Implement `ServerSocket` on port 8088
   - Create and manage thread pool using `ExecutorService` (16 threads)
   - Accept multiple student client connections concurrently
   - Handle server lifecycle (start, stop, graceful shutdown)
   - Implement instructor CLI for poll management commands

2. **Server Initialization & Configuration**

   - Set up thread-safe data structures (`ConcurrentHashMap` for students and handlers)
   - Initialize both TCP server and HTTP dashboard components
   - Implement server status monitoring

3. **Command Processing**
   - Process instructor commands (newpoll, startpoll, endpoll, reveal, status)
   - Broadcast poll messages to all connected clients
   - Handle server shutdown and cleanup

### Key Files:

- `src/server/MainServer.java`

### Technical Highlights:

- Fixed thread pool for scalability
- Volatile flags for thread-safe state management
- Concurrent student registry
- Graceful shutdown with resource cleanup

---

## Member 2: Client Connection Handler & Protocol Implementation

### Network Programming Concepts:

- **Per-Client Socket Communication**
- **Buffered I/O Streams**
- **Custom JSON Protocol Implementation**
- **Thread-per-Client Model**

### Responsibilities:

1. **Client Handler Implementation** (`ClientHandler.java`)

   - Handle individual client socket connections in separate threads
   - Implement bidirectional communication using BufferedReader/PrintWriter
   - Parse and process JSON messages from clients
   - Maintain client session state

2. **Message Protocol Handling**

   - Implement JOIN protocol (student registration)
   - Implement ANSWER protocol (vote submission)
   - Send POLL broadcasts to clients
   - Send RESULT updates to clients
   - Handle PING/PONG heartbeat mechanism

3. **Client Lifecycle Management**
   - Register/unregister clients with server
   - Handle disconnections gracefully
   - Cleanup resources (streams, sockets)
   - Prevent duplicate answers per poll

### Key Files:

- `src/server/ClientHandler.java`
- `src/server/JsonUtil.java`

### Technical Highlights:

- Runnable interface for thread execution
- Stream-based message parsing
- Error handling and client validation
- Thread-safe client state management

---

## Member 3: HTTP Server & RESTful API Implementation

### Network Programming Concepts:

- **HTTP Server (com.sun.net.httpserver.HttpServer)**
- **RESTful API Design**
- **HTTP Request/Response Handling**
- **Static File Serving**

### Responsibilities:

1. **HTTP Dashboard Server** (`HttpDashboard.java`)

   - Implement embedded HTTP server on port 8090
   - Create multiple HTTP endpoints (handlers)
   - Handle CORS (Cross-Origin Resource Sharing)
   - Serve static web files (HTML, CSS, JS)

2. **Student API Endpoints**

   - `POST /student/join` - Web-based student registration
   - `GET /student/poll` - Retrieve current active poll
   - `POST /student/answer` - Submit student answers

3. **Instructor API Endpoints**

   - `POST /instructor/create` - Create new poll
   - `POST /instructor/start` - Start poll broadcasting
   - `POST /instructor/end` - End active poll
   - `POST /instructor/reveal` - Reveal correct answer
   - `GET /instructor/stats` - Get real-time statistics

4. **Data Endpoints**
   - `GET /stats` - Poll statistics (JSON)
   - Static file handler for web UI

### Key Files:

- `src/server/HttpDashboard.java`
- `web/index.html`
- `web/instructor.html`
- `web/student.html`
- `web/styles.css`
- `web/script.js`

### Technical Highlights:

- HttpHandler interface implementation
- JSON request/response handling
- CORS configuration
- Content-Type negotiation
- Query parameter parsing

---

## Member 4: Student Client & Socket Communication

### Network Programming Concepts:

- **TCP Client Socket Programming**
- **Asynchronous Message Receiving**
- **Multi-threaded Client Architecture**
- **Non-blocking User Input**

### Responsibilities:

1. **Student Client Implementation** (`StudentClient.java`)

   - Establish TCP socket connection to server (port 8088)
   - Implement client-side JSON protocol
   - Handle real-time poll notifications
   - Process and display results

2. **Asynchronous Communication**

   - Create separate listener thread for server messages
   - Implement non-blocking input thread for user answers
   - Handle concurrent message receiving and sending
   - Implement heartbeat/keepalive mechanism

3. **User Interface (Console)**

   - Display poll questions and options
   - Prompt for user input (A/B/C/D answers)
   - Show acknowledgments and results
   - Handle error messages

4. **Connection Management**
   - Handle connection failures
   - Implement auto-reconnect logic (optional)
   - Graceful disconnection
   - Resource cleanup

### Key Files:

- `src/client/StudentClient.java`
- `run-client.bat`

### Technical Highlights:

- Socket I/O streams (BufferedReader/PrintWriter)
- Multi-threaded message handling
- Daemon threads for background tasks
- User input validation

---

## Member 5: Thread-Safe Data Management & Business Logic

### Network Programming Concepts:

- **Thread-Safe Data Structures**
- **Atomic Operations**
- **Concurrent Access Control**
- **State Synchronization**

### Responsibilities:

1. **Poll Management** (`PollManager.java`)

   - Implement thread-safe poll lifecycle management
   - Use `AtomicReference` for current poll state
   - Use `AtomicInteger` for poll ID generation
   - Handle concurrent vote tallying
   - Manage poll states (created, active, ended, revealed)

2. **Data Models** (`Models.java`)

   - Design `Poll` class with thread-safe counters (`AtomicIntegerArray`)
   - Implement `Student` model with session tracking
   - Create `PollStats` for dashboard data
   - Track student answers per poll (using `ConcurrentHashMap`)

3. **Thread-Safe Operations**

   - Implement atomic vote counting
   - Prevent duplicate voting
   - Ensure consistency across concurrent access
   - Handle poll state transitions safely

4. **Business Logic**
   - Vote validation and tallying
   - Calculate statistics and percentages
   - Answer verification
   - Student answer tracking

### Key Files:

- `src/server/PollManager.java`
- `src/server/Models.java`

### Technical Highlights:

- `AtomicReference<Poll>` for thread-safe poll reference
- `AtomicIntegerArray` for concurrent vote counting
- `ConcurrentHashMap` for student answer tracking
- Lock-free data structures for performance

---

## Network Programming Concepts Summary

### Concepts Implemented:

| Concept                    | Member(s)       | Implementation                                |
| -------------------------- | --------------- | --------------------------------------------- |
| TCP Server Sockets         | Member 1        | `ServerSocket` accepting connections          |
| TCP Client Sockets         | Member 4        | `Socket` connecting to server                 |
| Multithreading             | Members 1, 2, 4 | Thread pools, per-client threads              |
| Thread Synchronization     | Member 5        | Atomic operations, concurrent data structures |
| HTTP Protocol              | Member 3        | HttpServer, RESTful APIs                      |
| Socket I/O Streams         | Members 2, 4    | BufferedReader, PrintWriter                   |
| Concurrent Programming     | All Members     | Thread-safe collections, atomic variables     |
| Client-Server Architecture | All Members     | Request-response, pub-sub patterns            |
| Protocol Design            | Member 2        | Custom JSON message protocol                  |
| Asynchronous I/O           | Member 4        | Non-blocking listener threads                 |

---

## File-to-Member Mapping

### Member 1 (TCP Server & Multithreading):

- `src/server/MainServer.java`
- `run-server.bat`
- `compile.bat`

### Member 2 (Client Handler & Protocol):

- `src/server/ClientHandler.java`
- `src/server/JsonUtil.java`

### Member 3 (HTTP Server & Web API):

- `src/server/HttpDashboard.java`
- `web/index.html`
- `web/instructor.html`
- `web/student.html`
- `web/styles.css`
- `web/script.js`

### Member 4 (Student Client):

- `src/client/StudentClient.java`
- `run-client.bat`

### Member 5 (Data Management & Business Logic):

- `src/server/PollManager.java`
- `src/server/Models.java`

---

## Integration Points

### 1. Member 1 ↔ Member 2

- **Connection**: MainServer accepts connections and spawns ClientHandler threads
- **Data Flow**: Server passes socket, PollManager, and self-reference to handler

### 2. Member 1 ↔ Member 3

- **Connection**: MainServer initializes HttpDashboard with shared data
- **Data Flow**: Shared ConcurrentHashMap of students and PollManager

### 3. Member 1 ↔ Member 5

- **Connection**: MainServer uses PollManager for all poll operations
- **Data Flow**: Poll lifecycle commands trigger PollManager methods

### 4. Member 2 ↔ Member 4

- **Connection**: ClientHandler receives/sends messages to/from StudentClient
- **Data Flow**: Bidirectional JSON protocol over TCP socket

### 5. Member 2 ↔ Member 5

- **Connection**: ClientHandler uses PollManager to tally votes
- **Data Flow**: Answer submissions validated and recorded

### 6. Member 3 ↔ Member 5

- **Connection**: HttpDashboard queries PollManager for statistics
- **Data Flow**: RESTful endpoints return poll state and results

---

## Testing Responsibilities

### Member 1:

- Test server startup and shutdown
- Test concurrent client connections (load testing)
- Test thread pool exhaustion scenarios

### Member 2:

- Test JSON protocol parsing
- Test client disconnection handling
- Test duplicate answer prevention

### Member 3:

- Test all HTTP endpoints
- Test CORS configuration
- Test static file serving
- Test web UI functionality

### Member 4:

- Test client connection/disconnection
- Test answer submission flow
- Test multi-client scenarios

### Member 5:

- Test thread-safe vote counting
- Test concurrent access to polls
- Test poll state transitions
- Test data consistency

---

## Documentation Responsibilities

### All Members:

- Add JavaDoc comments to all methods
- Document network programming concepts used
- Create sequence diagrams for your component
- Write unit tests (optional but recommended)

### Shared Documentation:

- `README.md` - Overview and setup (Member 1)
- `ARCHITECTURE.md` - System design (Member 1)
- `TESTING.md` - Test results (All)
- `WORKLOAD_DIVISION.md` - This document (All review)

---

## Demonstration Checklist

Each member should be able to demonstrate:

1. **Member 1**: Start server, show multiple clients connecting, execute CLI commands
2. **Member 2**: Show message protocol, client registration, answer handling
3. **Member 3**: Demonstrate web UI, show API endpoints using browser/Postman
4. **Member 4**: Run multiple student clients, submit answers concurrently
5. **Member 5**: Explain thread-safety mechanisms, show vote counting accuracy

---

## Report Structure

### Individual Sections (each member writes their own):

1. **Introduction to Your Component**

   - Purpose and role in the system
   - Network programming concepts used

2. **Implementation Details**

   - Architecture and design decisions
   - Key classes and methods
   - Code snippets with explanations

3. **Network Programming Concepts**

   - Detailed explanation of concepts
   - How they're applied in your code
   - Challenges and solutions

4. **Testing & Results**

   - Test cases
   - Screenshots/logs
   - Performance metrics (if applicable)

5. **Conclusion**
   - What you learned
   - Challenges faced
   - Future improvements

### Shared Sections (all contribute):

- Abstract
- System Overview
- Integration Details
- Overall Testing
- Conclusion

---

## Timeline & Milestones

### Week 1-2:

- Individual component development
- Basic integration testing

### Week 3:

- Complete integration
- System-wide testing
- Bug fixes

### Week 4:

- Documentation
- Demo preparation
- Report writing

---

## Contact & Coordination

**Repository**: networkProgrammmingTest (GitHub)  
**Branch**: main  
**Meeting Schedule**: [To be decided by team]

### Team Communication:

- Use GitHub Issues for bug tracking
- Use Pull Requests for code reviews
- Document all major decisions

---

**Note**: Each member must clearly demonstrate understanding of their network programming concepts during the demo and in the report. Code comments and documentation are crucial for evaluation.
