# 💬 Q&A Feature Guide

## Overview

After the instructor reveals the answer, students can now **ask questions** about the poll. The instructor can see all questions and **answer them in real-time**. All students receive the instructor's answers immediately.

---

## ✨ Feature Highlights

### For Students:

- ✅ See poll results with vote distribution
- ✅ Automatic prompt to ask questions after results
- ✅ Submit questions about the poll
- ✅ Receive instructor answers in real-time
- ✅ See all Q&A updates from other students

### For Instructors:

- ✅ Receive instant notifications when students ask questions
- ✅ View all pending questions with `questions` command
- ✅ Answer questions with `answer` command
- ✅ Broadcast answers to all students automatically

---

## 🚀 How to Use

### Step 1: Start the Server

```powershell
cd "c:\Users\Lenovo\Documents\uni\5th Sem\Network Programming\assignment\New folder\quizpoll"
java -cp out server.MainServer
```

### Step 2: Connect Students

Open multiple terminals for different students:

```powershell
java -cp out client.StudentClient localhost 8088
```

Enter student names: Alice, Bob, Charlie, etc.

### Step 3: Create and Run Poll (Instructor)

```
Instructor> newpoll What is 2+2? | 3;4;5;6 | B
Instructor> startpoll
```

### Step 4: Students Answer

Each student terminal will show the poll. Students enter their answers (A/B/C/D).

### Step 5: End Poll and Reveal Answer (Instructor)

```
Instructor> endpoll
Instructor> reveal
```

### Step 6: Students See Results and Ask Questions ⭐ **NEW!**

**Student Terminal Output:**

```
═══════════════════════════════════════════════════════════
📈 POLL RESULTS
═══════════════════════════════════════════════════════════

Vote Distribution:

  A: 1 votes (25.0%)  ████████░░░░░░░░░░░░
  B: 2 votes (50.0%)  ████████████████░░░░  ✓ CORRECT
  C: 1 votes (25.0%)  ████████░░░░░░░░░░░░
  D: 0 votes (0.0%)   ░░░░░░░░░░░░░░░░░░░░

  Total Votes: 4

┌──────────────────────────────────────────────────────────┐
│ CORRECT ANSWER: B                                        │
└──────────────────────────────────────────────────────────┘

For more details, visit: http://localhost:8090/
═══════════════════════════════════════════════════════════

💬 Do you have any questions about this poll?
Type your question (or press Enter to skip):
```

**Student Types Question:**

```
Why is the answer 4 and not 5?
[Client] Question submitted. Waiting for instructor response...
```

### Step 7: Instructor Views Questions ⭐ **NEW!**

```
Instructor> questions
```

**Output:**

```
═══ Student Questions ═══

[q1] Alice asked:
  Q: Why is the answer 4 and not 5?
  A: (not answered yet)

[q2] Bob asked:
  Q: Can you explain how to solve this?
  A: (not answered yet)

═══════════════════════
```

### Step 8: Instructor Answers Questions ⭐ **NEW!**

```
Instructor> answer q1 Because 2+2 equals 4 in basic arithmetic
✓ Answer sent to all students!

Instructor> answer q2 Just add the two numbers: 2 + 2 = 4
✓ Answer sent to all students!
```

### Step 9: Students Receive Answers Automatically ⭐ **NEW!**

**All Student Terminals Show:**

```
═══════════════════════════════════════════════════════════
📢 INSTRUCTOR ANSWERED A QUESTION
═══════════════════════════════════════════════════════════
Student: Alice
Question: Why is the answer 4 and not 5?

Answer: Because 2+2 equals 4 in basic arithmetic
═══════════════════════════════════════════════════════════
```

---

## 📋 New Instructor Commands

| Command               | Description                                 | Example                               |
| --------------------- | ------------------------------------------- | ------------------------------------- |
| `questions`           | View all student questions for current poll | `questions`                           |
| `answer <qId> <text>` | Answer a specific question                  | `answer q1 Here's the explanation...` |

**Updated Help Menu:**

```
╔═══ Instructor Commands ═══════════════════════════════════╗
║ newpoll <Q> | <A;B;C;D> | <correct>  - Create new poll   ║
║ startpoll                            - Activate poll      ║
║ endpoll                              - End poll           ║
║ reveal                               - Reveal answer      ║
║ status                               - Show status        ║
║ questions                            - Show student Q&A   ║  ⭐ NEW
║ answer <qId> <text>                  - Answer question    ║  ⭐ NEW
║ help                                 - Show this help     ║
║ exit                                 - Shutdown server    ║
╚═══════════════════════════════════════════════════════════╝
```

---

## 💡 Example Q&A Session

**Scenario:** Poll about Java programming

### 1. Poll Created

```
Instructor> newpoll What does JVM stand for? | Java Virtual Machine;Java Version Manager;Java Variable Method;Java Visual Mode | A
Instructor> startpoll
```

### 2. Students Answer

```
Alice: A
Bob: B
Charlie: A
```

### 3. Poll Ended & Revealed

```
Instructor> endpoll
Instructor> reveal
```

### 4. Students Ask Questions

```
Alice's terminal: Why is JVM important?
Bob's terminal: What's the difference between JVM and JRE?
Charlie's terminal: Does every OS need a different JVM?
```

### 5. Instructor Sees Questions

```
Instructor> questions

═══ Student Questions ═══

[q1] Alice asked:
  Q: Why is JVM important?
  A: (not answered yet)

[q2] Bob asked:
  Q: What's the difference between JVM and JRE?
  A: (not answered yet)

[q3] Charlie asked:
  Q: Does every OS need a different JVM?
  A: (not answered yet)

═══════════════════════
```

### 6. Instructor Answers

```
Instructor> answer q1 JVM enables platform independence - write once, run anywhere
✓ Answer sent to all students!

Instructor> answer q2 JRE includes JVM plus libraries. JVM is just the execution engine
✓ Answer sent to all students!

Instructor> answer q3 Yes, but they all run the same bytecode - that's the magic!
✓ Answer sent to all students!
```

### 7. All Students See Answers

Every student terminal displays each answer as it's sent, so everyone learns together!

---

## 🎯 Benefits

1. **Interactive Learning**: Students can clarify doubts immediately
2. **Real-time Feedback**: Instructor sees questions as they come in
3. **Shared Learning**: All students see all Q&A, not just their own
4. **Better Engagement**: Students are more likely to ask questions
5. **No Need to Start New Poll**: Q&A happens between polls

---

## 🔄 Workflow Diagram

```
┌──────────────┐
│  End Poll    │
└──────┬───────┘
       │
       ▼
┌──────────────┐
│ Reveal Answer│ ──► Students see results + vote distribution
└──────┬───────┘
       │
       ▼
┌──────────────┐
│ Q&A Session  │ ──► Students can ask questions
└──────┬───────┘
       │
       ├──► Student asks question ──► Instructor notified
       │                              │
       │                              ▼
       │                         Instructor types "questions"
       │                              │
       │                              ▼
       │                         Instructor sees all questions
       │                              │
       │                              ▼
       │                         Instructor types "answer q1 ..."
       │                              │
       │                              ▼
       └──────────────────────► All students receive answer
                                      │
                                      ▼
                                Can ask more questions
                                      │
                                      ▼
                             Instructor satisfied with Q&A
                                      │
                                      ▼
                             Start next poll (newpoll)
```

---

## 🧪 Testing Checklist

- [ ] Server starts successfully
- [ ] Multiple students connect
- [ ] Poll created, started, ended, revealed
- [ ] Students see results with bar graphs
- [ ] Students prompted for questions
- [ ] Student submits a question
- [ ] Instructor receives notification
- [ ] `questions` command shows all questions
- [ ] Instructor answers a question
- [ ] All students receive the answer
- [ ] Multiple Q&A rounds work
- [ ] Can start new poll after Q&A

---

## 📝 Technical Details

### New Message Types

#### 1. **Student → Server: Ask Question**

```json
{
  "type": "question",
  "pollId": "poll1",
  "text": "Why is this the correct answer?"
}
```

#### 2. **Server → Student: Q&A Update**

```json
{
  "type": "qa_update",
  "questionId": "q1",
  "studentName": "Alice",
  "questionText": "Why is this the correct answer?",
  "answer": "Because of XYZ reasons..."
}
```

### New Server Classes

- **`Models.Question`**: Represents a student question
  - Fields: `id`, `studentName`, `pollId`, `questionText`, `answer`, `timestamp`
- **`PollManager` Methods**:
  - `addQuestion()`: Store student question
  - `answerQuestion()`: Set instructor's answer
  - `getQuestions()`: Retrieve questions for a poll
  - `getCurrentPollQuestions()`: Get questions for current poll

### New ClientHandler Methods

- `handleQuestion()`: Process incoming student question
- `sendQAUpdate()`: Send answer to student

### New MainServer Methods

- `notifyNewQuestion()`: Print notification to instructor console
- `broadcastQAUpdate()`: Send answer to all connected students
- `handleShowQuestions()`: Display questions command
- `handleAnswerQuestion()`: Process answer command

---

## 🐛 Troubleshooting

**Problem**: Student prompt doesn't appear after results

- **Solution**: Make sure poll was revealed with `reveal` command

**Problem**: Instructor doesn't see questions

- **Solution**: Type `questions` command to refresh the list

**Problem**: Students don't receive answers

- **Solution**: Check that students are still connected (not timed out)

**Problem**: Question ID not found

- **Solution**: Use `questions` command to see correct question IDs

---

## 🎨 Customization Ideas

1. **Limit Questions per Student**: Prevent spam by limiting to 3 questions/poll
2. **Upvote Questions**: Students can upvote others' questions
3. **Anonymous Questions**: Optional anonymity for shy students
4. **Export Q&A**: Save Q&A session to file for later reference
5. **Web UI Q&A Panel**: Show questions in the instructor dashboard

---

## 📚 Next Steps

1. ✅ Test the Q&A feature thoroughly
2. Consider adding Q&A to the web dashboard
3. Add question timestamps
4. Implement question moderation (approve/reject)
5. Add rich text formatting for answers

---

## 🎓 Educational Use Cases

1. **Pop Quizzes**: Students clarify misconceptions immediately
2. **Homework Review**: Students ask about difficult problems
3. **Lecture Comprehension**: Real-time feedback on understanding
4. **Exam Preparation**: Students identify knowledge gaps
5. **Peer Learning**: All students learn from each other's questions

---

Enjoy the new **Q&A Feature**! 🎉
