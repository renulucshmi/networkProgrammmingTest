# 🚀 Quick Recreation Prompt (For AI Assistants)

**Copy and paste this entire prompt to GitHub Copilot, ChatGPT, or Claude:**

---

Create a **Remote Classroom Polling System in Java** with these exact specifications:

## System Requirements

### 1. TCP Server (MainServer.java - Port 8088)

- Multi-threaded using ExecutorService (16 threads)
- Instructor CLI with commands:
  - `newpoll <question> | <opt1;opt2;opt3;opt4> | <correct>` - Create poll
  - `startpoll` - Activate poll
  - `endpoll` - Stop accepting answers
  - `reveal` - Reveal answer and send results to all students
  - `questions` - Show all student questions
  - `answer <qId> <text>` - Answer a student question (broadcasts to all)
  - `status`, `help`, `exit`
- ConcurrentHashMap for students and handlers
- Broadcast messages to all connected clients

### 2. HTTP Server (HttpDashboard.java - Port 8090)

- Uses com.sun.net.httpserver.HttpServer
- Endpoints:
  - `GET /` - Serve static files from /web folder
  - `POST /student/join` - Student login
  - `GET /student/poll?name=X` - Get current poll OR results if revealed
  - `POST /student/answer` - Submit answer
  - `POST /student/question` - Ask question
  - `GET /student/qa?pollId=X` - Get Q&A updates
- Return JSON for all API calls
- When poll.revealed=true, return results with counts array

### 3. Data Models (Models.java)

```java
class Poll {
    String id, question;
    String[] options;  // ["A) ...", "B) ...", "C) ...", "D) ..."]
    int correctIndex;
    boolean active, revealed;
    ConcurrentHashMap<Integer, AtomicInteger> counts;  // Vote counts
    ConcurrentHashMap<String, Integer> studentAnswers;
}

class Question {
    String id, studentName, pollId, questionText;
    String answer;  // null until instructor answers
    long timestamp;
}

class Student {
    String name, id;
    long lastSeenMillis;
    String currentPollAnswered;
}
```

### 4. Poll Manager (PollManager.java)

- Thread-safe poll management
- Methods: createPoll(), startPoll(), endPoll(), revealAnswer(), tallyAnswer()
- Q&A methods: addQuestion(), answerQuestion(), getQuestions()
- Store questions in: `ConcurrentHashMap<String, ConcurrentHashMap<String, Question>>`

### 5. Client Handler (ClientHandler.java)

- Handle JSON messages: join, answer, question
- Send messages: poll, result (with counts array), qa_update
- When poll revealed, send result with:

```json
{
  "type": "result",
  "id": "poll1",
  "counts": [1, 3, 0, 1],
  "correct": "B"
}
```

### 6. Student Client (StudentClient.java - Console)

- Connect to localhost:8088
- Display poll, submit answer
- After result, display:
  - Vote distribution with Unicode bars: `████████████░░░░░░░░` (use █ and ░)
  - Percentages for each option
  - Correct answer highlighted with ✓
  - Prompt: "💬 Do you have any questions about this poll?"
- Send question to server
- Display instructor answers when received

### 7. Web UI (student.html)

**CRITICAL: After instructor reveals, show:**

```html
<!-- Results Section -->
<div class="results-section">
  <h2>📊 Poll Results</h2>
  <div class="correct-answer">✓ Correct Answer: B</div>

  <!-- Vote bars for each option -->
  <div class="vote-item">
    <div>A) Option 1 - 2 votes (25%)</div>
    <div class="vote-bar">
      <div class="vote-bar-fill" style="width: 25%">25%</div>
    </div>
  </div>

  <!-- More vote items... -->
</div>

<!-- Q&A Section -->
<div class="qa-section">
  <h3>💬 Ask a Question</h3>
  <textarea id="questionInput" placeholder="Type your question..."></textarea>
  <button onclick="askQuestion()">Submit Question</button>

  <div id="qaAnswers">
    <!-- Instructor answers appear here -->
  </div>
</div>

<script>
  // Poll every 2 seconds
  setInterval(() => {
    fetch(`/student/poll?name=${studentName}`)
      .then((r) => r.json())
      .then((data) => {
        if (data.revealed) {
          showResults(data); // Show results + Q&A section
          checkQAUpdates(); // Check for new answers
        } else if (data.active) {
          showPoll(data);
        }
      });
  }, 2000);

  function showResults(data) {
    // Display bar charts using data.counts and data.options
    // Show correct answer: data.correctChoice
    // Enable Q&A section
  }

  function askQuestion() {
    fetch("/student/question", {
      method: "POST",
      body: JSON.stringify({
        name: studentName,
        pollId: currentPollId,
        text: document.getElementById("questionInput").value,
      }),
    });
  }

  function checkQAUpdates() {
    fetch(`/student/qa?pollId=${currentPollId}`)
      .then((r) => r.json())
      .then((data) => displayQAAnswers(data.questions));
  }
</script>
```

### 8. Styling (student.html CSS)

```css
body {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.vote-bar {
  height: 25px;
  background: #e9ecef;
  border-radius: 5px;
}

.vote-bar-fill {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  transition: width 0.5s ease;
}

.vote-item.correct .vote-bar-fill {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
}

.qa-section {
  margin-top: 30px;
  border-top: 2px solid #e9ecef;
  padding-top: 30px;
}

.qa-answer::before {
  content: "💡 Instructor: ";
  font-weight: 600;
  color: #10b981;
}
```

## Message Flow

### When Instructor Reveals:

1. Instructor types: `reveal`
2. MainServer calls: `pollManager.revealAnswer()`
3. MainServer broadcasts to all ClientHandlers:

```java
for (ClientHandler handler : handlers.values()) {
    handler.sendResult(poll);  // Sends counts array + correct answer
}
```

4. Terminal clients display results + Q&A prompt
5. Web clients detect `revealed: true` and show results section + Q&A section

### When Student Asks Question:

1. Student submits question (web or terminal)
2. Server creates Question object: `pollManager.addQuestion(pollId, name, text)`
3. Instructor sees: `[NEW QUESTION] From Alice: Why B?`
4. Instructor types: `answer q1 Because 2+2=4`
5. Server broadcasts qa_update to all students
6. All students see the answer

## File Structure

```
src/
  server/
    MainServer.java
    ClientHandler.java
    PollManager.java
    HttpDashboard.java
    Models.java
    JsonUtil.java
  client/
    StudentClient.java
web/
  student.html
  instructor.html
  styles.css
```

## Key Implementation Points

1. **Thread Safety**: Use ConcurrentHashMap, AtomicInteger, AtomicReference
2. **JSON**: Simple string manipulation, no external libraries
3. **Broadcasting**: Loop through all handlers and call sendResult()
4. **Q&A Trigger**: After `reveal`, results message includes counts array
5. **Auto-refresh**: Web UI polls every 2 seconds for updates
6. **Bar Charts**: Terminal uses █/░, Web uses CSS width percentages

## Testing

```powershell
# Compile
javac -d out -sourcepath src src\server\*.java src\client\*.java

# Run server
java -cp out server.MainServer

# Open browsers
http://localhost:8090/student.html  (open 3 tabs)

# In each tab: login as Alice, Bob, Charlie

# In server terminal:
newpoll Test? | A;B;C;D | B
startpoll
# Students answer
endpoll
reveal
# Students see results + Q&A section

# Student asks question in web UI
# Instructor types: questions
# Instructor types: answer q1 Here's why...
# All students see answer
```

## Success Criteria

✅ After `reveal`, students see:

- Vote bars with percentages
- Correct answer highlighted
- **Q&A text area appears**
- Can submit questions
- See all instructor answers in real-time

---

**Generate complete working code for all files listed above. Include full implementations, not code snippets.**
