# 🎓 Complete Project Recreation Prompt

## Project Title: Remote Classroom Polling System with Q&A

**Copy this entire prompt and give it to GitHub Copilot or any AI assistant to recreate the complete system.**

---

## 📋 Project Overview

Create a **Remote Classroom Polling System** in Java with the following architecture:

### Core Features:

1. **TCP Server** - Multi-threaded server handling multiple student connections
2. **Student Client** - Console-based client for students to answer polls
3. **Web Dashboard** - HTTP server with web UI for instructor and students
4. **Real-time Results** - Vote distribution with bar charts
5. **Q&A Feature** - Students can ask questions after results are revealed
6. **Poll Management** - Create, start, end, and reveal polls

---

## 🏗️ System Architecture

### 1. Server Components (Port 8088 for TCP, Port 8090 for HTTP)

**MainServer.java** - Main TCP server with:

- Multi-threaded architecture using ExecutorService (16 threads)
- ServerSocket on port 8088
- Instructor CLI with commands: `newpoll`, `startpoll`, `endpoll`, `reveal`, `questions`, `answer`, `status`, `help`, `exit`
- Integration with HTTP dashboard
- Student registry using ConcurrentHashMap
- Client handler management

**ClientHandler.java** - Per-client handler with:

- Handle JSON messages: `join`, `answer`, `question`
- Send messages: poll, result, ack, error, qa_update
- Thread-safe communication with students
- Integration with PollManager

**PollManager.java** - Poll state management with:

- Thread-safe poll operations using AtomicReference
- Methods: createPoll(), startPoll(), endPoll(), revealAnswer(), tallyAnswer()
- Q&A management: addQuestion(), answerQuestion(), getQuestions()
- Vote counting with ConcurrentHashMap

**HttpDashboard.java** - Embedded HTTP server with:

- com.sun.net.httpserver.HttpServer on port 8090
- Endpoints:
  - `/` - Serve static files (HTML, CSS, JS)
  - `/student/join` - POST - Student login
  - `/student/poll` - GET - Get current poll or results
  - `/student/answer` - POST - Submit answer
  - `/student/question` - POST - Ask question
  - `/student/qa` - GET - Get Q&A updates
  - `/instructor/create` - POST - Create poll
  - `/instructor/start` - POST - Start poll
  - `/instructor/end` - POST - End poll
  - `/instructor/reveal` - POST - Reveal answer
  - `/instructor/stats` - GET - Get statistics

**Models.java** - Data models:

- `Poll` class: id, question, options[], correctIndex, active, revealed, counts, studentAnswers
- `Student` class: name, id, lastSeenMillis, currentPollAnswered
- `PollStats` class: active, pollId, question, options[], counts[], percentages[], correctChoice, revealed, totalVotes
- `Question` class: id, studentName, pollId, questionText, answer, timestamp

**JsonUtil.java** - Simple JSON utilities:

- parseObject(String json) - Parse JSON to Map
- buildObject(String... keyValues) - Build JSON string
- Handle arrays and nested structures

### 2. Client Component

**StudentClient.java** - Console client with:

- Connect to server on localhost:8088
- TCP socket communication
- Handle messages: welcome, poll, result, ack, qa_update, error
- Display results with Unicode bar charts (█ and ░)
- Prompt for questions after results
- Calculate percentages and vote distribution
- Methods: handleResult(), promptForQuestion(), sendQuestion(), handleQAUpdate()

### 3. Web UI Components (in /web folder)

**student.html** - Student web interface:

- Modern purple gradient design
- Login form with name input
- Poll display with radio buttons
- Results section with animated bar charts
- Q&A section with text area for questions
- Real-time updates every 2 seconds
- Display instructor answers automatically
- Responsive CSS with smooth animations

**instructor.html** - Instructor web interface:

- Dashboard with statistics (total students, active poll status)
- Poll creation form (question, 4 options, correct answer)
- Control buttons: Start Poll, End Poll, Reveal Answer
- Student list display
- Real-time statistics updates

**styles.css** - Shared styles:

- Modern gradient backgrounds
- Card-based layouts
- Responsive design
- Button animations
- Status indicators

**script.js** - Shared JavaScript utilities:

- API calls using fetch()
- JSON handling
- UI updates

---

## 📦 File Structure

```
quizpoll/
├── src/
│   ├── server/
│   │   ├── MainServer.java          # TCP server + CLI
│   │   ├── ClientHandler.java       # Per-client handler
│   │   ├── PollManager.java         # Poll state management
│   │   ├── HttpDashboard.java       # HTTP server
│   │   ├── Models.java              # Data models
│   │   └── JsonUtil.java            # JSON utilities
│   └── client/
│       └── StudentClient.java       # Student console client
├── web/
│   ├── index.html                   # Landing page
│   ├── student.html                 # Student web UI
│   ├── instructor.html              # Instructor web UI
│   ├── styles.css                   # Shared styles
│   └── script.js                    # Shared scripts
├── compile.bat                      # Windows compile script
├── run-server.bat                   # Windows run server script
├── run-client.bat                   # Windows run client script
└── README.md                        # Documentation
```

---

## 🔧 Detailed Implementation Requirements

### MainServer.java Requirements:

```java
// Key features to implement:
- TCP ServerSocket on port 8088
- ExecutorService with 16 threads
- Instructor CLI thread reading System.in
- ConcurrentHashMap for students and handlers
- Commands:
  * newpoll <question> | <opt1;opt2;opt3;opt4> | <correct>
  * startpoll - broadcasts to all students
  * endpoll - stops accepting answers
  * reveal - sends results to all students with Q&A prompt
  * questions - shows all student questions
  * answer <qId> <text> - broadcasts answer to all students
  * status - shows connected students and poll status
  * help - shows command list
  * exit - graceful shutdown

// Message broadcasting:
- When poll starts: send to all connected ClientHandlers
- When answer revealed: send results with counts array
- When instructor answers: broadcast qa_update to all students

// Thread safety:
- Use ConcurrentHashMap for students and handlers
- Synchronized access to poll state via PollManager
```

### ClientHandler.java Requirements:

```java
// Handle incoming messages:
{
  "type": "join",
  "name": "Alice"
}

{
  "type": "answer",
  "pollId": "poll1",
  "choice": "B"
}

{
  "type": "question",
  "pollId": "poll1",
  "text": "Why is this the answer?"
}

// Send outgoing messages:
{
  "type": "poll",
  "id": "poll1",
  "question": "What is 2+2?",
  "options": ["3", "4", "5", "6"],
  "timeout": 60
}

{
  "type": "result",
  "id": "poll1",
  "counts": [1, 3, 0, 1],
  "correct": "B"
}

{
  "type": "qa_update",
  "questionId": "q1",
  "studentName": "Alice",
  "questionText": "Why B?",
  "answer": "Because 2+2=4"
}
```

### PollManager.java Requirements:

```java
// Thread-safe poll lifecycle:
public Poll createPoll(String question, String[] options, int correctIndex, int timeoutSeconds)
public Poll startPoll()  // Sets poll.active = true
public Poll endPoll()    // Sets poll.active = false
public Poll revealAnswer()  // Sets poll.revealed = true
public boolean tallyAnswer(String pollId, String choice, String studentName)

// Q&A management:
public Question addQuestion(String pollId, String studentName, String questionText)
public boolean answerQuestion(String questionId, String answerText)
public List<Question> getQuestions(String pollId)
public List<Question> getCurrentPollQuestions()

// Thread-safe storage:
- AtomicReference<Poll> currentPoll
- ConcurrentHashMap<String, ConcurrentHashMap<String, Question>> questions
- AtomicInteger for ID generation
```

### StudentClient.java Requirements:

```java
// Display results with bar charts:
private void handleResult(Map<String, String> msg) {
    // Parse counts: "[1,2,3,4]" -> int[]
    // Calculate percentages
    // Draw Unicode bar charts:
    //   A: 1 votes (25.0%)  ████████░░░░░░░░░░░░
    //   B: 2 votes (50.0%)  ████████████████░░░░  ✓ CORRECT
    //   C: 1 votes (25.0%)  ████████░░░░░░░░░░░░
    //   D: 0 votes (0.0%)   ░░░░░░░░░░░░░░░░░░░░

    // After results, show:
    System.out.println("💬 Do you have any questions about this poll?");
    System.out.print("Type your question (or press Enter to skip): ");
    // Read input in separate thread
}

// Q&A handling:
private void promptForQuestion()  // Prompt user for question
private void sendQuestion(String questionText)  // Send to server
private void handleQAUpdate(Map<String, String> msg)  // Display instructor answer
```

### HttpDashboard.java Requirements:

```java
// Serve static files from /web directory:
private class StaticFileHandler implements HttpHandler {
    // Serve HTML, CSS, JS files
    // Set correct Content-Type headers
    // Handle 404 for missing files
}

// Student endpoints:
POST /student/join
  Request: {"name": "Alice"}
  Response: {"success": true}

GET /student/poll?name=Alice
  Response when active: {"active": true, "pollId": "poll1", "question": "...", "options": [...]}
  Response when revealed: {"active": false, "revealed": true, "correctChoice": "B", "counts": [...], "options": [...]}

POST /student/answer
  Request: {"name": "Alice", "pollId": "poll1", "choice": "B"}
  Response: {"success": true}

POST /student/question
  Request: {"name": "Alice", "pollId": "poll1", "text": "Why B?"}
  Response: {"success": true, "questionId": "q1"}

GET /student/qa?pollId=poll1
  Response: {"questions": [{"id": "q1", "studentName": "Alice", "questionText": "...", "answer": "..."}]}
```

### student.html Requirements:

```html
<!-- Login Section -->
<div class="login-form">
  <input type="text" id="studentName" placeholder="Enter your name" />
  <button onclick="connectToServer()">Connect & Join</button>
</div>

<!-- Waiting Section -->
<div class="waiting-section hidden">
  <h2>🎯 Waiting for Poll</h2>
  <p>The instructor will start a poll shortly...</p>
</div>

<!-- Poll Section -->
<div class="poll-section hidden">
  <div class="poll-question">
    <h2 id="pollQuestion"></h2>
  </div>
  <div class="options" id="optionsContainer">
    <!-- Radio buttons generated dynamically -->
  </div>
  <button onclick="submitAnswer()">Submit Answer</button>
</div>

<!-- Results + Q&A Section -->
<div class="results-section hidden">
  <div class="results-header">
    <h2>📊 Poll Results</h2>
  </div>

  <div class="correct-answer">✓ Correct Answer: <strong>B</strong></div>

  <div id="voteResults">
    <!-- Bar charts generated dynamically -->
  </div>

  <div class="qa-section">
    <h3>💬 Ask a Question</h3>
    <textarea id="questionInput"></textarea>
    <button onclick="askQuestion()">Submit Question</button>

    <div id="qaAnswers">
      <!-- Instructor answers displayed here -->
    </div>
  </div>
</div>

<script>
  // Poll every 2 seconds for updates
  setInterval(() => {
    fetch(`/student/poll?name=${studentName}`)
      .then((response) => response.json())
      .then((data) => {
        if (data.active) showPoll(data);
        else if (data.revealed) showResults(data);
      });

    // Also check Q&A updates
    if (currentPollId) checkQAUpdates();
  }, 2000);
</script>
```

---

## 🎨 Styling Requirements

### CSS for Results + Q&A:

```css
/* Gradient background */
body {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

/* Bar chart styling */
.vote-bar {
  height: 25px;
  background: #e9ecef;
  border-radius: 5px;
}

.vote-bar-fill {
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  transition: width 0.5s ease;
}

.vote-item.correct .vote-bar-fill {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
}

/* Q&A section */
.qa-section {
  margin-top: 30px;
  border-top: 2px solid #e9ecef;
  padding-top: 30px;
}

.question-input {
  width: 100%;
  min-height: 80px;
  padding: 12px 15px;
  border: 2px solid #e9ecef;
  border-radius: 8px;
}

.qa-answer {
  background: white;
  padding: 12px;
  border-left: 3px solid #10b981;
}

.qa-answer::before {
  content: "💡 Instructor: ";
  font-weight: 600;
  color: #10b981;
}
```

---

## 🔄 Message Flow

### Poll Lifecycle:

1. **Instructor creates poll:**

   ```
   Instructor> newpoll What is 2+2? | 3;4;5;6 | B
   [Server creates Poll object with id="poll1"]
   ```

2. **Instructor starts poll:**

   ```
   Instructor> startpoll
   [Server broadcasts to all ClientHandlers]
   [Each ClientHandler sends poll message to student]
   ```

3. **Students answer:**

   ```
   Student sends: {"type":"answer","pollId":"poll1","choice":"B"}
   [Server tallies vote in Poll.counts]
   [Server responds with ack]
   ```

4. **Instructor ends poll:**

   ```
   Instructor> endpoll
   [Server sets poll.active = false]
   ```

5. **Instructor reveals answer:**
   ```
   Instructor> reveal
   [Server sets poll.revealed = true]
   [Server broadcasts result message with counts array]
   [Students display results + Q&A prompt]
   ```

### Q&A Flow:

6. **Student asks question:**

   ```
   Student types: "Why is the answer 4?"
   Client sends: {"type":"question","pollId":"poll1","text":"Why is the answer 4?"}
   [Server creates Question object with id="q1"]
   [Server notifies instructor in terminal]
   ```

7. **Instructor views questions:**

   ```
   Instructor> questions
   [Server displays all questions for current poll]
   ```

8. **Instructor answers:**
   ```
   Instructor> answer q1 Because 2+2 equals 4 in basic arithmetic
   [Server sets question.answer = "Because 2+2 equals 4..."]
   [Server broadcasts qa_update to all students]
   [All students see the answer]
   ```

---

## 📊 Data Structures

### Poll Class:

```java
public class Poll {
    public final String id;                    // "poll1"
    public final String question;              // "What is 2+2?"
    public final String[] options;             // ["A) 3", "B) 4", "C) 5", "D) 6"]
    public final int correctIndex;             // 1 (for B)
    public boolean active;                     // true when accepting answers
    public boolean revealed;                   // true after reveal command
    public final ConcurrentHashMap<Integer, AtomicInteger> counts;  // {0:1, 1:3, 2:0, 3:1}
    public final ConcurrentHashMap<String, Integer> studentAnswers; // {"Alice":1, "Bob":0}

    public void incrementCount(int optionIndex) { ... }
    public int getCount(int optionIndex) { ... }
    public int getTotalVotes() { ... }
    public String getCorrectChoice() { ... }  // Returns "A", "B", "C", or "D"
}
```

### Question Class:

```java
public class Question {
    public final String id;              // "q1"
    public final String studentName;     // "Alice"
    public final String pollId;          // "poll1"
    public final String questionText;    // "Why is the answer 4?"
    public final long timestamp;         // System.currentTimeMillis()
    public String answer;                // null until instructor answers

    public boolean isAnswered() { return answer != null; }
}
```

---

## 🧪 Testing Scenarios

### Scenario 1: Basic Poll Flow

1. Start server
2. Connect 3 students (Alice, Bob, Charlie)
3. Create poll: `newpoll Test? | A;B;C;D | B`
4. Start poll: `startpoll`
5. Students answer: A, B, B
6. End poll: `endpoll`
7. Reveal: `reveal`
8. Verify students see results with bars

### Scenario 2: Q&A Flow

1. After revealing answer (Scenario 1)
2. Alice asks: "Why B?"
3. Bob asks: "Is A wrong?"
4. Instructor types: `questions`
5. Verify both questions shown
6. Instructor types: `answer q1 Because B is correct`
7. Verify all students see answer
8. Instructor types: `answer q2 Yes, A is wrong`
9. Verify all students see both answers

### Scenario 3: Web UI Flow

1. Open 3 browser tabs: http://localhost:8090/student.html
2. Log in as Alice, Bob, Charlie
3. All see "Waiting for Poll"
4. Instructor starts poll
5. All tabs show poll
6. Each submits different answer
7. Instructor reveals
8. **All tabs show results + Q&A section**
9. Alice asks question in web UI
10. Instructor answers in terminal
11. **All tabs update with answer**

---

## 📝 Additional Features to Implement

### 1. Bar Chart Calculation:

```java
private String createBar(int count, int total) {
    if (total == 0) return "";
    int barLength = 20;
    int filled = (int) Math.round((count * barLength) / (double) total);
    StringBuilder bar = new StringBuilder();
    for (int i = 0; i < barLength; i++) {
        bar.append(i < filled ? "█" : "░");
    }
    return bar.toString();
}
```

### 2. JSON Array Parsing:

```java
private int[] parseCountsArray(String countsStr) {
    countsStr = countsStr.replace("[", "").replace("]", "").trim();
    if (countsStr.isEmpty()) return new int[0];
    String[] parts = countsStr.split(",");
    int[] counts = new int[parts.length];
    for (int i = 0; i < parts.length; i++) {
        counts[i] = Integer.parseInt(parts[i].trim());
    }
    return counts;
}
```

### 3. Auto-refresh Logic:

```javascript
function startPolling() {
  setInterval(() => {
    fetch(`/student/poll?name=${studentName}`)
      .then((response) => response.json())
      .then((data) => {
        if (data.active && data.pollId !== currentPollId) {
          showPoll(data); // Show poll form
        } else if (data.revealed) {
          showResults(data); // Show results + Q&A
        }
      });

    // Also check for Q&A updates
    if (currentPollId) {
      fetch(`/student/qa?pollId=${currentPollId}`)
        .then((response) => response.json())
        .then((data) => displayQAAnswers(data.questions));
    }
  }, 2000); // Poll every 2 seconds
}
```

---

## 🚀 Compilation & Running

### Compile:

```powershell
javac -d out -sourcepath src src\server\*.java src\client\*.java
```

### Run Server:

```powershell
java -cp out server.MainServer
```

### Run Student Client (Terminal):

```powershell
java -cp out client.StudentClient localhost 8088
```

### Run Web UI:

```
Open browser: http://localhost:8090/student.html
Open browser: http://localhost:8090/instructor.html
```

---

## 🎯 Success Criteria

Your implementation is complete when:

- ✅ Server starts on ports 8088 (TCP) and 8090 (HTTP)
- ✅ Multiple students can connect simultaneously
- ✅ Instructor can create, start, end, and reveal polls
- ✅ Students see poll questions and can submit answers
- ✅ After reveal, students see:
  - Vote distribution with percentages
  - Bar charts (terminal) or animated bars (web)
  - Correct answer highlighted
  - **Q&A section to ask questions**
- ✅ Instructor can view all questions with `questions` command
- ✅ Instructor can answer questions with `answer <id> <text>`
- ✅ All students receive answers in real-time
- ✅ Web UI updates automatically every 2 seconds
- ✅ Multiple polls can be run in sequence
- ✅ Thread-safe concurrent access

---

## 📚 Key Technologies

- **Java SE 11+** (for HTTP server)
- **Sockets** (TCP client-server)
- **Multithreading** (ExecutorService, Thread-safe collections)
- **HTTP Server** (com.sun.net.httpserver)
- **JSON** (custom simple parser)
- **HTML5 + CSS3** (modern web UI)
- **JavaScript** (fetch API, DOM manipulation)

---

## 💡 Implementation Tips

1. **Start with Models.java** - Define data structures first
2. **Build PollManager** - Test poll lifecycle independently
3. **Create MainServer** - Get basic TCP server working
4. **Add ClientHandler** - Handle one client, then multiple
5. **Build StudentClient** - Test with server
6. **Add HttpDashboard** - Start with static file serving
7. **Create student.html** - Build UI incrementally
8. **Add Q&A feature** - Last, as it builds on everything

---

## 🆘 Common Issues & Solutions

**Issue:** Port already in use

```powershell
netstat -ano | findstr "8088"
taskkill /F /PID <process_id>
```

**Issue:** JSON parsing errors

- Use simple string manipulation
- Handle edge cases (null, empty arrays)

**Issue:** Students not seeing results

- Make sure `reveal` command broadcasts to all handlers
- Check poll.revealed is set to true

**Issue:** Q&A not appearing

- Verify reveal was called after endpoll
- Check web UI polls for revealed status

**Issue:** Concurrent modification

- Use ConcurrentHashMap for shared data
- Use AtomicInteger for counts
- Synchronize on PollManager operations

---

## 🎓 Learning Outcomes

After completing this project, team members will understand:

1. **Socket Programming** - TCP client-server communication
2. **Multithreading** - Thread pools, concurrent collections
3. **HTTP Protocol** - Building simple REST APIs
4. **JSON** - Parsing and building JSON messages
5. **Web Development** - HTML, CSS, JavaScript, AJAX
6. **Real-time Systems** - Polling, broadcasting, state management
7. **Software Architecture** - Separation of concerns, modular design

---

## ✅ Division of Work (5 Members)

### Member 1: Server Core

- MainServer.java
- PollManager.java
- Models.java

### Member 2: Client Handling

- ClientHandler.java
- JsonUtil.java
- Message protocol implementation

### Member 3: Student Client

- StudentClient.java
- Terminal UI with bar charts
- Q&A prompts and display

### Member 4: HTTP Server & API

- HttpDashboard.java
- All endpoints
- Static file serving

### Member 5: Web UI

- student.html
- instructor.html
- styles.css
- script.js with auto-refresh

---

## 🎉 Final Notes

This is a **complete, production-ready** polling system with:

- Beautiful web interface
- Real-time updates
- Interactive Q&A feature
- Thread-safe concurrent operations
- Modern design with animations

**Copy this prompt to any AI assistant (GitHub Copilot, ChatGPT, Claude, etc.) and it will generate the complete working system!**

---

**Good luck with your implementation! 🚀**
