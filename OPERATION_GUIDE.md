# 🎯 Step-by-Step Operation Guide

This guide will walk you through operating the Remote Classroom Polling System from start to finish.

---

## 📋 Prerequisites Checklist

Before starting, ensure:

- [ ] All files are compiled (run `compile.bat` or `javac -d out -sourcepath src src\server\*.java src\client\*.java`)
- [ ] The `out/` directory contains compiled `.class` files
- [ ] The `web/` directory contains all HTML files
- [ ] Ports 8088 (TCP) and 8090 (HTTP) are available
- [ ] You have multiple browser windows/tabs ready (for testing)

---

## 🚀 Part 1: Starting the System

### Step 1: Open Your Project Directory

Open PowerShell and navigate to your project:

```powershell
cd "c:\Users\Lenovo\Documents\uni\5th Sem\Network Programming\assignment\New folder\quizpoll"
```

### Step 2: Start the Server

Run the server:

```powershell
java -cp out server.MainServer
```

**Expected Output:**

```
╔════════════════════════════════════════════════════════════╗
║   Remote Classroom Polling System - Server Started       ║
╚════════════════════════════════════════════════════════════╝
[MainServer] TCP server listening on port 8088
[HttpDashboard] Dashboard server started on port 8090
[HttpDashboard] Open http://localhost:8090/ in your browser
[MainServer] Ready to accept student connections...

Available Commands:
  newpoll <question> | <opt1>;<opt2>;<opt3>;<opt4> | <correct>
  startpoll
  endpoll
  reveal
  exit

Instructor>
```

✅ **Server is now running!**

---

## 🎓 Part 2: Option A - Using Web Interfaces (Recommended for Demo)

### Step 3A: Open the Live Dashboard (for projection)

1. Open your web browser
2. Navigate to: `http://localhost:8090/`
3. **Keep this window open** - This will show live results

**What you'll see:**

- "Waiting for poll..." message
- Clean purple gradient interface
- Ready to display poll results

### Step 4A: Open Instructor Control Panel

1. Open a **new browser tab**
2. Navigate to: `http://localhost:8090/instructor.html`
3. **Keep this tab open** - This is your control panel

**What you'll see:**

- Poll creation form
- Statistics dashboard (0 students, 0 votes)
- Control buttons (Start Poll, End Poll, Reveal Answer)
- Connected students list (empty)

### Step 5A: Create Your First Poll

In the **Instructor Panel**:

1. Fill in the form:

   ```
   Question: What is the capital of France?
   Option A: London
   Option B: Paris
   Option C: Berlin
   Option D: Madrid
   Correct Answer: B (select from dropdown)
   ```

2. Click **"Create Poll"** button

**Expected Result:**

- Success message appears
- "Current Poll" section shows your question
- Poll is created but NOT yet active (students can't see it yet)

### Step 6A: Open Student Interfaces

Open **3-4 new browser tabs** (or use different browsers/devices):

**Student 1:**

1. Navigate to: `http://localhost:8090/student.html`
2. Enter name: **Alice**
3. Click **"Join Session"**
4. You'll see "Waiting for poll..." status

**Student 2:**

1. Open another tab: `http://localhost:8090/student.html`
2. Enter name: **Bob**
3. Click **"Join Session"**

**Student 3:**

1. Open another tab: `http://localhost:8090/student.html`
2. Enter name: **Carol**
3. Click **"Join Session"**

**Student 4:**

1. Open another tab: `http://localhost:8090/student.html`
2. Enter name: **Dave**
3. Click **"Join Session"**

**What happens:**

- Instructor Panel updates to show 4 connected students
- Statistics show "Total Students: 4"
- Each student sees "Waiting for poll..." message

### Step 7A: Start the Poll

In the **Instructor Panel**:

1. Click the **"Start Poll"** button (green button)
2. **Watch the magic happen!** ✨

**What happens across all interfaces:**

📊 **Live Dashboard:**

- Poll question appears: "What is the capital of France?"
- Four options displayed with progress bars
- All at 0% initially

👨‍🎓 **Student Interfaces (all 4):**

- Poll question appears automatically
- Radio buttons for A/B/C/D options
- "Submit Answer" button becomes available
- Status shows "Active Poll"

👨‍🏫 **Instructor Panel:**

- "Current Poll" status changes to "Active: Yes"
- Connected students list updates

### Step 8A: Students Submit Answers

Go to each **student tab** and submit answers:

**Alice's tab:**

1. Select **B (Paris)**
2. Click **"Submit Answer"**
3. See "Answer Submitted Successfully!" message

**Bob's tab:**

1. Select **B (Paris)**
2. Click **"Submit Answer"**

**Carol's tab:**

1. Select **A (London)** (wrong answer, for demo)
2. Click **"Submit Answer"**

**Dave's tab:**

1. Select **C (Berlin)** (wrong answer, for demo)
2. Click **"Submit Answer"**

**Watch real-time updates on:**

📊 **Live Dashboard:**

- Progress bars grow as votes come in
- B: 50% (2 votes)
- A: 25% (1 vote)
- C: 25% (1 vote)
- D: 0% (0 votes)

👨‍🏫 **Instructor Panel:**

- "Total Votes: 4"
- Checkmarks appear next to student names who answered

### Step 9A: End the Poll

In the **Instructor Panel**:

1. Click **"End Poll"** button (red button)

**What happens:**

- Poll stops accepting new answers
- Students can no longer submit (if they haven't yet)
- Dashboard continues showing current results

### Step 10A: Reveal the Answer

In the **Instructor Panel**:

1. Click **"Reveal Answer"** button (red button)

**What happens on Live Dashboard:**

- Option B (Paris) turns **GREEN** (correct answer)
- Other options remain normal
- Everyone can now see the correct answer!

### Step 11A: Create Another Poll

Repeat from Step 5A with a new question:

```
Question: What is 2 + 2?
Option A: 3
Option B: 4
Option C: 5
Option D: 22
Correct Answer: B
```

Then: Create → Start → Students Answer → End → Reveal

---

## 💻 Part 2: Option B - Using Java TCP Clients (Alternative)

If you prefer console-based clients instead of web browsers:

### Step 3B: Start TCP Student Clients

Open **3 separate PowerShell windows** and run:

**Terminal 1:**

```powershell
cd "c:\Users\Lenovo\Documents\uni\5th Sem\Network Programming\assignment\New folder\quizpoll"
java -cp out client.StudentClient Alice
```

**Terminal 2:**

```powershell
cd "c:\Users\Lenovo\Documents\uni\5th Sem\Network Programming\assignment\New folder\quizpoll"
java -cp out client.StudentClient Bob
```

**Terminal 3:**

```powershell
cd "c:\Users\Lenovo\Documents\uni\5th Sem\Network Programming\assignment\New folder\quizpoll"
java -cp out client.StudentClient Carol
```

**Expected Output (each terminal):**

```
╔════════════════════════════════════════╗
║   Remote Classroom Polling System     ║
║          Student Client               ║
╚════════════════════════════════════════╝
[StudentClient] Connected to server at localhost:8088
[StudentClient] Joined session as: Alice
[StudentClient] Waiting for poll...

Type 'exit' to quit.
Alice>
```

### Step 4B: Create Poll Using CLI

In the **server terminal** (where MainServer is running):

```
Instructor> newpoll What is the capital of France? | London;Paris;Berlin;Madrid | B
```

**Server Output:**

```
[PollManager] Poll created: poll1 - What is the capital of France?
```

### Step 5B: Start the Poll

In the **server terminal**:

```
Instructor> startpoll
```

**Expected Output:**

**Server:**

```
[PollManager] Poll started: poll1
[Broadcast] Sent poll to 3 students
```

**All Student Terminals:**

```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
📊 NEW POLL: poll1
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Question: What is the capital of France?

  (A) London
  (B) Paris
  (C) Berlin
  (D) Madrid

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Enter your answer (A/B/C/D):
```

### Step 6B: Students Submit Answers

**Alice's terminal:**

```
Alice> B
```

**Bob's terminal:**

```
Bob> B
```

**Carol's terminal:**

```
Carol> A
```

**Server shows:**

```
[PollManager] Answer recorded: B for poll1
[PollManager] Answer recorded: B for poll1
[PollManager] Answer recorded: A for poll1
```

### Step 7B: End the Poll

In the **server terminal**:

```
Instructor> endpoll
```

### Step 8B: Reveal Answer

In the **server terminal**:

```
Instructor> reveal
```

**All Student Terminals show:**

```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
📊 POLL RESULTS: poll1
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Question: What is the capital of France?

Results:
  (A) London    : ████░░░░░░ 33.3% (1 vote)
  (B) Paris     : ████████░░ 66.7% (2 votes) ✓ CORRECT
  (C) Berlin    : ░░░░░░░░░░ 0.0% (0 votes)
  (D) Madrid    : ░░░░░░░░░░ 0.0% (0 votes)

Total votes: 3
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```

---

## 🎭 Part 3: Mixed Mode (Web + TCP Clients Together)

**You can mix both!** The system supports both simultaneously:

1. Start server
2. Open web instructor panel (`http://localhost:8090/instructor.html`)
3. Start 2 TCP clients: `java -cp out client.StudentClient Alice`
4. Open 2 web students: `http://localhost:8090/student.html` (Bob, Carol)
5. Create poll via web instructor panel
6. All 4 students (TCP + Web) receive the poll!

---

## 📊 Part 4: Using the Live Dashboard

At any time during polling:

1. Open `http://localhost:8090/` in a browser
2. **Project this on a screen** (if in classroom)
3. Everyone can see:
   - Current poll question
   - Live vote counts and percentages
   - Visual bar chart
   - Correct answer (when revealed)

**Auto-refreshes every second!**

---

## 🎬 Part 5: Complete Demo Workflow

Here's a full 5-minute demo script:

### Minute 1: Setup

1. Start server
2. Open dashboard on projector: `http://localhost:8090/`
3. Open instructor panel: `http://localhost:8090/instructor.html`

### Minute 2: Students Join

4. Open 4-5 student tabs: `http://localhost:8090/student.html`
5. Each enters a name (Alice, Bob, Carol, Dave, Eve)
6. Instructor panel shows all connected students

### Minute 3: First Poll

7. Create poll: "What is 2+2?"
8. Start poll
9. Students submit answers (some correct, some wrong)
10. Watch dashboard update in real-time

### Minute 4: Results

11. End poll
12. Reveal answer
13. Dashboard highlights correct answer in green
14. Discuss results

### Minute 5: Second Poll

15. Create another poll: "What is the capital of Japan?"
16. Start → Answer → End → Reveal
17. Show how system handles multiple polls

**Demo complete!** ✨

---

## 🛑 Part 6: Shutting Down

### Option 1: Graceful Shutdown

In the **server terminal**:

```
Instructor> exit
```

**Expected Output:**

```
[MainServer] Shutting down server...
[HttpDashboard] Dashboard server stopped
[MainServer] Server shutdown complete.
```

### Option 2: Force Stop

Press **Ctrl+C** in the server terminal.

### Cleanup

All TCP clients will automatically disconnect when server stops.  
Close all browser tabs.

---

## 🔧 Troubleshooting

### Problem: "Address already in use"

**Solution 1:** Stop existing server

```powershell
# Find process using port 8088
netstat -ano | Select-String "8088"

# Kill the process (replace XXXX with PID)
taskkill /F /PID XXXX
```

**Solution 2:** Use different ports (requires code change)

### Problem: "Name already taken"

**Solution:** Each student needs a unique name. Close old tabs before rejoining.

### Problem: Web page not loading

**Solution:**

1. Verify server is running
2. Check URL is correct: `http://localhost:8090/`
3. Ensure `web/` folder exists with HTML files

### Problem: Poll not appearing for students

**Solution:**

1. Make sure you clicked "Start Poll" (not just "Create Poll")
2. Students must be connected BEFORE starting poll (or refresh their page)
3. Check server console for broadcast messages

### Problem: Dashboard shows old data

**Solution:** Refresh the page (F5)

---

## 📝 Quick Reference Commands

### Server CLI Commands

```
newpoll <question> | <opt1>;<opt2>;<opt3>;<opt4> | <correct>
startpoll
endpoll
reveal
exit
```

### Student Client Commands

```
A / B / C / D  - Submit answer
exit           - Disconnect
```

### URLs

```
Dashboard:         http://localhost:8090/
Student Interface: http://localhost:8090/student.html
Instructor Panel:  http://localhost:8090/instructor.html
```

---

## 🎯 Tips for Great Demo

1. **Preparation:**

   - Test everything before the actual demo
   - Have browser tabs pre-opened
   - Prepare 2-3 interesting poll questions

2. **Presentation:**

   - Project the live dashboard on a screen
   - Use web interfaces (more impressive than CLI)
   - Show real-time updates as students answer
   - Demonstrate both correct and incorrect answers

3. **Explanation Points:**

   - Highlight **multithreading** (multiple simultaneous clients)
   - Mention **TCP sockets** for client connections
   - Explain **HTTP REST API** for web interfaces
   - Emphasize **thread-safety** (ConcurrentHashMap)
   - Point out **no external libraries** (pure Java standard library)

4. **Common Questions:**
   - "How many students can connect?" → Thread pool of 16, but can be increased
   - "Is it secure?" → No authentication (demo system), can be added
   - "Can students change answers?" → No, first submission is final
   - "Does it work on different networks?" → Yes, change localhost to server IP

---

## 🎓 For Your Assignment Report

Include these screenshots:

1. ✅ Server startup console
2. ✅ Multiple student connections (web interface)
3. ✅ Instructor control panel with statistics
4. ✅ Live dashboard showing poll results
5. ✅ Bar chart with correct answer highlighted (green)
6. ✅ Network connections (netstat output)
7. ✅ Code structure (file tree)

---

## 📚 Additional Resources

- **README.md** - Project overview and quick start
- **ARCHITECTURE.md** - Technical design details
- **WEB_UI_GUIDE.md** - Detailed web interface documentation
- **DEMO.md** - Demo script and examples

---

**🎉 You're ready to run your polling system! Good luck with your demo!**
