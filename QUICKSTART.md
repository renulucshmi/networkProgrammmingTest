# Quick Start Guide

## Remote Classroom Polling System

### Prerequisites

- Java 21 installed
- Windows OS (PowerShell/Command Prompt)

---

## Step-by-Step Setup

### 1️⃣ Compile the Project

**Option A: Using batch file**

```
compile.bat
```

**Option B: Manual compilation**

```powershell
mkdir out
javac -d out src\server\*.java src\client\*.java
```

---

### 2️⃣ Start the Server

**Option A: Using batch file**

```
run-server.bat
```

**Option B: Manual start**

```powershell
java -cp out server.MainServer
```

**Server will start on:**

- TCP Port **8088** - for student connections
- HTTP Port **8090** - for web dashboard

---

### 3️⃣ Create and Start a Poll

In the server console, enter these commands:

```
newpoll What is 2+2? | 1;4;5;8 | B
startpoll
```

**Command Format:**

```
newpoll <question> | <optionA>;<optionB>;<optionC>;<optionD> | <correct>
```

**Examples:**

```
newpoll Java is which type of language? | Compiled;Interpreted;Both;None | C
newpoll Which port does HTTPS use? | 80;443;8080;3000 | B
newpoll What does TCP stand for? | Transfer Control Protocol;Transmission Control Protocol;Transport Connection Protocol;None | B
```

---

### 4️⃣ Connect Student Clients

Open **multiple terminals** (one for each student):

**Option A: Using batch file**

```
run-client.bat Alice
run-client.bat Bob
run-client.bat Carol
run-client.bat Dave
run-client.bat Eve
```

**Option B: Manual start**

```powershell
java -cp out client.StudentClient Alice
java -cp out client.StudentClient Bob
```

Each client will:

- Connect to the server automatically
- Receive the active poll
- Prompt for answer (A/B/C/D)

---

### 5️⃣ Open Web Dashboard

Open your browser and navigate to:

```
http://localhost:8090/
```

The dashboard will show:

- Current poll question
- Live vote counts
- Real-time percentages
- Visual bar charts
- Correct answer (when revealed)

---

## Instructor Commands

| Command     | Description                | Example                             |
| ----------- | -------------------------- | ----------------------------------- |
| `newpoll`   | Create a new poll          | `newpoll Question? \| A;B;C;D \| B` |
| `startpoll` | Activate current poll      | `startpoll`                         |
| `endpoll`   | Close poll (no more votes) | `endpoll`                           |
| `reveal`    | Show correct answer        | `reveal`                            |
| `status`    | Display server status      | `status`                            |
| `help`      | Show help message          | `help`                              |
| `exit`      | Shutdown server            | `exit`                              |

---

## Full Workflow Example

### 1. Start Server

```
run-server.bat
```

### 2. Connect 3 Students (open 3 terminals)

```
Terminal 1: run-client.bat Alice
Terminal 2: run-client.bat Bob
Terminal 3: run-client.bat Carol
```

### 3. Create Poll (in server console)

```
newpoll What is the capital of France? | London;Paris;Berlin;Madrid | B
```

### 4. Start Poll

```
startpoll
```

### 5. Students Submit Answers

- Alice enters: B
- Bob enters: B
- Carol enters: A

### 6. Check Dashboard

Open `http://localhost:8090/` to see live results

### 7. End Poll and Reveal

```
endpoll
reveal
```

Dashboard now shows correct answer in green!

---

## Troubleshooting

### ❌ "Server not compiled"

**Solution:** Run `compile.bat` first

### ❌ "Failed to connect"

**Solution:** Make sure server is running on port 8088

### ❌ "Port already in use"

**Solution:** Stop any existing server instance or change ports in source code

### ❌ "Dashboard not loading"

**Solution:**

- Check if server is running
- Verify URL is `http://localhost:8090/`
- Check if `web/` folder exists with HTML/CSS/JS files

---

## Network Programming Concepts Demonstrated

✅ **TCP Socket Programming** - ServerSocket, Socket, streams  
✅ **Multithreading** - ExecutorService, thread pool  
✅ **Thread Synchronization** - ConcurrentHashMap, AtomicInteger  
✅ **Client-Server Protocol** - Custom JSON-based wire protocol  
✅ **HTTP Server** - Embedded com.sun.net.httpserver.HttpServer  
✅ **Real-time Updates** - Polling-based dashboard refresh

---

## Project Structure

```
quizpoll/
├── README.md              # Full documentation
├── QUICKSTART.md         # This file
├── compile.bat           # Compilation script
├── run-server.bat        # Server launcher
├── run-client.bat        # Client launcher
├── src/
│   ├── server/
│   │   ├── MainServer.java      # TCP server + CLI
│   │   ├── ClientHandler.java   # Per-client handler
│   │   ├── PollManager.java     # Poll state management
│   │   ├── HttpDashboard.java   # Web server
│   │   ├── Models.java          # Data structures
│   │   └── JsonUtil.java        # JSON utility
│   └── client/
│       └── StudentClient.java   # Student TCP client
├── web/
│   ├── index.html        # Dashboard UI
│   ├── styles.css        # Styling
│   └── script.js         # Live updates
└── out/                  # Compiled classes
```

---

## Tips for Demo

1. **Prepare multiple polls** beforehand
2. **Open dashboard first** in browser before starting poll
3. **Use meaningful student names** (easier to track)
4. **Wait for all clients to connect** before starting poll
5. **Show the dashboard** alongside client terminals during demo

---

## Sample Poll Questions

```
newpoll What is the default port for HTTP? | 21;80;443;8080 | B
newpoll Which Java keyword is used for inheritance? | implement;extend;extends;inherits | C
newpoll TCP is a ___ protocol? | Connectionless;Connection-oriented;Both;Neither | B
newpoll Which layer does TCP operate on? | Application;Transport;Network;Physical | B
newpoll What does UDP stand for? | User Data Protocol;User Datagram Protocol;Universal Data Protocol;None | B
```

---

**🎯 Ready to go! Run `compile.bat` to start.**
