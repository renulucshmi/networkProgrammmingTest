# 👥 Team Division Guide (5 Members)

## How to Recreate This Project as a Team

### 📋 Overview

This guide helps your 5-member team efficiently recreate the Remote Classroom Polling System. Each member gets specific components to build, with clear dependencies.

---

## 🎯 Member Assignments

### **Member 1: Core Data Models & Manager**

**Difficulty:** Medium  
**Time Estimate:** 3-4 hours  
**Files to Create:**

- `src/server/Models.java`
- `src/server/PollManager.java`
- `src/server/JsonUtil.java`

**Prompt to Use:**

```
Create Java classes for a polling system:

1. Models.java with:
   - Poll class: id, question, options[], correctIndex, active, revealed,
     ConcurrentHashMap<Integer,AtomicInteger> counts, studentAnswers map
   - Student class: name, id, lastSeenMillis, currentPollAnswered
   - Question class: id, studentName, pollId, questionText, answer, timestamp
   - PollStats class: for dashboard statistics

2. PollManager.java with thread-safe methods:
   - createPoll(), startPoll(), endPoll(), revealAnswer()
   - tallyAnswer() - increments vote counts
   - addQuestion(), answerQuestion(), getQuestions()
   - Use AtomicReference<Poll> and ConcurrentHashMap for Q&A storage

3. JsonUtil.java with:
   - parseObject(String json) -> Map<String, String>
   - buildObject(String... keyValues) -> JSON string
   - Simple parsing, no external libraries
```

**Dependencies:** None (starts first)  
**Testing:** Create unit tests for poll lifecycle

---

### **Member 2: TCP Server & CLI**

**Difficulty:** Hard  
**Time Estimate:** 4-5 hours  
**Files to Create:**

- `src/server/MainServer.java`
- `compile.bat`, `run-server.bat`

**Prompt to Use:**

```
Create MainServer.java - TCP server with instructor CLI:

1. TCP ServerSocket on port 8088
2. ExecutorService with 16 threads
3. ConcurrentHashMap<String, Student> students
4. ConcurrentHashMap<String, ClientHandler> handlers
5. Instructor CLI thread reading System.in with commands:
   - newpoll <question> | <opt1;opt2;opt3;opt4> | <correct>
   - startpoll - broadcasts to all handlers
   - endpoll - stops accepting answers
   - reveal - sets revealed=true, broadcasts results to all
   - questions - shows all student questions
   - answer <qId> <text> - answers question, broadcasts to all
   - status, help, exit

6. Methods:
   - registerStudent(), unregisterStudent()
   - notifyNewQuestion() - prints to instructor console
   - broadcastQAUpdate() - sends to all handlers

7. In handleReveal():
   for (ClientHandler handler : handlers.values()) {
       handler.sendResult(poll);
   }

Use PollManager (Member 1) for all poll operations.
```

**Dependencies:** Models, PollManager (Member 1)  
**Testing:** Start server, run CLI commands

---

### **Member 3: Client Handler & Student Client**

**Difficulty:** Medium-Hard  
**Time Estimate:** 4-5 hours  
**Files to Create:**

- `src/server/ClientHandler.java`
- `src/client/StudentClient.java`
- `run-client.bat`

**Prompt to Use:**

```
Create ClientHandler.java:
- Runnable for per-client TCP connection
- Handle JSON messages: join, answer, question
- Send messages: poll, result, ack, error, qa_update
- sendResult(Poll poll): send counts array + correct answer
- sendQAUpdate(Question q): broadcast instructor answer

Create StudentClient.java:
- Connect to localhost:8088
- Send join message with student name
- Display poll, submit answer
- handleResult(): Show vote distribution with Unicode bars (█ and ░)
  Example output:
  ═══════════════════════════════════════════════════════════
  📈 POLL RESULTS
  ═══════════════════════════════════════════════════════════

  Vote Distribution:

    A: 1 votes (25.0%)  ████████░░░░░░░░░░░░
    B: 2 votes (50.0%)  ████████████████░░░░  ✓ CORRECT
    C: 1 votes (25.0%)  ████████░░░░░░░░░░░░
    D: 0 votes (0.0%)   ░░░░░░░░░░░░░░░░░░░░

  ┌──────────────────────────────────────────────────────────┐
  │ CORRECT ANSWER: B                                        │
  └──────────────────────────────────────────────────────────┘

  💬 Do you have any questions about this poll?
  Type your question (or press Enter to skip):

- promptForQuestion(): After results, ask for question
- handleQAUpdate(): Display instructor's answer

Use JsonUtil (Member 1) for JSON parsing.
```

**Dependencies:** Models, JsonUtil (Member 1)  
**Testing:** Connect multiple clients, test message flow

---

### **Member 4: HTTP Server & API**

**Difficulty:** Hard  
**Time Estimate:** 5-6 hours  
**Files to Create:**

- `src/server/HttpDashboard.java`

**Prompt to Use:**

```
Create HttpDashboard.java using com.sun.net.httpserver.HttpServer:

Port: 8090

Contexts:
1. "/" - StaticFileHandler: serve files from /web directory
   - Support .html, .css, .js files
   - Set Content-Type headers correctly

2. "/student/join" - POST
   Request: {"name":"Alice"}
   Response: {"success":true}

3. "/student/poll" - GET with ?name=Alice
   If active: {"active":true,"pollId":"poll1","question":"...","options":[...]}
   If revealed: {
     "active":false,
     "revealed":true,
     "pollId":"poll1",
     "question":"...",
     "correctChoice":"B",
     "counts":[1,2,0,1],
     "options":["A) ...","B) ...","C) ...","D) ..."]
   }
   If ended but not revealed: {"active":false,"revealed":false}

4. "/student/answer" - POST
   Request: {"name":"Alice","pollId":"poll1","choice":"B"}
   Response: {"success":true}

5. "/student/question" - POST
   Request: {"name":"Alice","pollId":"poll1","text":"Why B?"}
   Response: {"success":true,"questionId":"q1"}

6. "/student/qa" - GET with ?pollId=poll1
   Response: {
     "questions":[
       {"id":"q1","studentName":"Alice","questionText":"Why?","answer":"Because..."}
     ]
   }

7. "/instructor/create", "/instructor/start", "/instructor/end", "/instructor/reveal"

Use PollManager (Member 1) for all operations.
Add CORS headers to all responses.
```

**Dependencies:** Models, PollManager (Member 1)  
**Testing:** Test all endpoints with curl or Postman

---

### **Member 5: Web UI**

**Difficulty:** Medium  
**Time Estimate:** 4-5 hours  
**Files to Create:**

- `web/student.html`
- `web/instructor.html`
- `web/styles.css`
- `web/index.html`

**Prompt to Use:**

```
Create student.html with:

1. Login section: name input + "Connect & Join" button
2. Waiting section: "🎯 Waiting for Poll"
3. Poll section: question + radio buttons + "Submit Answer" button
4. Results section (shows after reveal):
   - Header: "📊 Poll Results"
   - Correct answer box: "✓ Correct Answer: B"
   - Vote bars for each option with percentages
   - Q&A section below with:
     * Header: "💬 Ask a Question"
     * Textarea for question
     * "Submit Question" button
     * Container for displaying instructor answers

CSS requirements:
- Purple gradient background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)
- Animated vote bars with transition
- Green bars for correct answer
- White container with border-radius and shadow

JavaScript:
- startPolling(): fetch /student/poll every 2 seconds
- If data.revealed=true: showResults(data) + show Q&A section
- askQuestion(): POST to /student/question
- checkQAUpdates(): fetch /student/qa every 2 seconds
- displayQAAnswers(): show all answered questions with styling

Vote bar HTML:
<div class="vote-item">
  <div class="vote-header">
    <span>A) Option 1</span>
    <span>2 votes</span>
  </div>
  <div class="vote-bar">
    <div class="vote-bar-fill" style="width: 50%">50%</div>
  </div>
</div>

Q&A answer styling:
.qa-answer::before {
  content: "💡 Instructor: ";
  font-weight: 600;
  color: #10b981;
}

Also create instructor.html:
- Poll creation form
- Start/End/Reveal buttons
- Statistics display
- Student list
```

**Dependencies:** HttpDashboard (Member 4) for API endpoints  
**Testing:** Open in browser, test all workflows

---

## 🔄 Integration Timeline

### Week 1: Individual Development

**Day 1-2:** Members 1, 2, 3 work independently (no dependencies)  
**Day 3-4:** Members 4, 5 start (need Member 1's output)  
**Day 5:** All members finish their components

### Week 2: Integration

**Day 6:**

- Member 2 integrates with Member 1 (Server + Models)
- Member 3 integrates with Member 1 (Client + Models)
- Member 4 integrates with Members 1, 2 (HTTP + Server)

**Day 7:**

- Member 5 integrates with Member 4 (Web UI + HTTP API)
- Full system testing

**Day 8:**

- Bug fixes
- Documentation
- Demo preparation

---

## 🧪 Testing Responsibilities

### Member 1 Tests:

- Poll lifecycle (create, start, end, reveal)
- Vote counting accuracy
- Q&A storage and retrieval
- Thread safety with concurrent access

### Member 2 Tests:

- Server accepts multiple connections
- CLI commands work correctly
- Broadcasting to all clients
- Graceful shutdown

### Member 3 Tests:

- Client connects and communicates
- Messages parsed correctly
- Results display with bar charts
- Q&A prompts appear after reveal

### Member 4 Tests:

- All endpoints return correct JSON
- CORS headers present
- Static files served correctly
- Error handling

### Member 5 Tests:

- Auto-refresh works (2-second polling)
- Results appear after reveal
- Q&A section functional
- Multiple tabs work simultaneously

---

## 📊 Integration Checklist

### Phase 1: Core Components ✅

- [ ] Models compile successfully
- [ ] PollManager unit tests pass
- [ ] JsonUtil parses sample messages

### Phase 2: Server ✅

- [ ] MainServer starts on port 8088
- [ ] CLI commands execute
- [ ] ClientHandler handles join message
- [ ] Broadcasting works to all clients

### Phase 3: Client ✅

- [ ] StudentClient connects to server
- [ ] Poll display works
- [ ] Answer submission successful
- [ ] Results show with bar charts
- [ ] Q&A prompt appears

### Phase 4: HTTP ✅

- [ ] HttpDashboard starts on port 8090
- [ ] Static files accessible
- [ ] All endpoints return valid JSON
- [ ] Poll status updates correctly

### Phase 5: Web UI ✅

- [ ] student.html loads correctly
- [ ] Login and poll flow works
- [ ] Results section appears after reveal
- [ ] Q&A section functional
- [ ] Auto-refresh works

---

## 🚨 Common Integration Issues

### Issue 1: Port Conflicts

**Symptom:** "Address already in use"  
**Solution:**

```powershell
netstat -ano | findstr "8088"
netstat -ano | findstr "8090"
taskkill /F /PID <process_id>
```

### Issue 2: JSON Parsing Errors

**Symptom:** Messages not parsed correctly  
**Solution:** Use Member 1's JsonUtil consistently. Test with sample JSON first.

### Issue 3: Results Not Showing

**Symptom:** Web UI doesn't show results after reveal  
**Solution:**

- Check Member 4's /student/poll returns `revealed: true`
- Check Member 5's showResults() is called when revealed=true
- Verify Member 2's handleReveal() broadcasts to all handlers

### Issue 4: Q&A Not Working

**Symptom:** Questions submitted but not visible  
**Solution:**

- Check Member 1's PollManager stores questions correctly
- Check Member 4's /student/qa endpoint returns questions
- Check Member 5's auto-refresh calls checkQAUpdates()

### Issue 5: Concurrent Access Errors

**Symptom:** ConcurrentModificationException  
**Solution:** Use ConcurrentHashMap, never iterate and modify simultaneously

---

## 📝 Communication Protocol

### Daily Standup (15 min):

1. What did you complete yesterday?
2. What are you working on today?
3. Any blockers?

### Integration Meetings:

- **Day 3:** Members 1, 2, 3 sync on Models usage
- **Day 5:** Members 1, 4, 5 sync on API contracts
- **Day 6:** Full team integration test

### Code Sharing:

- Use Git with separate branches per member
- Merge to `main` only after testing
- Tag releases: v1.0-member1, v1.0-member2, etc.

---

## 🎯 Demo Preparation

### Demo Script (10 minutes):

**Minute 0-2:** Show Architecture

- Member 1 explains data models
- Member 2 shows server architecture

**Minute 2-4:** Start System

- Member 2 starts server, shows CLI
- Member 5 opens web UI (3 tabs)

**Minute 4-6:** Run Poll

- Member 2 creates poll via CLI
- Member 5 shows students answering in web UI
- Member 3 shows terminal client answering

**Minute 6-8:** Q&A Feature ⭐

- Member 2 reveals answer
- Member 5 shows results + Q&A section appearing
- Students ask questions
- Member 2 answers via CLI
- Member 5 shows answers appearing in real-time

**Minute 8-10:** Technical Deep Dive

- Member 4 shows HTTP endpoints with Postman
- Member 1 explains thread safety
- Q&A from audience

---

## 🏆 Success Criteria

Your team succeeds when:

✅ All 5 members understand their components  
✅ Integration works on first try (or close!)  
✅ Poll lifecycle flows smoothly  
✅ Q&A feature works in both terminal and web  
✅ Multiple students can use simultaneously  
✅ Code is clean and documented  
✅ Demo runs without errors

---

## 📚 Resources for Each Member

### Member 1:

- Java Concurrency tutorial
- AtomicReference, ConcurrentHashMap docs

### Member 2:

- Java ServerSocket tutorial
- ExecutorService and thread pools

### Member 3:

- Java Socket (client) tutorial
- BufferedReader/PrintWriter

### Member 4:

- com.sun.net.httpserver JavaDoc
- HTTP status codes reference

### Member 5:

- JavaScript fetch API
- CSS animations tutorial
- HTML5 forms

---

## 💡 Pro Tips

1. **Start with Member 1** - Everyone needs Models and PollManager
2. **Use the prompts** - Copy-paste to AI assistants for quick generation
3. **Test individually** - Don't wait for integration
4. **Communicate early** - Share interfaces/contracts immediately
5. **Version control** - Commit often with clear messages
6. **Document as you go** - Add comments while coding

---

## 🎉 Final Checklist

Before demo:

- [ ] All files compile without errors
- [ ] Server starts on both ports
- [ ] 3+ students can connect simultaneously
- [ ] Poll flow works end-to-end
- [ ] Results display correctly
- [ ] Q&A section appears after reveal
- [ ] Questions can be submitted
- [ ] Instructor can answer questions
- [ ] All students see answers
- [ ] Code is committed to Git
- [ ] README.md is updated
- [ ] Demo script prepared

---

**Good luck with your team project! Each member plays a crucial role! 🚀**
