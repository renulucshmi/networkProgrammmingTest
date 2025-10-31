# Remote Classroom Polling System

A multithreaded Java TCP-based polling system for live classroom interaction.

## Features

- **Multithreaded TCP Server** (Port 8088): Handles multiple student clients with thread pool
- **Instructor Console**: Create, start, end, and reveal polls via CLI
- **Student Java Clients**: Connect via TCP and submit poll answers
- **Web-Based Student UI** (Port 8090): Browser-based interface for students
- **Web-Based Instructor Panel** (Port 8090): Browser-based control panel
- **Live Web Dashboard** (Port 8090): Real-time poll statistics with bar charts
- **Thread-Safe State Management**: Using ConcurrentHashMap and AtomicInteger

## Architecture

- **Server**: Multithreaded TCP server with embedded HTTP server for dashboard
- **Client**: Simple TCP client for students to submit answers
- **Protocol**: Line-delimited JSON over TCP
- **Synchronization**: Thread-safe data structures for concurrent access

## Project Structure

```
quizpoll/
├── README.md
├── src/
│   ├── server/
│   │   ├── MainServer.java         (TCP server + CLI)
│   │   ├── ClientHandler.java      (Per-client thread handler)
│   │   ├── PollManager.java        (Thread-safe poll state)
│   │   ├── HttpDashboard.java      (Embedded HTTP server + API)
│   │   ├── Models.java             (Data models)
│   │   └── JsonUtil.java           (Simple JSON parser/builder)
│   └── client/
│       └── StudentClient.java      (Student TCP client)
└── web/
    ├── index.html                  (Live Dashboard)
    ├── student.html                (Student Web UI)
    ├── instructor.html             (Instructor Web Panel)
    ├── styles.css                  (Styling)
    └── script.js                   (Live updates)
```

## Compilation

### Windows (PowerShell):

```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java | Select-Object -ExpandProperty FullName)
```

### Alternative (manual):

```powershell
mkdir out
javac -d out src/server/*.java src/client/*.java
```

## Running the System

### 1. Start the Server

```powershell
java -cp out server.MainServer
```

**Instructor Commands** (in server console):

- `newpoll <question> | <optionA>;<optionB>;<optionC>;<optionD> | <correct>`
  - Example: `newpoll What is 2+2? | 1;4;5;8 | B`
- `startpoll` - Activate current poll and broadcast to all clients
- `endpoll` - Close poll (no more submissions)
- `reveal` - Show correct answer on dashboard
- `exit` - Shutdown server

### 2. Start Student Clients

**Option A: Java TCP Client** (Open multiple terminals)

```powershell
java -cp out client.StudentClient Alice
java -cp out client.StudentClient Bob
java -cp out client.StudentClient Carol
```

**Option B: Web Browser Client**

Navigate to: **http://localhost:8090/student.html**

- Enter your name to join
- View poll questions in real-time
- Submit answers with radio buttons
- See status updates

Students can:

- Receive poll questions automatically
- Submit answers (A/B/C/D)
- See results when revealed

### 3. Instructor Control

**Option A: Server Console CLI** (Default)

Use commands directly in the server terminal:

- `newpoll <question> | <options> | <correct>`
- `startpoll`, `endpoll`, `reveal`, `exit`

**Option B: Web Browser Panel**

Navigate to: **http://localhost:8090/instructor.html**

- Create new polls with a form
- See connected students list
- View statistics dashboard
- Control poll lifecycle (Start/End/Reveal buttons)

### 4. Open Live Dashboard

Navigate to: **http://localhost:8090/**

The dashboard shows:

- Current poll question
- Live answer counts and percentages
- Visual bar chart
- Correct answer (when revealed)

## Example Workflow

1. **Start server**: `java -cp out server.MainServer`
2. **Connect students**: Run 3-5 client instances with different names
3. **Create poll**: `newpoll Java is which type? | Compiled;Interpreted;Both;None | C`
4. **Start poll**: `startpoll` (students see question instantly)
5. **Students submit**: Each enters A, B, C, or D
6. **Monitor dashboard**: Watch live counts update at http://localhost:8090/
7. **End poll**: `endpoll` (no more answers accepted)
8. **Reveal answer**: `reveal` (dashboard shows correct option in green)

## Network Programming Concepts Demonstrated

### 1. TCP Socket Programming (Member 1)

- `ServerSocket` accepting multiple client connections
- `Socket` communication with input/output streams
- Line-based text protocol over TCP

### 2. Multithreading (Member 2)

- `ExecutorService` fixed thread pool for scalability
- Per-client handler threads (`ClientHandler`)
- Background CLI thread for instructor commands

### 3. Thread Synchronization (Member 3)

- `ConcurrentHashMap` for client registry and vote counts
- `AtomicInteger` for thread-safe counters
- `AtomicReference` for current poll state
- Synchronized broadcast to all clients

### 4. Client-Server Communication (Member 4)

- Custom JSON-based wire protocol
- Request/response patterns
- Broadcast notifications (poll start)
- Graceful disconnect handling

### 5. Embedded HTTP Server (Member 5)

- `com.sun.net.httpserver.HttpServer` for web dashboard
- REST endpoint (`/stats`) for JSON data
- Static file serving (`/`, `/styles.css`, `/script.js`)
- CORS-friendly for local development

## Wire Protocol (JSON over TCP)

### Client → Server

```json
{"type":"join","name":"Alice"}
{"type":"answer","pollId":"q1","choice":"B"}
```

### Server → Client

```json
{"type":"poll","id":"q1","question":"What is 2+2?","options":["A)1","B)4","C)5","D)8"],"timeout":20}
{"type":"result","id":"q1","counts":[0,5,1,0],"correct":"B"}
```

## Technical Requirements Met

✅ Java 21 standard library only  
✅ No Maven/Gradle  
✅ No external dependencies  
✅ Multithreaded TCP server  
✅ Thread-safe data structures  
✅ Client-server architecture  
✅ Live web dashboard  
✅ Clean, documented code

## Ports Used

- **8088**: TCP server for student clients
- **8090**: HTTP server for web dashboard

## Team Member Contributions (Suggested)

1. **Member 1**: TCP Server + ClientHandler (multithreading basics)
2. **Member 2**: PollManager + thread-safe state management
3. **Member 3**: StudentClient + protocol implementation
4. **Member 4**: HttpDashboard + web serving
5. **Member 5**: Frontend (HTML/CSS/JS) + integration testing

## Notes

- Server must be started before clients
- Clients automatically reconnect attempts not implemented (keep simple)
- Dashboard polls every 1 second for updates
- All data is in-memory (not persisted)

---

**Course**: Network Programming (5th Semester)  
**Assignment**: Java Socket Programming Group Project  
**Date**: October 2025
