# Team Member Assignment Guide

## Remote Classroom Polling System - 5 Member Team

---

## 📋 Overview

This document outlines suggested responsibilities for each of the 5 team members, ensuring everyone contributes to core Java network programming concepts.

---

## 👥 Member Roles & Responsibilities

### **Member 1: TCP Server & Multithreading Lead**

**Primary Files:**

- `src/server/MainServer.java`
- `src/server/ClientHandler.java`

**Responsibilities:**

1. Implement TCP server socket accepting connections on port 8088
2. Set up `ExecutorService` fixed thread pool (16 threads)
3. Implement main accept loop that submits `ClientHandler` to thread pool
4. Handle server lifecycle (start/stop)
5. Manage client connection/disconnection events

**Key Concepts Demonstrated:**

- ✅ `ServerSocket` and `Socket` programming
- ✅ Multithreading with `ExecutorService`
- ✅ Thread pool management
- ✅ Concurrent client handling

**Presentation Topics:**

- How TCP server accepts multiple connections
- Thread pool vs creating new thread per client
- Benefits of fixed thread pool for scalability

---

### **Member 2: Thread-Safe State Management**

**Primary Files:**

- `src/server/PollManager.java`
- `src/server/Models.java`

**Responsibilities:**

1. Implement thread-safe poll state with `AtomicReference<Poll>`
2. Implement vote counting with `ConcurrentHashMap<Integer, AtomicInteger>`
3. Create poll lifecycle methods (create, start, end, reveal)
4. Handle concurrent vote tallying without race conditions
5. Provide snapshot statistics for dashboard

**Key Concepts Demonstrated:**

- ✅ Thread synchronization
- ✅ `ConcurrentHashMap` for thread-safe collections
- ✅ `AtomicInteger` for thread-safe counters
- ✅ `AtomicReference` for atomic state updates
- ✅ Lock-free concurrency

**Presentation Topics:**

- Why we need thread-safe data structures
- Race conditions and how to prevent them
- Atomic operations vs locks
- Performance benefits of lock-free programming

---

### **Member 3: Client-Server Protocol & Student Client**

**Primary Files:**

- `src/client/StudentClient.java`
- `src/server/JsonUtil.java`

**Responsibilities:**

1. Implement student TCP client that connects to server
2. Design and implement JSON-based wire protocol
3. Handle client-side message parsing and sending
4. Implement client-side listener thread for server messages
5. Handle user input in separate thread to avoid blocking

**Key Concepts Demonstrated:**

- ✅ TCP client socket programming
- ✅ Custom wire protocol design
- ✅ Client-server communication patterns
- ✅ Request/response model
- ✅ Non-blocking I/O with threads

**Presentation Topics:**

- TCP client connection flow
- Wire protocol design (why JSON over TCP)
- Line-delimited message framing
- Handling bidirectional communication

---

### **Member 4: Embedded HTTP Server & RESTful API**

**Primary Files:**

- `src/server/HttpDashboard.java`

**Responsibilities:**

1. Set up embedded HTTP server using `com.sun.net.httpserver.HttpServer`
2. Implement static file serving (`/`, `/styles.css`, `/script.js`)
3. Implement `/stats` JSON endpoint for live poll data
4. Add CORS headers for browser compatibility
5. Integrate with `PollManager` to fetch live statistics

**Key Concepts Demonstrated:**

- ✅ Embedded HTTP server
- ✅ RESTful API design
- ✅ Static file serving
- ✅ JSON API endpoint
- ✅ HTTP request/response handling

**Presentation Topics:**

- HTTP server vs TCP server
- RESTful API design principles
- Content-Type headers
- Polling vs WebSockets for real-time data

---

### **Member 5: Web Dashboard Frontend & Integration**

**Primary Files:**

- `web/index.html`
- `web/styles.css`
- `web/script.js`

**Responsibilities:**

1. Design and implement responsive HTML/CSS dashboard
2. Implement JavaScript polling to fetch `/stats` every second
3. Create live visualization with progress bars
4. Display real-time vote counts and percentages
5. Handle reveal state (show correct answer)

**Key Concepts Demonstrated:**

- ✅ Frontend-backend integration
- ✅ REST API consumption
- ✅ Real-time data visualization
- ✅ Asynchronous JavaScript (fetch API)
- ✅ Polling-based updates

**Presentation Topics:**

- Frontend-backend communication
- Polling strategy for live updates
- JavaScript fetch API
- Dynamic DOM manipulation
- Responsive design principles

---

## 🔄 Shared Responsibilities

### All Members Should Understand:

1. **Overall Architecture**

   - How all components fit together
   - Data flow from instructor → server → clients → dashboard

2. **Wire Protocol**

   - JSON message format
   - Message types (join, answer, poll, result)

3. **Thread Safety**

   - Why concurrent data structures are needed
   - How multiple clients access shared state

4. **Testing Strategy**
   - Manual testing with multiple clients
   - Verify thread-safety with concurrent submissions

---

## 📊 Presentation Division

### Demo Flow (15-20 minutes)

**Part 1: Introduction (Member 1) - 2 min**

- Project overview
- Architecture diagram
- Technologies used

**Part 2: Server Implementation (Members 1 & 2) - 5 min**

- TCP server and thread pool
- Thread-safe state management
- Show code walkthrough

**Part 3: Client Implementation (Member 3) - 3 min**

- Student client connection
- Wire protocol
- Show code walkthrough

**Part 4: HTTP Server & API (Member 4) - 3 min**

- Embedded HTTP server
- REST endpoint
- Show code walkthrough

**Part 5: Live Demo (All) - 5 min**

- Start server
- Connect 3-5 clients
- Create and start poll
- Show live dashboard updates
- Reveal correct answer

**Part 6: Frontend & Visualization (Member 5) - 2 min**

- Dashboard features
- Real-time updates
- Show code walkthrough

**Q&A (All) - 3-5 min**

---

## 📝 Documentation Ownership

| Document          | Owner    | Purpose                        |
| ----------------- | -------- | ------------------------------ |
| `README.md`       | Member 1 | Complete project documentation |
| `QUICKSTART.md`   | Member 3 | Quick setup guide              |
| `ARCHITECTURE.md` | Member 2 | Technical architecture         |
| `TEAM.md`         | All      | This file - team assignments   |

---

## 🧪 Testing Checklist

### Member 1 (Server)

- ✅ Server starts on ports 8088 and 8090
- ✅ Accepts multiple client connections
- ✅ Thread pool handles 5+ concurrent clients
- ✅ No crashes on client disconnect

### Member 2 (State)

- ✅ Poll creation works
- ✅ Vote counts are accurate with concurrent submissions
- ✅ No race conditions (test with 10+ clients)
- ✅ Statistics snapshot is consistent

### Member 3 (Client)

- ✅ Client connects successfully
- ✅ Receives poll questions
- ✅ Submits answers
- ✅ Handles server disconnect gracefully

### Member 4 (HTTP)

- ✅ Dashboard loads in browser
- ✅ `/stats` endpoint returns valid JSON
- ✅ Static files serve correctly
- ✅ CORS works

### Member 5 (Frontend)

- ✅ Dashboard updates every 1 second
- ✅ Progress bars display correctly
- ✅ Percentages calculated accurately
- ✅ Correct answer shown when revealed
- ✅ Responsive design works on different screen sizes

---

## 🎯 Learning Objectives by Member

### Member 1

- Master TCP socket programming
- Understand thread pool management
- Learn concurrent client handling

### Member 2

- Master thread synchronization
- Understand concurrent data structures
- Learn lock-free programming

### Member 3

- Master client-server communication
- Understand protocol design
- Learn bidirectional TCP communication

### Member 4

- Understand HTTP protocol
- Learn embedded server implementation
- Master REST API design

### Member 5

- Learn frontend-backend integration
- Understand real-time data visualization
- Master asynchronous JavaScript

---

## 📚 Code Review Schedule

**Week 1: Architecture & Setup**

- Member 1: TCP server skeleton
- Member 2: Data models
- Member 3: Wire protocol spec
- Member 4: HTTP server skeleton
- Member 5: Dashboard mockup

**Week 2: Core Implementation**

- All: Implement assigned components
- Daily standups to discuss integration points

**Week 3: Integration & Testing**

- Integrate all components
- Test with multiple clients
- Fix bugs and race conditions

**Week 4: Polish & Presentation**

- Code cleanup and documentation
- Prepare demo
- Practice presentation

---

## 🏆 Success Criteria

**Functional Requirements:**

- ✅ Server handles 5+ concurrent clients
- ✅ Poll creation, start, end, reveal work correctly
- ✅ Votes are counted accurately (no race conditions)
- ✅ Dashboard shows live updates
- ✅ System runs without crashes

**Code Quality:**

- ✅ Clean, documented code
- ✅ Proper error handling
- ✅ No memory leaks
- ✅ Thread-safe implementation

**Demonstration:**

- ✅ All members understand their component
- ✅ Live demo works smoothly
- ✅ Can explain network programming concepts
- ✅ Can answer questions about implementation

---

## 📞 Communication Plan

**Team Meetings:** Twice weekly

- Monday: Progress review, blockers
- Thursday: Integration testing, demo prep

**Communication Channels:**

- Group chat for quick questions
- Code reviews via pull requests (if using Git)
- Documentation updates in Markdown files

**Conflict Resolution:**

- Discuss technical disagreements as a team
- Vote if consensus not reached
- Escalate to instructor if needed

---

## 🚀 Getting Started

1. **Each member clones/downloads the project**
2. **Compile and run the complete system** to understand flow
3. **Focus on assigned files** but understand integration points
4. **Document your component** with comments and README sections
5. **Test thoroughly** with edge cases
6. **Practice demo** with your section

---

## ✅ Checklist for Each Member

- [ ] Understand overall architecture
- [ ] Study assigned files thoroughly
- [ ] Understand integration with other components
- [ ] Test your component independently
- [ ] Test integrated system
- [ ] Write documentation for your part
- [ ] Prepare demo for your section
- [ ] Review other members' code
- [ ] Practice full presentation
- [ ] Prepare for Q&A on your component

---

**Remember: This is a team effort. Help each other, communicate often, and ensure everyone understands the full system!**

**Good luck! 🎉**
