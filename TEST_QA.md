# 🧪 Q&A Feature Test - Can't See It? Follow This!

## Problem: "I can't see the Q&A prompt"

### ✅ Checklist - Make Sure You:

1. **Compiled the code** ✓
2. **Revealed the answer** (this is critical!)
3. **Are looking at student terminal** (not instructor terminal)

---

## 🎯 EXACT Steps to See Q&A (Copy-Paste This)

### Terminal 1️⃣ - START SERVER

```powershell
cd "c:\Users\Lenovo\Documents\uni\5th Sem\Network Programming\assignment\New folder\quizpoll"
java -cp out server.MainServer
```

**Wait for this line:**

```
[MainServer] Ready to accept student connections...
```

---

### Terminal 2️⃣ - START STUDENT (Alice)

**Open a NEW PowerShell window:**

```powershell
cd "c:\Users\Lenovo\Documents\uni\5th Sem\Network Programming\assignment\New folder\quizpoll"
java -cp out client.StudentClient localhost 8088
```

**When asked, type:** `Alice`

**You'll see:**

```
✓ Welcome Alice!
[Client] Waiting for poll...
```

---

### Terminal 1️⃣ - CREATE POLL (Instructor)

**Type these commands ONE BY ONE:**

```
newpoll Is Java fun? | Yes;No;Maybe;Definitely | A
```

Press Enter. You'll see:

```
✓ Poll created successfully!
```

Now type:

```
startpoll
```

Press Enter. You'll see:

```
✓ Poll started and broadcasting to 1 students...
```

---

### Terminal 2️⃣ - STUDENT SEES POLL

**Alice's terminal will automatically show:**

```
═══════════════════════════════════════════════════════════
📊 NEW POLL RECEIVED
═══════════════════════════════════════════════════════════
Question: Is Java fun?

  A) Yes
  B) No
  C) Maybe
  D) Definitely
═══════════════════════════════════════════════════════════

Your answer (A/B/C/D):
```

**Type:** `A`

You'll see:

```
✓ Answer received: A
```

---

### Terminal 1️⃣ - END & REVEAL (This is KEY!)

**Type:**

```
endpoll
```

Press Enter. You'll see:

```
✓ Poll ended. Total votes: 1
```

**NOW TYPE THIS - THIS IS WHERE Q&A APPEARS:**

```
reveal
```

Press Enter.

---

### Terminal 2️⃣ - Q&A APPEARS HERE! 👀

**Immediately after you type `reveal`, Alice's terminal shows:**

```
═══════════════════════════════════════════════════════════
📈 POLL RESULTS
═══════════════════════════════════════════════════════════

Vote Distribution:

  A: 1 votes (100.0%)  ████████████████████  ✓ CORRECT
  B: 0 votes (0.0%)    ░░░░░░░░░░░░░░░░░░░░
  C: 0 votes (0.0%)    ░░░░░░░░░░░░░░░░░░░░
  D: 0 votes (0.0%)    ░░░░░░░░░░░░░░░░░░░░

  Total Votes: 1

┌──────────────────────────────────────────────────────────┐
│ CORRECT ANSWER: A                                        │
└──────────────────────────────────────────────────────────┘

For more details, visit: http://localhost:8090/
═══════════════════════════════════════════════════════════

💬 Do you have any questions about this poll?
Type your question (or press Enter to skip): ▌
```

**☝️ THIS IS THE Q&A PROMPT!**

---

### Terminal 2️⃣ - ASK A QUESTION

**Type in Alice's terminal:**

```
Why is Java so popular?
```

Press Enter. You'll see:

```
[Client] Question submitted. Waiting for instructor response...
```

---

### Terminal 1️⃣ - INSTRUCTOR SEES QUESTION

**Your instructor terminal shows:**

```
[NEW QUESTION] From Alice: Why is Java so popular?
Instructor>
```

**Type:**

```
questions
```

You'll see:

```
═══ Student Questions ═══

[q1] Alice asked:
  Q: Why is Java so popular?
  A: (not answered yet)

═══════════════════════
```

**Now type:**

```
answer q1 Because it's platform-independent and has great libraries!
```

Press Enter. You'll see:

```
✓ Answer sent to all students!
```

---

### Terminal 2️⃣ - ALICE SEES ANSWER

**Alice's terminal automatically shows:**

```
═══════════════════════════════════════════════════════════
📢 INSTRUCTOR ANSWERED A QUESTION
═══════════════════════════════════════════════════════════
Student: Alice
Question: Why is Java so popular?

Answer: Because it's platform-independent and has great libraries!
═══════════════════════════════════════════════════════════
```

---

## ❓ Still Can't See It?

### Check These:

1. **Did you type `reveal`?**

   - Q&A ONLY appears after you type `reveal` in instructor terminal
   - Not after `endpoll` - you need BOTH `endpoll` AND `reveal`

2. **Are you looking at the right terminal?**

   - Q&A prompt appears in **STUDENT terminal** (Terminal 2️⃣)
   - NOT in instructor terminal

3. **Did the poll end first?**

   - Must do: `endpoll` → `reveal` (in that order)

4. **Is student still connected?**
   - Student must be connected when you type `reveal`

---

## 📸 What You Should See (Visual Guide)

### ✅ CORRECT - Q&A Prompt Shows:

```
💬 Do you have any questions about this poll?
Type your question (or press Enter to skip): ▌
```

### ❌ WRONG - Just waiting:

```
[Client] Waiting for results or next poll...
```

**If you see this**, you probably **didn't type `reveal`** yet!

---

## 🔄 Quick Test Commands (Copy All at Once)

**Terminal 1 (Instructor):**

```
newpoll Test? | A;B;C;D | A
startpoll
```

**Wait for student to answer, then:**

```
endpoll
reveal
```

**Terminal 2 (Student):**
Type any answer (A/B/C/D) when prompted.

**👀 LOOK AT STUDENT TERMINAL AFTER TYPING `reveal`**

---

## 💡 Pro Tip

The Q&A prompt appears **automatically** in the student terminal **immediately** after instructor types `reveal`.

You don't need to type anything in student terminal to make it appear - it just shows up!

---

## 🆘 Still Having Issues?

Run this to check if code compiled correctly:

```powershell
cd "c:\Users\Lenovo\Documents\uni\5th Sem\Network Programming\assignment\New folder\quizpoll"
javac -d out -sourcepath src src\client\StudentClient.java
```

If no errors, the Q&A feature is ready to use!

---

**TRY IT NOW!** Follow the steps above exactly. The Q&A will appear! 🎉
