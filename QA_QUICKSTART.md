# 🚀 Quick Start: Q&A Feature

## Run in 5 Minutes!

### Terminal 1: Start Server

```powershell
cd "c:\Users\Lenovo\Documents\uni\5th Sem\Network Programming\assignment\New folder\quizpoll"
java -cp out server.MainServer
```

Wait for: `Server started on port 8088`

---

### Terminal 2-4: Connect 3 Students

Open 3 **new** terminals, run in each:

```powershell
cd "c:\Users\Lenovo\Documents\uni\5th Sem\Network Programming\assignment\New folder\quizpoll"
java -cp out client.StudentClient localhost 8088
```

When prompted:

- Terminal 2: Enter `Alice`
- Terminal 3: Enter `Bob`
- Terminal 4: Enter `Charlie`

---

### Terminal 1: Instructor Commands

**1. Create Poll:**

```
newpoll What is 2+2? | 3;4;5;6 | B
```

**2. Start Poll:**

```
startpoll
```

**3. Students Answer** (in Terminals 2-4):

```
Alice: B
Bob: A
Charlie: B
```

**4. End Poll:**

```
endpoll
```

**5. Reveal Answer:**

```
reveal
```

---

### 🌟 NEW: Q&A Session

**Students (Terminals 2-4) Will See:**

```
═══════════════════════════════════════════════════════════
📈 POLL RESULTS
═══════════════════════════════════════════════════════════

Vote Distribution:

  A: 1 votes (33.3%)  ███████████░░░░░░░░░
  B: 2 votes (66.7%)  ██████████████████░░  ✓ CORRECT
  C: 0 votes (0.0%)   ░░░░░░░░░░░░░░░░░░░░
  D: 0 votes (0.0%)   ░░░░░░░░░░░░░░░░░░░░

┌──────────────────────────────────────────────────────────┐
│ CORRECT ANSWER: B                                        │
└──────────────────────────────────────────────────────────┘

💬 Do you have any questions about this poll?
Type your question (or press Enter to skip):
```

**Students Type Questions:**

```
Alice: Why is 2+2 equal to 4?
Bob: Is there a formula for this?
Charlie: (presses Enter to skip)
```

---

### Instructor Sees & Answers

**6. View Questions:**

```
questions
```

**Output:**

```
═══ Student Questions ═══

[q1] Alice asked:
  Q: Why is 2+2 equal to 4?
  A: (not answered yet)

[q2] Bob asked:
  Q: Is there a formula for this?
  A: (not answered yet)
```

**7. Answer Questions:**

```
answer q1 It's basic arithmetic - 2 plus 2 equals 4
```

```
answer q2 The formula is just addition: a + b = c
```

---

### Students See Answers Automatically! 🎉

All student terminals instantly show:

```
═══════════════════════════════════════════════════════════
📢 INSTRUCTOR ANSWERED A QUESTION
═══════════════════════════════════════════════════════════
Student: Alice
Question: Why is 2+2 equal to 4?

Answer: It's basic arithmetic - 2 plus 2 equals 4
═══════════════════════════════════════════════════════════
```

---

## 🎯 That's It!

You now have:

- ✅ Poll results with bar graphs
- ✅ Q&A session after results
- ✅ Real-time answer broadcasting

**Next Steps:**

1. Type `help` in instructor terminal to see all commands
2. Try another poll with `newpoll`
3. Check the web dashboard at http://localhost:8090/instructor.html

---

## 💡 Pro Tips

- Students can ask questions anytime after `reveal`
- Type `questions` to see all pending questions
- Answer questions in any order
- Start a new poll when done: `newpoll ...`
- Use `status` to check connected students

**Full documentation:** See `QA_FEATURE_GUIDE.md`
