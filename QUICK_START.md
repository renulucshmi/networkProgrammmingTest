# Quick Start - Advanced Features Testing

## 🚀 Quick Test (5 Minutes)

### Step 1: Compile Everything

```powershell
.\compile-all.bat
```

### Step 2: Start Server (Terminal 1)

```powershell
.\run-server.bat
```

Server will start with:

- TCP on port 8088
- HTTP on port 8090
- RMI on port 1099
- UDP Multicast on 230.0.0.1:4446
- UDP Heartbeat on port 4447

### Step 3: Test RMI Admin (Terminal 2)

```powershell
.\run-admin-client.bat
```

**Try these commands in admin client:**

```
Admin> status          # Check server status
Admin> students        # List connected students
Admin> create          # Create a new poll
Admin> start           # Start the poll
Admin> stats           # View statistics
Admin> results         # View detailed results
Admin> export          # Export to CSV
Admin> exit            # Quit
```

### Step 4: Connect Students (Terminal 3+)

```powershell
.\run-client.bat
```

Or open: http://localhost:8090/student.html

### Step 5: Instructor Dashboard

Open in browser: http://localhost:8090/instructor.html

---

## 🧪 Feature Testing Checklist

### ✅ Test 1: Basic Functionality

- [ ] Server starts without errors
- [ ] Client can connect
- [ ] Poll can be created
- [ ] Students can answer
- [ ] Results are displayed

### ✅ Test 2: UDP Multicast (if integrated)

- [ ] Start multiple clients
- [ ] Create poll from server
- [ ] All clients receive notification
- [ ] Notification appears instantly

### ✅ Test 3: Heartbeat Monitor (if integrated)

- [ ] Connect a client
- [ ] Kill client process (Task Manager)
- [ ] Server detects disconnect within 5 seconds
- [ ] Console shows disconnect message

### ✅ Test 4: Java RMI

- [ ] Admin client connects successfully
- [ ] `status` command shows server info
- [ ] `create` command creates poll
- [ ] Changes appear on main server
- [ ] `export` creates CSV file

### ✅ Test 5: Serialization (if integrated)

- [ ] Create and start a poll
- [ ] Add some student answers
- [ ] Kill server (Ctrl+C)
- [ ] Restart server
- [ ] Poll state is restored
- [ ] Student answers preserved

### ✅ Test 6: SSL/TLS (if integrated)

- [ ] Generate keystore first
- [ ] Start SecureServer on port 8089
- [ ] Connect with SecureClient
- [ ] See "SSL" messages in console
- [ ] Verify encrypted protocol used

---

## 🐛 Troubleshooting

### Issue: "Class not found"

**Solution:**

```powershell
javac -d out -sourcepath src src\server\*.java src\server\rmi\*.java src\client\*.java src\client\rmi\*.java
```

### Issue: "Port already in use"

**Solution:**

```powershell
# Find process using port
netstat -ano | findstr ":8088"

# Kill process by PID
taskkill /F /PID <PID>
```

### Issue: RMI connection refused

**Solution:**

1. Ensure server is running
2. Check firewall settings
3. Verify port 1099 is not blocked

### Issue: Multicast not working

**Solution:**

1. Enable multicast on network adapter
2. Check Windows Firewall
3. Try different multicast address

### Issue: SSL handshake failure

**Solution:**

```powershell
# Regenerate keystore
keytool -genkeypair -alias serverkey -keyalg RSA -keysize 2048 -validity 365 -keystore server.keystore -storepass polling123 -keypass polling123 -dname "CN=localhost, OU=NetworkProgramming, O=University, L=City, ST=State, C=US"
```

---

## 📊 Demo Scenario Script

**Scenario:** Classroom quiz with 3 students

### Setup (30 seconds)

1. Start server
2. Open instructor dashboard (http://localhost:8090/instructor.html)
3. Open 3 student tabs (http://localhost:8090/student.html)
4. Start admin client in terminal

### Demo Flow (4 minutes)

**Part 1: Traditional Flow (1 min)**

```
Instructor Dashboard:
1. Create poll: "What is 2+2?"
   - A: 3
   - B: 4 ✓
   - C: 5
   - D: 6

2. Start poll
3. Students answer (Alice: B, Bob: A, Charlie: B)
4. End poll
5. Reveal answer
6. Show results with student choices
```

**Part 2: RMI Administration (1 min)**

```
Admin Client Terminal:
1. status          → Show server running
2. students        → Show 3 connected students
3. create          → Create new poll remotely
4. stats           → View live statistics
5. results         → See Alice, Bob, Charlie answers
6. export          → Create CSV file
```

**Part 3: Advanced Features (2 min)**

```
If Multicast integrated:
- Create poll from admin client
- Show instant notification on all student browsers
- Explain UDP broadcast concept

If Heartbeat integrated:
- Open Task Manager
- Kill one student's browser
- Show server detecting disconnect in ~3 seconds
- Explain UDP heartbeat mechanism

If Serialization integrated:
- Show active poll
- Kill server (Ctrl+C)
- Restart server
- Show poll restored
- Explain state persistence
```

---

## 🎯 Demo Tips

### Before Demo:

- [ ] Test everything works
- [ ] Prepare poll questions
- [ ] Open all windows/terminals
- [ ] Have Task Manager ready
- [ ] Clear previous state files

### During Demo:

- Explain the concept BEFORE showing
- Use multiple monitors if available
- Show both code and running system
- Highlight network packets (Wireshark optional)
- Keep it under 5 minutes

### Talking Points:

1. **"This is a real-time polling system using Java sockets..."**
2. **"We enhanced it with UDP multicast for efficient broadcasting..."**
3. **"Java RMI enables remote administration from any machine..."**
4. **"Heartbeat monitoring detects failures within seconds..."**
5. **"State persistence ensures no data loss during crashes..."**

---

## 📋 Presentation Checklist

### Slides to Prepare:

- [ ] Architecture diagram (TCP + UDP + RMI)
- [ ] Network topology (clients, server, admin)
- [ ] Code snippets (MulticastNotifier, HeartbeatMonitor, RMI)
- [ ] Performance comparison (before/after)
- [ ] Concept explanation (UDP vs TCP, RMI, SSL)

### Live Demo Backup:

- [ ] Record video of working system
- [ ] Take screenshots of each feature
- [ ] Have code printed/ready to show
- [ ] Prepare explanation if demo fails

---

## 🏆 Grading Rubric Self-Check

| Criteria         | Points  | Self-Score |
| ---------------- | ------- | ---------- |
| Code Quality     | 20      | \_\_/20    |
| Network Concepts | 25      | \_\_/25    |
| Functionality    | 20      | \_\_/20    |
| Documentation    | 15      | \_\_/15    |
| Presentation     | 10      | \_\_/10    |
| Innovation       | 10      | \_\_/10    |
| **Total**        | **100** | \_\_/100   |

---

## 💡 Quick Commands Reference

```powershell
# Compile
.\compile-all.bat

# Run server
.\run-server.bat

# Run student client
.\run-client.bat

# Run admin client
.\run-admin-client.bat

# Generate SSL cert
keytool -genkeypair -alias serverkey -keyalg RSA -keysize 2048 -validity 365 -keystore server.keystore -storepass polling123 -keypass polling123 -dname "CN=localhost"

# Check ports
netstat -ano | findstr ":8088 :8090 :1099"

# Kill process
taskkill /F /PID <PID>

# Export results
# In admin client: export
# File saved as: poll_results_<pollId>_<timestamp>.csv
```

---

## ✨ Success Indicators

Your implementation is ready if:

- ✅ Server starts with "✓ RMI Administration service bound"
- ✅ Admin client shows "Connected successfully!"
- ✅ Creating poll shows multicast broadcast message
- ✅ Student list updates in real-time
- ✅ CSV export generates valid file
- ✅ Server restart preserves state
- ✅ No compilation errors
- ✅ All features work independently

---

## 🎓 Final Checklist Before Submission

- [ ] All code compiles without errors
- [ ] All features tested and working
- [ ] Documentation complete (README, guides)
- [ ] Code comments added
- [ ] Group member contributions documented
- [ ] Demo script prepared
- [ ] Presentation slides ready
- [ ] Video backup recorded (optional)
- [ ] Source code zipped
- [ ] Report completed

---

**Good luck with your demo and presentation!** 🚀

**Remember:** Even if you don't integrate all features, having them implemented and documented shows advanced understanding of network programming concepts!
