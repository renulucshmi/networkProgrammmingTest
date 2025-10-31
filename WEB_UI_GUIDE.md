# Web UI Guide

This guide explains how to use the web-based interfaces for the Remote Classroom Polling System.

## Overview

The system now provides **three web interfaces** accessible through your browser:

1. **Live Dashboard** (`http://localhost:8090/`) - Real-time poll visualization
2. **Student Interface** (`http://localhost:8090/student.html`) - For students to join and answer
3. **Instructor Panel** (`http://localhost:8090/instructor.html`) - For instructors to control polls

All interfaces communicate with the same backend server via HTTP REST APIs.

---

## 1. Live Dashboard (Audience View)

**URL:** `http://localhost:8090/`

### Purpose

Display live poll results for projection in the classroom.

### Features

- Real-time poll question display
- Live answer distribution (counts and percentages)
- Visual bar chart with color-coded options
- Correct answer highlighting (when revealed)
- Auto-refresh every second

### Usage

- Open this URL in a browser and project it on a screen
- Students and instructor will see live updates as votes come in
- Green highlight appears on correct answer when instructor reveals it

---

## 2. Student Web Interface

**URL:** `http://localhost:8090/student.html`

### Purpose

Allow students to participate in polls directly from their browsers without installing Java.

### Getting Started

1. Open `http://localhost:8090/student.html` in your browser
2. Enter your name in the login form
3. Click "Join Session"

### Features

#### Login Screen

- Simple name entry form
- Validates unique names (no duplicates allowed)
- Purple gradient theme matching the dashboard

#### Poll Answering

- Automatic poll display when instructor starts a poll
- Radio button selection for answers (A/B/C/D)
- Submit button to send your answer
- Status indicators showing:
  - "Waiting for poll..." (when no active poll)
  - "Active Poll" (when poll is running)
  - "Answer Submitted!" (after you submit)

#### Real-time Updates

- Polls every 2 seconds to check for new questions
- Automatically displays new polls
- Prevents duplicate submissions

### API Endpoints Used

- `POST /student/join` - Register student name
- `GET /student/poll?name={name}` - Check for active polls
- `POST /student/answer` - Submit answer

---

## 3. Instructor Web Panel

**URL:** `http://localhost:8090/instructor.html`

### Purpose

Provide a graphical interface for instructors to manage polls instead of using the command-line.

### Features

#### 1. Poll Creation Form

- **Question field**: Enter the poll question
- **Four option fields**: Enter choices A, B, C, D
- **Correct answer selector**: Choose which option is correct
- **Create Poll button**: Creates and saves the poll

#### 2. Connected Students List

- Real-time list of all connected students
- Shows which students have answered the current poll
- Updates automatically every 3 seconds

#### 3. Statistics Dashboard

Three cards showing:

- **Total Students**: Number of connected students
- **Total Votes**: Number of answers received for current poll
- **Polls Created**: Number of polls created this session

#### 4. Poll Control Buttons

- **Start Poll**: Activate the current poll (broadcasts to all students)
- **End Poll**: Close voting (no more submissions accepted)
- **Reveal Answer**: Show the correct answer on the live dashboard
- Color-coded buttons (green for start, red for end/reveal)

#### 5. Current Poll Display

- Shows the currently active/created poll
- Displays poll ID and question
- Shows active status indicator

### Workflow

**Step-by-step:**

1. **Create a Poll**

   ```
   Question: What is the capital of France?
   A: London
   B: Paris
   C: Berlin
   D: Madrid
   Correct: B
   [Click "Create Poll"]
   ```

2. **Start the Poll**

   - Click "Start Poll" button
   - All students receive the poll automatically
   - Dashboard updates to show the question

3. **Monitor Responses**

   - Watch the statistics update
   - See which students have answered
   - View the live dashboard on another screen

4. **End the Poll**

   - Click "End Poll" when time is up
   - No more answers can be submitted

5. **Reveal Answer**
   - Click "Reveal Answer"
   - Dashboard highlights correct answer in green
   - Students see the results

### API Endpoints Used

- `POST /instructor/create` - Create new poll
- `POST /instructor/start` - Start current poll
- `POST /instructor/end` - End current poll
- `POST /instructor/reveal` - Reveal answer
- `GET /instructor/stats` - Get statistics and student list

---

## Comparison: CLI vs Web Panel

### Instructor Console (CLI)

**Pros:**

- Direct server control
- Fast command execution
- Good for testing/debugging
- No browser needed

**Cons:**

- Text-based interface
- Must remember command syntax
- No visual feedback

**Example:**

```
newpoll What is 2+2? | 1;4;5;8 | B
startpoll
endpoll
reveal
```

### Instructor Web Panel

**Pros:**

- User-friendly graphical interface
- Visual feedback and statistics
- See connected students
- No command memorization
- Can be used remotely

**Cons:**

- Requires browser
- Slightly slower (HTTP requests)

---

## Technical Details

### Architecture

All three web interfaces use:

- **Frontend**: Pure HTML5, CSS3, Vanilla JavaScript
- **Backend**: Embedded HTTP server (Java `com.sun.net.httpserver`)
- **Communication**: HTTP REST APIs with JSON payloads
- **CORS**: Enabled for cross-origin requests

### Security Note

⚠️ This is a classroom demo system with no authentication/authorization. In production:

- Add session tokens
- Implement role-based access control
- Use HTTPS
- Add rate limiting

### Browser Compatibility

Tested on:

- Chrome 90+
- Firefox 88+
- Edge 90+
- Safari 14+

### Port Configuration

All interfaces run on port **8090** (HTTP server).  
TCP client connections use port **8088**.

---

## Troubleshooting

### "Cannot connect to server"

- Ensure server is running: `java -cp out server.MainServer`
- Check firewall settings
- Verify port 8090 is not blocked

### "Name already taken"

- Each student needs a unique name
- Close old browser tabs before rejoining
- Use incognito/private mode for testing multiple students

### "Poll not displaying"

- Ensure instructor has created AND started a poll
- Check browser console for errors (F12)
- Refresh the page

### Web UI not loading

- Ensure `web/` folder exists with all HTML files
- Check server logs for file not found errors
- Verify current directory is the project root

---

## Development Notes

### Adding Custom Styling

Edit `web/styles.css` to customize the look:

- Purple gradient theme: `background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)`
- Card shadows: `box-shadow: 0 10px 30px rgba(0,0,0,0.2)`

### Adding Features

To add new API endpoints:

1. Edit `src/server/HttpDashboard.java`
2. Create a new `Handler` class implementing `HttpHandler`
3. Register the context in the constructor:
   ```java
   server.createContext("/your-endpoint", new YourHandler());
   ```
4. Recompile and restart server

### JSON Protocol

All API responses follow this format:

```json
{
  "success": true/false,
  "message": "...",
  "data": {...}
}
```

Errors:

```json
{
  "error": "Error message here"
}
```

---

## Summary

The web interfaces provide a modern, user-friendly way to interact with the polling system:

- **Students**: No Java client needed, just open a browser
- **Instructors**: Graphical controls with real-time feedback
- **Audience**: Live visualization for classroom projection

You can mix and match: use TCP clients for some students, web browser for others, and CLI or web panel for instructor control—all work simultaneously!
