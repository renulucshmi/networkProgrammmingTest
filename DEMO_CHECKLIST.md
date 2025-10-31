# 📋 Quick Demo Checklist

Print this page and check off items as you go!

---

## 🔧 PRE-DEMO SETUP (Do this before your presentation)

- [ ] **Compile the project**

  ```powershell
  javac -d out -sourcepath src src\server\*.java src\client\*.java
  ```

- [ ] **Verify files exist**

  - [ ] `out/` directory with `.class` files
  - [ ] `web/index.html` (dashboard)
  - [ ] `web/student.html` (student UI)
  - [ ] `web/instructor.html` (instructor UI)

- [ ] **Check ports are free**

  ```powershell
  netstat -ano | Select-String "8088|8090"
  ```

  (Should return nothing - ports should be free)

- [ ] **Prepare poll questions** (write 2-3 questions ahead of time)
  - Question 1: ****************\_****************
  - Question 2: ****************\_****************
  - Question 3: ****************\_****************

---

## 🚀 LIVE DEMO STEPS

### Phase 1: Start Server (30 seconds)

- [ ] **Step 1:** Open PowerShell in project directory

  ```powershell
  cd "c:\Users\Lenovo\Documents\uni\5th Sem\Network Programming\assignment\New folder\quizpoll"
  ```

- [ ] **Step 2:** Start server

  ```powershell
  java -cp out server.MainServer
  ```

- [ ] **Step 3:** Verify server started
  - [ ] "Server Started" message appears
  - [ ] Port 8088 listening
  - [ ] Port 8090 listening

---

### Phase 2: Open Web Interfaces (1 minute)

- [ ] **Step 4:** Open dashboard (for projection)

  - Browser → `http://localhost:8090/`
  - [ ] Shows "Waiting for poll..."

- [ ] **Step 5:** Open instructor panel

  - New tab → `http://localhost:8090/instructor.html`
  - [ ] Shows poll creation form
  - [ ] Statistics show 0 students

- [ ] **Step 6:** Open 4-5 student tabs

  - Tab 1 → `http://localhost:8090/student.html` → Name: **Alice**
  - Tab 2 → `http://localhost:8090/student.html` → Name: **Bob**
  - Tab 3 → `http://localhost:8090/student.html` → Name: **Carol**
  - Tab 4 → `http://localhost:8090/student.html` → Name: **Dave**
  - Tab 5 → `http://localhost:8090/student.html` → Name: **Eve**

- [ ] **Verify:** Instructor panel shows 5 connected students

---

### Phase 3: First Poll (2 minutes)

- [ ] **Step 7:** Create poll (in instructor panel)

  - Question: What is the capital of France?
  - A: London
  - B: Paris ✓
  - C: Berlin
  - D: Madrid
  - [ ] Click "Create Poll"

- [ ] **Step 8:** Start poll

  - [ ] Click "Start Poll" button
  - [ ] All student tabs show the question

- [ ] **Step 9:** Students answer

  - [ ] Alice → B (correct)
  - [ ] Bob → B (correct)
  - [ ] Carol → A (wrong)
  - [ ] Dave → C (wrong)
  - [ ] Eve → B (correct)

- [ ] **Step 10:** Watch dashboard update in real-time

  - [ ] Progress bars grow
  - [ ] Percentages update

- [ ] **Step 11:** End poll

  - [ ] Click "End Poll" button

- [ ] **Step 12:** Reveal answer
  - [ ] Click "Reveal Answer" button
  - [ ] Dashboard shows B in GREEN

---

### Phase 4: Second Poll (2 minutes)

- [ ] **Step 13:** Create second poll

  - Question: What is 2 + 2?
  - A: 3
  - B: 4 ✓
  - C: 5
  - D: 22
  - [ ] Click "Create Poll"

- [ ] **Step 14:** Start → Students Answer → End → Reveal
  - [ ] Click "Start Poll"
  - [ ] Students submit answers
  - [ ] Click "End Poll"
  - [ ] Click "Reveal Answer"

---

### Phase 5: Show TCP Client (Optional - 1 minute)

- [ ] **Step 15:** Open new PowerShell window

  ```powershell
  java -cp out client.StudentClient Frank
  ```

- [ ] **Step 16:** Create & start new poll from CLI

  ```
  newpoll What is Java? | Language;Coffee;Island;All | D
  startpoll
  ```

- [ ] **Step 17:** Frank answers in TCP client

  - Type: `D`

- [ ] **Step 18:** End and reveal
  ```
  endpoll
  reveal
  ```

---

### Phase 6: Wrap Up (30 seconds)

- [ ] **Step 19:** Shutdown gracefully

  ```
  Instructor> exit
  ```

- [ ] **Step 20:** Close all browser tabs

---

## 🎯 KEY POINTS TO MENTION

- [ ] **Multithreading**: Server handles multiple clients simultaneously
- [ ] **TCP Sockets**: Used for client-server communication (port 8088)
- [ ] **HTTP REST API**: Web interfaces use JSON endpoints (port 8090)
- [ ] **Thread-Safety**: ConcurrentHashMap, AtomicInteger for safe concurrent access
- [ ] **Zero Dependencies**: Pure Java 21 standard library (no Maven/Gradle/external libs)
- [ ] **Embedded HTTP Server**: Built-in `com.sun.net.httpserver.HttpServer`
- [ ] **Real-time Updates**: Dashboard auto-refreshes every second
- [ ] **Mixed Clients**: TCP and web clients work together simultaneously

---

## 📸 SCREENSHOTS TO TAKE

- [ ] Server console showing startup
- [ ] Instructor panel with connected students
- [ ] Dashboard showing live poll results
- [ ] Student web interface
- [ ] Bar chart with correct answer in green
- [ ] Multiple browser windows side-by-side
- [ ] TCP client terminal output
- [ ] Code structure (VS Code explorer)

---

## ⚠️ COMMON ISSUES & QUICK FIXES

| Problem                | Quick Fix                                                           |
| ---------------------- | ------------------------------------------------------------------- |
| Port already in use    | `netstat -ano \| Select-String "8088"` then `taskkill /F /PID XXXX` |
| Name already taken     | Use different names or close old tabs                               |
| Poll not appearing     | Make sure you clicked "Start Poll" not just "Create Poll"           |
| Dashboard not updating | Refresh page (F5)                                                   |
| Can't connect          | Verify server is running and ports are correct                      |

---

## ⏱️ TIMING

- **Total Demo Time**: 5-7 minutes
- Setup: 1 min
- First Poll: 2 min
- Second Poll: 2 min
- TCP Client: 1 min
- Q&A: 2-3 min

---

## 🎤 OPENING SCRIPT

> "Today we're demonstrating a Remote Classroom Polling System built with Java.
>
> It uses **TCP sockets** for real-time communication between instructor and students, with an **embedded HTTP server** for web interfaces.
>
> The system is **multithreaded**, allowing multiple students to connect simultaneously, and uses **thread-safe data structures** to handle concurrent access.
>
> Everything is built with **pure Java 21 standard library**—no external dependencies.
>
> Let me show you how it works..."

---

## ✅ FINAL CHECKLIST

Before presenting:

- [ ] Server compiles without errors
- [ ] Can start server successfully
- [ ] Can open all 3 web interfaces
- [ ] Can create and start polls
- [ ] Dashboard updates in real-time
- [ ] Multiple students can connect
- [ ] TCP client works
- [ ] Graceful shutdown works
- [ ] Poll questions prepared
- [ ] Screenshots taken
- [ ] Understand the code architecture
- [ ] Can explain threading model
- [ ] Can explain TCP protocol
- [ ] Can answer common questions

---

**📌 Pin this checklist to your desk during the demo!**

**🎉 Good luck with your presentation!**
