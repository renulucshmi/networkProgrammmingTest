# Adding Results Display to Web UI - Step by Step Guide

## What We'll Build

A results panel in the instructor dashboard that shows:

- Visual bar chart of vote distribution
- Percentage for each option
- Highlight correct answer
- Shows after poll is revealed

---

## Step 1: Add HTML for Results Display Panel

Open `web/instructor.html` and add this new panel after the Statistics Panel (around line 425):

```html
<!-- Results Visualization Panel -->
<div class="panel" id="resultsPanel" style="display: none;">
  <h2>📊 Poll Results</h2>

  <div class="results-summary">
    <div class="result-stat">
      <span class="result-label">Total Responses:</span>
      <span class="result-value" id="totalResponses">0</span>
    </div>
    <div class="result-stat">
      <span class="result-label">Correct Answer:</span>
      <span class="result-value correct-answer" id="correctAnswerDisplay"
        >-</span
      >
    </div>
  </div>

  <div id="resultsChart"></div>
</div>
```

**Where to add it:** After the closing `</div>` of the Statistics Panel, before the closing `</div>` of the container.

---

## Step 2: Add CSS Styles for Results

In the `<style>` section of `instructor.html` (around line 200), add these styles:

```css
/* Results Panel Styles */
#resultsPanel {
  margin-top: 20px;
}

.results-summary {
  display: flex;
  justify-content: space-around;
  margin-bottom: 30px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.result-stat {
  text-align: center;
}

.result-label {
  display: block;
  color: #666;
  font-size: 0.9em;
  margin-bottom: 5px;
}

.result-value {
  display: block;
  font-size: 1.5em;
  font-weight: bold;
  color: #2196f3;
}

.correct-answer {
  color: #4caf50;
}

/* Chart Styles */
.chart-item {
  margin-bottom: 20px;
  padding: 15px;
  background: white;
  border-radius: 8px;
  border: 1px solid #e0e0e0;
  transition: transform 0.2s;
}

.chart-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.chart-item.correct {
  border-left: 4px solid #4caf50;
  background: #f1f8f4;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.chart-option {
  font-size: 1.2em;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 10px;
}

.correct-badge {
  background: #4caf50;
  color: white;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 0.7em;
  font-weight: bold;
}

.chart-percentage {
  font-size: 1.1em;
  color: #666;
  font-weight: bold;
}

.chart-bar-container {
  width: 100%;
  height: 30px;
  background: #e0e0e0;
  border-radius: 15px;
  overflow: hidden;
  position: relative;
}

.chart-bar {
  height: 100%;
  background: linear-gradient(90deg, #2196f3, #1976d2);
  border-radius: 15px;
  transition: width 0.5s ease;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding-right: 10px;
  color: white;
  font-weight: bold;
  font-size: 0.9em;
}

.chart-bar.correct {
  background: linear-gradient(90deg, #4caf50, #388e3c);
}

.chart-votes {
  margin-top: 5px;
  color: #666;
  font-size: 0.9em;
}
```

---

## Step 3: Add JavaScript Function to Display Results

In the `<script>` section of `instructor.html`, add this new function (around line 600, after the `updateStats` function):

```javascript
function displayResults(pollData) {
  // Get results data
  const poll = pollData.currentPoll;
  if (!poll || !poll.revealed) {
    document.getElementById("resultsPanel").style.display = "none";
    return;
  }

  // Show results panel
  document.getElementById("resultsPanel").style.display = "block";

  // Calculate total votes
  let totalVotes = 0;
  if (poll.counts) {
    for (let i = 0; i < poll.counts.length; i++) {
      totalVotes += poll.counts[i];
    }
  }

  // Update summary
  document.getElementById("totalResponses").textContent = totalVotes;
  document.getElementById("correctAnswerDisplay").textContent =
    poll.correctAnswer || "-";

  // Build chart
  const chartContainer = document.getElementById("resultsChart");
  chartContainer.innerHTML = "";

  const choices = ["A", "B", "C", "D", "E", "F", "G", "H"];

  for (let i = 0; i < poll.options.length; i++) {
    const choice = choices[i];
    const option = poll.options[i];
    const votes = poll.counts ? poll.counts[i] : 0;
    const percentage =
      totalVotes > 0 ? ((votes / totalVotes) * 100).toFixed(1) : 0;
    const isCorrect = poll.correctAnswer === choice;

    // Create chart item
    const chartItem = document.createElement("div");
    chartItem.className = "chart-item" + (isCorrect ? " correct" : "");

    chartItem.innerHTML = `
      <div class="chart-header">
        <div class="chart-option">
          <span style="font-size: 1.3em;">${choice}.</span>
          <span>${option}</span>
          ${isCorrect ? '<span class="correct-badge">✓ CORRECT</span>' : ""}
        </div>
        <div class="chart-percentage">${percentage}%</div>
      </div>
      <div class="chart-bar-container">
        <div class="chart-bar${
          isCorrect ? " correct" : ""
        }" style="width: ${percentage}%">
          ${votes > 0 ? votes + " vote" + (votes !== 1 ? "s" : "") : ""}
        </div>
      </div>
      <div class="chart-votes">
        ${votes} student${votes !== 1 ? "s" : ""} selected this option
      </div>
    `;

    chartContainer.appendChild(chartItem);
  }
}
```

---

## Step 4: Update the `updateStats` Function

Find the `updateStats()` function in `instructor.html` (around line 560) and add this line at the end:

```javascript
function updateStats() {
  fetch("/instructor/stats")
    .then((response) => response.json())
    .then((data) => {
      // ... existing code ...

      // Add this line at the end of the function:
      displayResults(data);
    })
    .catch((error) => {
      console.error("Error fetching stats:", error);
    });
}
```

---

## Step 5: Update the `revealAnswer` Function

Find the `revealAnswer()` function (around line 530) and add a call to refresh stats:

```javascript
function revealAnswer() {
  fetch("/instructor/reveal", { method: "POST" })
    .then((response) => response.json())
    .then((data) => {
      if (data.success) {
        showAlert("Answer revealed to students! ✓", "success");
        document.getElementById("revealBtn").disabled = true;

        // Add this line to refresh and show results:
        setTimeout(updateStats, 500);
      } else {
        showAlert(data.message || "Failed to reveal answer", "error");
      }
    })
    .catch((error) => {
      showAlert("Error revealing answer", "error");
    });
}
```

---

## Step 6: Test Your Changes

1. **Start the server:**

   ```powershell
   cd "c:\Users\Lenovo\Documents\uni\5th Sem\Network Programming\assignment\New folder\quizpoll"
   java -cp out server.MainServer
   ```

2. **Open instructor dashboard:**

   - Go to: http://localhost:8090/instructor.html

3. **Create and run a poll:**

   - Fill in question and options
   - Click "Create Poll"
   - Click "Start Poll"

4. **Have students answer** (open student clients)

5. **End the poll:**

   - Click "End Poll"

6. **Reveal answer:**
   - Click "Reveal Answer"
   - **The results panel should appear with bar charts!**

---

## What You'll See

After clicking "Reveal Answer", you'll see a new panel that looks like:

```
┌─────────────────────────────────────────┐
│          📊 Poll Results                │
├─────────────────────────────────────────┤
│  Total Responses: 20   Correct: B       │
├─────────────────────────────────────────┤
│  A. Option A                      10.0% │
│  ██░░░░░░░░░░░░░░░░░░   2 votes        │
│                                         │
│  B. Option B  ✓ CORRECT           75.0% │
│  ███████████████░░░░░   15 votes       │
│                                         │
│  C. Option C                      10.0% │
│  ██░░░░░░░░░░░░░░░░░░   2 votes        │
│                                         │
│  D. Option D                       5.0% │
│  █░░░░░░░░░░░░░░░░░░░   1 vote         │
└─────────────────────────────────────────┘
```

---

## Quick Copy-Paste Version

If you want me to create a complete updated `instructor.html` file with all these changes, just say "create the full file" and I'll generate it for you!

---

## Bonus: Add Auto-Refresh

To make results update automatically, add this to the end of your `<script>` section:

```javascript
// Auto-refresh stats every 2 seconds when poll is active
setInterval(() => {
  updateStats();
}, 2000);
```

This will update the chart in real-time as students answer!

---

## Summary of Changes

| Step | File            | What to Add                 | Where                        |
| ---- | --------------- | --------------------------- | ---------------------------- |
| 1    | instructor.html | Results panel HTML          | After Statistics Panel       |
| 2    | instructor.html | CSS styles for charts       | In `<style>` section         |
| 3    | instructor.html | `displayResults()` function | In `<script>` section        |
| 4    | instructor.html | Call `displayResults()`     | In `updateStats()` function  |
| 5    | instructor.html | Refresh after reveal        | In `revealAnswer()` function |

---

Would you like me to:

1. **Create the complete updated instructor.html file** with all changes?
2. **Show you specific line numbers** where to add each piece?
3. **Create a separate student.html page** that also shows results?

Just let me know what you prefer! 🚀
