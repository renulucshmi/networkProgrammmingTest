# Visual Demo Guide

## Remote Classroom Polling System - Step-by-Step Screenshots

---

## 🎬 Demo Setup

### Required Windows

1. **Server Console** (run-server.bat)
2. **Client 1** (Alice)
3. **Client 2** (Bob)
4. **Client 3** (Carol)
5. **Web Browser** (Dashboard)

### Screen Arrangement

```
┌─────────────────┬─────────────────┐
│   Browser       │  Server Console │
│  (Dashboard)    │   (Instructor)  │
│                 │                 │
├─────────────────┼─────────────────┤
│  Client: Alice  │  Client: Bob    │
│                 │                 │
├─────────────────┼─────────────────┤
│  Client: Carol  │  (Extra Space)  │
│                 │                 │
└─────────────────┴─────────────────┘
```

---

## 📸 Step-by-Step Visual Guide

### Step 1: Start Server

**Action:** Run `run-server.bat`

**Expected Console Output:**

```
╔════════════════════════════════════════════════════════════╗
║   Remote Classroom Polling System - Server Started       ║
╚════════════════════════════════════════════════════════════╝
[MainServer] TCP server listening on port 8088
[HttpDashboard] Dashboard server started on port 8090
[HttpDashboard] Open http://localhost:8090/ in your browser
[MainServer] Ready to accept student connections...

╔═══ Instructor Commands ═══════════════════════════════════╗
║ newpoll <Q> | <A;B;C;D> | <correct>  - Create new poll   ║
║ startpoll                            - Activate poll      ║
║ endpoll                              - End poll           ║
║ reveal                               - Reveal answer      ║
║ status                               - Show status        ║
║ help                                 - Show this help     ║
║ exit                                 - Shutdown server    ║
╚═══════════════════════════════════════════════════════════╝

Instructor> _
```

---

### Step 2: Open Dashboard

**Action:** Navigate to `http://localhost:8090/` in browser

**Expected Dashboard View:**

```
┌─────────────────────────────────────────────────────┐
│  📊 Remote Classroom Polling System                 │
│      Live Poll Dashboard                            │
│                                                     │
│  ● Connected                                        │
│                                                     │
│  ┌───────────────────────────────────────────────┐ │
│  │                                               │ │
│  │              🎯                               │ │
│  │                                               │ │
│  │           No Active Poll                      │ │
│  │                                               │ │
│  │  Waiting for instructor to start a poll...    │ │
│  │                                               │ │
│  └───────────────────────────────────────────────┘ │
│                                                     │
│  Network Programming Assignment • 5th Semester      │
│  Java 21 • TCP Sockets • Multithreading            │
└─────────────────────────────────────────────────────┘
```

---

### Step 3: Connect Client Alice

**Action:** Run `run-client.bat Alice`

**Expected Client Output:**

```
╔════════════════════════════════════════════════════════════╗
║   Remote Classroom Polling System - Student Client       ║
╚════════════════════════════════════════════════════════════╝
[Client] Connected to server at 127.0.0.1:8088
[Client] Joining as: Alice

✓ Welcome Alice!
[Client] Waiting for poll...

_
```

**Expected Server Output:**

```
[ClientHandler] New connection from: /127.0.0.1:xxxxx
[ClientHandler] Student joined: Alice
[MainServer] Student registered: Alice (Total: 1)

Instructor> _
```

---

### Step 4: Connect More Clients

**Action:** Run `run-client.bat Bob` and `run-client.bat Carol`

**Server Console Shows:**

```
[ClientHandler] New connection from: /127.0.0.1:xxxxx
[ClientHandler] Student joined: Bob
[MainServer] Student registered: Bob (Total: 2)

[ClientHandler] New connection from: /127.0.0.1:xxxxx
[ClientHandler] Student joined: Carol
[MainServer] Student registered: Carol (Total: 3)

Instructor> _
```

---

### Step 5: Create Poll

**Action:** In server console, type:

```
newpoll What is 2+2? | 1;4;5;8 | B
```

**Expected Server Output:**

```
Instructor> newpoll What is 2+2? | 1;4;5;8 | B
[PollManager] Poll created: poll1 - What is 2+2?
✓ Poll created successfully!
  ID: poll1
  Question: What is 2+2?
  Correct: B

Use 'startpoll' to activate it.

Instructor> _
```

---

### Step 6: Start Poll

**Action:** In server console, type: `startpoll`

**Expected Server Output:**

```
Instructor> startpoll
[PollManager] Poll started: poll1
✓ Poll started and broadcasting to 3 students...
✓ Poll broadcasted successfully!

Instructor> _
```

**Expected Client Output (All 3 clients):**

```
════════════════════════════════════════════════════════════
📊 NEW POLL RECEIVED
════════════════════════════════════════════════════════════
Question: What is 2+2?

  A) 1
  B) 4
  C) 5
  D) 8
════════════════════════════════════════════════════════════

Your answer (A/B/C/D): _
```

**Expected Dashboard Update:**

```
┌─────────────────────────────────────────────────────┐
│  📊 Remote Classroom Polling System                 │
│      Live Poll Dashboard                            │
│                                                     │
│  ● Connected                                        │
│                                                     │
│  ┌───────────────────────────────────────────────┐ │
│  │  What is 2+2?                        0 votes  │ │
│  │                                               │ │
│  │  A) 1                            0 votes      │ │
│  │  ▓░░░░░░░░░░░░░░░░░░░░░░░░░░░░  0.0%         │ │
│  │                                               │ │
│  │  B) 4                            0 votes      │ │
│  │  ▓░░░░░░░░░░░░░░░░░░░░░░░░░░░░  0.0%         │ │
│  │                                               │ │
│  │  C) 5                            0 votes      │ │
│  │  ▓░░░░░░░░░░░░░░░░░░░░░░░░░░░░  0.0%         │ │
│  │                                               │ │
│  │  D) 8                            0 votes      │ │
│  │  ▓░░░░░░░░░░░░░░░░░░░░░░░░░░░░  0.0%         │ │
│  └───────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────┘
```

---

### Step 7: Students Submit Answers

**Action:**

- Alice types: `B`
- Bob types: `B`
- Carol types: `A`

**Alice's Client:**

```
Your answer (A/B/C/D): B
[Client] Submitted answer: B
✓ Answer received: B
[Client] Waiting for results or next poll...
```

**Server Console:**

```
[PollManager] Answer recorded: B for poll1
[ClientHandler] Alice answered: B
[PollManager] Answer recorded: B for poll1
[ClientHandler] Bob answered: B
[PollManager] Answer recorded: A for poll1
[ClientHandler] Carol answered: A

Instructor> _
```

**Dashboard Updates Live:**

```
┌─────────────────────────────────────────────────────┐
│  📊 Remote Classroom Polling System                 │
│      Live Poll Dashboard                            │
│                                                     │
│  ● Connected                                        │
│                                                     │
│  ┌───────────────────────────────────────────────┐ │
│  │  What is 2+2?                        3 votes  │ │
│  │                                               │ │
│  │  A) 1                            1 vote       │ │
│  │  ▓▓▓▓▓▓▓▓▓░░░░░░░░░░░░░░░░░░░░  33.3%        │ │
│  │                                               │ │
│  │  B) 4                            2 votes      │ │
│  │  ▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓░░░░░░░░░░░  66.7%        │ │
│  │                                               │ │
│  │  C) 5                            0 votes      │ │
│  │  ▓░░░░░░░░░░░░░░░░░░░░░░░░░░░░  0.0%         │ │
│  │                                               │ │
│  │  D) 8                            0 votes      │ │
│  │  ▓░░░░░░░░░░░░░░░░░░░░░░░░░░░░  0.0%         │ │
│  └───────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────┘
```

---

### Step 8: Check Status

**Action:** In server console, type: `status`

**Expected Output:**

```
Instructor> status

═══ Server Status ═══
Connected students: 3

Students:
  - Alice (ID: student_1730387654321)
  - Bob (ID: student_1730387654322)
  - Carol (ID: student_1730387654323)

Current Poll:
  ID: poll1
  Question: What is 2+2?
  Status: ACTIVE
  Revealed: NO
  Total votes: 3

  Votes breakdown:
    A: 1 votes
    B: 2 votes
    C: 0 votes
    D: 0 votes
═══════════════════

Instructor> _
```

---

### Step 9: End Poll

**Action:** In server console, type: `endpoll`

**Expected Server Output:**

```
Instructor> endpoll
[PollManager] Poll ended: poll1
✓ Poll ended. Total votes: 3

Instructor> _
```

**All Clients Receive:**

```
════════════════════════════════════════════════════════════
📈 POLL RESULTS
════════════════════════════════════════════════════════════

Check the dashboard for detailed results:
http://localhost:8090/
════════════════════════════════════════════════════════════
```

---

### Step 10: Reveal Correct Answer

**Action:** In server console, type: `reveal`

**Expected Server Output:**

```
Instructor> reveal
[PollManager] Answer revealed: B
✓ Correct answer revealed: B
  Check the dashboard for updated results.

Instructor> _
```

**Dashboard Shows Correct Answer in GREEN:**

```
┌─────────────────────────────────────────────────────┐
│  📊 Remote Classroom Polling System                 │
│      Live Poll Dashboard                            │
│                                                     │
│  ● Connected                                        │
│                                                     │
│  ┌───────────────────────────────────────────────┐ │
│  │  What is 2+2?                        3 votes  │ │
│  │                                               │ │
│  │  A) 1                            1 vote       │ │
│  │  ▓▓▓▓▓▓▓▓▓░░░░░░░░░░░░░░░░░░░░  33.3%        │ │
│  │                                               │ │
│  │  B) 4                            2 votes      │ │
│  │  ▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓░░░░░░░░░░░  66.7%        │ │
│  │  ✅ CORRECT ANSWER (shown in green)           │ │
│  │                                               │ │
│  │  C) 5                            0 votes      │ │
│  │  ▓░░░░░░░░░░░░░░░░░░░░░░░░░░░░  0.0%         │ │
│  │                                               │ │
│  │  D) 8                            0 votes      │ │
│  │  ▓░░░░░░░░░░░░░░░░░░░░░░░░░░░░  0.0%         │ │
│  │                                               │ │
│  │  ╔════════════════════════════════════════╗  │ │
│  │  ║  ✓ Correct Answer: B                   ║  │ │
│  │  ╚════════════════════════════════════════╝  │ │
│  └───────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────┘
```

---

## 🎥 Demo Tips

### Before Demo

1. ✅ Test run everything once
2. ✅ Arrange windows for visibility
3. ✅ Increase font size in all consoles
4. ✅ Prepare 2-3 poll questions
5. ✅ Close unnecessary applications

### During Demo

1. **Speak clearly** - Explain each step
2. **Point to screens** - Show which window you're using
3. **Pause briefly** - Let audience see updates
4. **Highlight key concepts** - "Notice the thread-safe counting"
5. **Show code** - Quick walkthrough of key classes

### After Demo

1. **Show architecture diagram** - Explain components
2. **Answer questions** - Be ready to dive into code
3. **Discuss concepts** - TCP, threading, synchronization
4. **Mention challenges** - What was difficult to implement
5. **Future enhancements** - WebSockets, TLS, etc.

---

## 🎯 Key Moments to Highlight

### 1. Concurrent Connections (Step 4)

**Say:** "Notice how the server handles multiple client connections simultaneously using a thread pool. Each client gets its own thread from the pool."

### 2. Instant Broadcast (Step 6)

**Say:** "When I start the poll, all connected clients receive it instantly. This demonstrates TCP socket broadcasting."

### 3. Live Updates (Step 7)

**Say:** "Watch the dashboard update in real-time as votes come in. This shows thread-safe vote counting with ConcurrentHashMap."

### 4. Thread Safety (Step 8)

**Say:** "Even though multiple clients submitted votes simultaneously, the counts are accurate. No race conditions thanks to atomic operations."

### 5. Reveal Answer (Step 10)

**Say:** "The dashboard highlights the correct answer in green. This data flows through our REST API endpoint."

---

## 📊 Talking Points by Component

### TCP Server

- "We use ServerSocket to accept connections on port 8088"
- "Each client is handled by a separate thread from our pool of 16"
- "This allows us to handle many concurrent users"

### Thread Safety

- "We use ConcurrentHashMap to store vote counts"
- "AtomicInteger ensures thread-safe increment operations"
- "No explicit locks needed - modern concurrent data structures"

### Wire Protocol

- "We designed a simple JSON-based protocol over TCP"
- "Each message is line-delimited for easy parsing"
- "Types include: join, answer, poll, result"

### HTTP Dashboard

- "We use Java's built-in HTTP server - no external web server needed"
- "The /stats endpoint returns JSON data every second"
- "Frontend polls this endpoint for live updates"

### Frontend

- "Simple HTML/CSS/JavaScript - no frameworks"
- "Fetch API requests data every 1000ms"
- "Progress bars update smoothly with CSS transitions"

---

## 🎤 Sample Presentation Script

**Opening (Member 1):**
"Hello! Today we're presenting our Remote Classroom Polling System. This project demonstrates key network programming concepts: TCP sockets, multithreading, thread synchronization, and client-server communication. Let me show you how it works..."

**Demo Start (Member 1):**
"First, I'll start the server. Notice it opens two ports: 8088 for TCP clients, and 8090 for the web dashboard. The server uses a fixed thread pool of 16 threads to handle concurrent connections..."

**Client Connection (Member 3):**
"Now let me connect three students: Alice, Bob, and Carol. Each client establishes a TCP connection and sends a join message. The server registers them and they're ready to vote..."

**Poll Creation (Member 2):**
"As the instructor, I'll create a poll with the question 'What is 2+2?' and four options. When I start the poll, the server broadcasts it to all connected clients instantly..."

**Voting (All):**
"Watch as students submit their answers. Alice votes B, Bob votes B, Carol votes A. The server uses thread-safe data structures to count votes without race conditions..."

**Dashboard (Member 5):**
"The web dashboard shows live results. It polls the /stats endpoint every second. Notice the progress bars and percentages updating in real-time..."

**HTTP Server (Member 4):**
"Our embedded HTTP server serves both static files and a REST API. The /stats endpoint returns JSON data that the frontend renders..."

**Reveal (All):**
"Finally, I reveal the correct answer. The dashboard highlights option B in green. This completes one polling cycle..."

**Closing (All):**
"This project demonstrates enterprise-grade patterns using only Java's standard library. We'd be happy to answer any questions about the implementation!"

---

## 📸 Screenshot Checklist

Before demo, take screenshots of:

- [ ] Server startup console
- [ ] Client connection console
- [ ] Dashboard "no poll" state
- [ ] Dashboard with active poll
- [ ] Dashboard with votes (mid-voting)
- [ ] Dashboard with revealed answer
- [ ] Server status output
- [ ] Code walkthrough (key classes)

---

**🎬 You're ready for an amazing demo! Good luck!**
