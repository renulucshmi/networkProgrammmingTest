# System Architecture

## Remote Classroom Polling System

---

## High-Level Architecture

```
┌──────────────────────────────────────────────────────────────────┐
│                        SERVER (MainServer)                       │
│                                                                  │
│  ┌────────────────────────────────────────────────────────┐    │
│  │              TCP Server (Port 8088)                     │    │
│  │  - ServerSocket accepting connections                   │    │
│  │  - ExecutorService thread pool (16 threads)             │    │
│  │  - ClientHandler per student connection                 │    │
│  └────────────────────────────────────────────────────────┘    │
│                                                                  │
│  ┌────────────────────────────────────────────────────────┐    │
│  │            HTTP Server (Port 8090)                      │    │
│  │  - com.sun.net.httpserver.HttpServer                    │    │
│  │  - GET / (index.html)                                   │    │
│  │  - GET /stats (JSON endpoint)                           │    │
│  └────────────────────────────────────────────────────────┘    │
│                                                                  │
│  ┌────────────────────────────────────────────────────────┐    │
│  │         Thread-Safe State (PollManager)                 │    │
│  │  - AtomicReference<Poll> currentPoll                    │    │
│  │  - ConcurrentHashMap<Integer, AtomicInteger> counts     │    │
│  │  - ConcurrentHashMap<String, Student> students          │    │
│  └────────────────────────────────────────────────────────┘    │
│                                                                  │
│  ┌────────────────────────────────────────────────────────┐    │
│  │          Instructor CLI (Separate Thread)               │    │
│  │  - newpoll, startpoll, endpoll, reveal, status, exit    │    │
│  └────────────────────────────────────────────────────────┘    │
└──────────────────────────────────────────────────────────────────┘
                     ▲                        ▲
                     │                        │
        TCP (8088)   │                        │  HTTP (8090)
                     │                        │
        ┌────────────┴──────────┐    ┌───────┴──────────┐
        │                       │    │                   │
   ┌────▼─────┐    ┌──────▼────┐   │  ┌──────▼─────┐   │
   │ Student  │    │  Student  │   │  │   Web      │   │
   │ Client 1 │    │  Client 2 │   │  │ Dashboard  │   │
   │ (Alice)  │    │  (Bob)    │   │  │ (Browser)  │   │
   └──────────┘    └───────────┘   │  └────────────┘   │
                                    │                   │
                        ┌──────▼────┐    Fetches /stats
                        │  Student  │    every 1 second
                        │  Client N │
                        │  (Carol)  │
                        └───────────┘
```

---

## Component Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                          SERVER SIDE                            │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌──────────────┐       ┌──────────────┐                       │
│  │ MainServer   │──────▶│ PollManager  │                       │
│  │              │       │              │                       │
│  │ - TCP Loop   │       │ - createPoll │                       │
│  │ - CLI Thread │       │ - startPoll  │                       │
│  │ - Registry   │       │ - endPoll    │                       │
│  └──────┬───────┘       │ - reveal     │                       │
│         │               │ - tallyAnswer│                       │
│         │               └──────────────┘                       │
│         │                                                      │
│         ▼                                                      │
│  ┌──────────────┐                                             │
│  │ClientHandler │ (one per student)                           │
│  │              │                                             │
│  │ - handleJoin │                                             │
│  │ - handleAnswer                                             │
│  │ - sendPoll   │                                             │
│  │ - sendResult │                                             │
│  └──────┬───────┘                                             │
│         │                                                      │
│         │ uses                                                │
│         ▼                                                      │
│  ┌──────────────┐       ┌──────────────┐                      │
│  │  JsonUtil    │       │   Models     │                      │
│  │              │       │              │                      │
│  │ - parseObject│       │ - Poll       │                      │
│  │ - buildObject│       │ - Student    │                      │
│  │ - buildArray │       │ - PollStats  │                      │
│  └──────────────┘       └──────────────┘                      │
│                                                                │
│  ┌──────────────────────────────────────┐                     │
│  │      HttpDashboard                   │                     │
│  │                                      │                     │
│  │  - StaticFileHandler (/, /styles.css)│                     │
│  │  - StatsHandler (/stats)             │                     │
│  │                                      │                     │
│  │  Uses PollManager.getStats()         │                     │
│  └──────────────────────────────────────┘                     │
│                                                                │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                          CLIENT SIDE                            │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌──────────────────────────────────────┐                      │
│  │      StudentClient                   │                      │
│  │                                      │                      │
│  │  - connect()                         │                      │
│  │  - sendJoin()                        │                      │
│  │  - listenForMessages() [Thread]      │                      │
│  │  - handlePoll()                      │                      │
│  │  - sendAnswer()                      │                      │
│  │  - promptForAnswer() [Thread]        │                      │
│  └──────────────────────────────────────┘                      │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                      WEB DASHBOARD (FRONTEND)                   │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────┐        │
│  │ index.html  │───▶│ styles.css  │    │ script.js   │        │
│  │             │    │             │    │             │        │
│  │ - Layout    │    │ - Gradient  │    │ - fetch()   │        │
│  │ - Structure │    │ - Progress  │    │ - setInterval        │
│  │             │    │   bars      │    │ - render()  │        │
│  └─────────────┘    │ - Animation │    └─────────────┘        │
│                     └─────────────┘                            │
│                                                                 │
│  Fetches: GET /stats every 1000ms                              │
│  Displays: Live counts, percentages, correct answer            │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

## Thread Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        MAIN SERVER JVM                          │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  [Main Thread]                                                  │
│  └─▶ MainServer.main()                                          │
│      └─▶ ServerSocket.accept() loop                             │
│          └─▶ Submit ClientHandler to thread pool                │
│                                                                 │
│  [CLI Thread] (daemon)                                          │
│  └─▶ runCLI()                                                   │
│      └─▶ Scanner.nextLine() blocking                            │
│          └─▶ handleCommand()                                    │
│              ├─▶ PollManager.createPoll()                       │
│              ├─▶ PollManager.startPoll()                        │
│              ├─▶ broadcast to all ClientHandlers                │
│              └─▶ PollManager.endPoll()                          │
│                                                                 │
│  [HTTP Server Threads] (managed by HttpServer)                  │
│  └─▶ Handle GET / requests                                      │
│  └─▶ Handle GET /stats requests                                 │
│      └─▶ PollManager.getStats()                                 │
│                                                                 │
│  [ExecutorService Thread Pool] (size: 16)                       │
│  ├─▶ [Worker 1] ClientHandler for Alice                         │
│  │   └─▶ BufferedReader.readLine() blocking                     │
│  │       └─▶ handleMessage()                                    │
│  │           ├─▶ handleJoin() → register student                │
│  │           └─▶ handleAnswer() → PollManager.tallyAnswer()     │
│  │                                                              │
│  ├─▶ [Worker 2] ClientHandler for Bob                           │
│  │   └─▶ ... (same as Worker 1)                                 │
│  │                                                              │
│  ├─▶ [Worker 3] ClientHandler for Carol                         │
│  │   └─▶ ... (same as Worker 1)                                 │
│  │                                                              │
│  └─▶ [Workers 4-16] Available for more connections              │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘

Thread Synchronization:
- ConcurrentHashMap<String, Student> students
- ConcurrentHashMap<String, ClientHandler> handlers
- AtomicReference<Poll> currentPoll
- ConcurrentHashMap<Integer, AtomicInteger> vote counts
```

---

## Data Flow

### Flow 1: Creating and Starting a Poll

```
[Instructor]                [CLI Thread]              [PollManager]
     │                           │                          │
     │  newpoll <Q>|<opts>|<C>   │                          │
     ├──────────────────────────▶│                          │
     │                           │  createPoll()            │
     │                           ├─────────────────────────▶│
     │                           │                          │
     │                           │  ◀────────────────────────┤
     │                           │      Poll object         │
     │  startpoll                │                          │
     ├──────────────────────────▶│                          │
     │                           │  startPoll()             │
     │                           ├─────────────────────────▶│
     │                           │  (set active=true)       │
     │                           │                          │
     │                           │  Broadcast to all        │
     │                           │  ClientHandlers          │
     │                           │                          │
     │                           │                          │
                                 ▼                          ▼
                    [ClientHandler 1]              [ClientHandler 2]
                           │                              │
                    sendPoll()                      sendPoll()
                           │                              │
                           ▼                              ▼
                    [Student Alice]                [Student Bob]
```

### Flow 2: Student Submitting an Answer

```
[Student Alice]        [ClientHandler]         [PollManager]
     │                       │                      │
     │  Enter choice: B      │                      │
     │  (in terminal)        │                      │
     │                       │                      │
     │  {"type":"answer",    │                      │
     │   "pollId":"poll1",   │                      │
     │   "choice":"B"}       │                      │
     ├──────────────────────▶│                      │
     │                       │  handleAnswer()      │
     │                       │                      │
     │                       │  tallyAnswer()       │
     │                       ├─────────────────────▶│
     │                       │                      │
     │                       │                 Increment
     │                       │           counts[1].incrementAndGet()
     │                       │                      │
     │                       │  ◀────────────────────┤
     │                       │  (success)            │
     │                       │                      │
     │  {"type":"ack",       │                      │
     │   "message":"..."}    │                      │
     │  ◀────────────────────┤                      │
     │                       │                      │
```

### Flow 3: Dashboard Fetching Live Stats

```
[Web Browser]         [HttpDashboard]         [PollManager]
     │                       │                      │
     │  GET /stats           │                      │
     ├──────────────────────▶│                      │
     │                       │  getStats()          │
     │                       ├─────────────────────▶│
     │                       │                      │
     │                       │              Create PollStats
     │                       │         (snapshot of current state)
     │                       │                      │
     │                       │  ◀────────────────────┤
     │                       │   PollStats object   │
     │                       │                      │
     │                       │  buildStatsJson()    │
     │                       │                      │
     │  JSON response        │                      │
     │  (counts, %)          │                      │
     │  ◀────────────────────┤                      │
     │                       │                      │
     │  script.js renders    │                      │
     │  the UI               │                      │
     │                       │                      │

     [After 1 second]
     │                       │                      │
     │  GET /stats (again)   │                      │
     ├──────────────────────▶│                      │
     │  ... repeats ...      │                      │
```

---

## Wire Protocol (JSON over TCP)

### Message Types

#### Client → Server

**1. Join**

```json
{
  "type": "join",
  "name": "Alice"
}
```

**2. Answer**

```json
{
  "type": "answer",
  "pollId": "poll1",
  "choice": "B"
}
```

#### Server → Client

**1. Welcome**

```json
{
  "type": "welcome",
  "message": "Welcome Alice!",
  "studentId": "student_1234567890"
}
```

**2. Poll**

```json
{
  "type": "poll",
  "id": "poll1",
  "question": "What is 2+2?",
  "options": ["A)1", "B)4", "C)5", "D)8"],
  "timeout": 60
}
```

**3. Acknowledgment**

```json
{
  "type": "ack",
  "message": "Answer received: B"
}
```

**4. Result**

```json
{
  "type": "result",
  "id": "poll1",
  "counts": [0, 5, 1, 0],
  "correct": "B"
}
```

**5. Error**

```json
{
  "type": "error",
  "message": "Already answered this poll"
}
```

---

## HTTP API

### Endpoints

#### `GET /`

Returns: `web/index.html`
Content-Type: `text/html`

#### `GET /styles.css`

Returns: `web/styles.css`
Content-Type: `text/css`

#### `GET /script.js`

Returns: `web/script.js`
Content-Type: `application/javascript`

#### `GET /stats`

Returns: JSON poll statistics
Content-Type: `application/json`

**Response Format:**

```json
{
  "active": true,
  "pollId": "poll1",
  "question": "What is 2+2?",
  "options": ["A)1", "B)4", "C)5", "D)8"],
  "counts": [0, 5, 1, 0],
  "percentages": [0.0, 83.3, 16.7, 0.0],
  "totalVotes": 6,
  "revealed": false,
  "correct": null
}
```

---

## Concurrency Model

### Thread-Safe Data Structures

```java
// Student registry
ConcurrentHashMap<String, Student> students

// Client handler registry
ConcurrentHashMap<String, ClientHandler> handlers

// Current poll (atomic reference swap)
AtomicReference<Poll> currentPoll

// Vote counts per option (atomic increment)
ConcurrentHashMap<Integer, AtomicInteger> counts
```

### Synchronization Strategy

- **No explicit locks** - rely on concurrent collections
- **Atomic operations** - AtomicInteger.incrementAndGet()
- **Atomic reference swap** - AtomicReference.set()
- **Thread-safe broadcasts** - iterate over concurrent map

---

## Network Programming Concepts

| Concept                    | Implementation                       | Location             |
| -------------------------- | ------------------------------------ | -------------------- |
| **TCP Server**             | `ServerSocket.accept()`              | `MainServer.java`    |
| **TCP Client**             | `Socket` connection                  | `StudentClient.java` |
| **Multithreading**         | `ExecutorService`                    | `MainServer.java`    |
| **Thread Pool**            | `Executors.newFixedThreadPool(16)`   | `MainServer.java`    |
| **Thread per Client**      | `ClientHandler implements Runnable`  | `ClientHandler.java` |
| **Thread Synchronization** | `ConcurrentHashMap`, `AtomicInteger` | `PollManager.java`   |
| **Embedded HTTP Server**   | `com.sun.net.httpserver.HttpServer`  | `HttpDashboard.java` |
| **Wire Protocol**          | Line-delimited JSON                  | All                  |
| **Request/Response**       | Client sends, server acknowledges    | All                  |
| **Broadcasting**           | Iterate handlers, send to all        | `MainServer.java`    |
| **Non-blocking Input**     | Separate threads for I/O             | `StudentClient.java` |

---

**This architecture demonstrates enterprise-grade network programming patterns in plain Java!**
