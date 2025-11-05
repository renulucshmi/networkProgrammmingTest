package server;

import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.ArrayList;
import server.Models.Poll;
import server.Models.PollStats;
import server.Models.Question;

/**
 * Thread-safe poll management.
 * Handles poll lifecycle: create, start, end, reveal, vote tallying, and Q&A.
 */
public class PollManager {
    
    // Current active poll (thread-safe reference)
    private final AtomicReference<Poll> currentPoll = new AtomicReference<>(null);
    
    // Poll ID counter
    private final AtomicInteger pollIdCounter = new AtomicInteger(1);
    
    // Question ID counter
    private final AtomicInteger questionIdCounter = new AtomicInteger(1);
    
    // Q&A storage: pollId -> List of questions
    private final ConcurrentHashMap<String, ConcurrentHashMap<String, Question>> questions = new ConcurrentHashMap<>();
    
    /**
     * Create a new poll (but don't start it yet).
     */
    public Poll createPoll(String question, String[] options, int correctIndex, int timeoutSeconds) {
        String pollId = "poll" + pollIdCounter.getAndIncrement();
        Poll poll = new Poll(pollId, question, options, correctIndex, timeoutSeconds);
        currentPoll.set(poll);
        System.out.println("[PollManager] Poll created: " + pollId + " - " + question);
        return poll;
    }
    
    /**
     * Start the current poll (make it active).
     */
    public Poll startPoll() {
        Poll poll = currentPoll.get();
        if (poll == null) {
            System.out.println("[PollManager] No poll to start. Create one first.");
            return null;
        }
        if (poll.active) {
            System.out.println("[PollManager] Poll already active.");
            return poll;
        }
        poll.active = true;
        System.out.println("[PollManager] Poll started: " + poll.id);
        return poll;
    }
    
    /**
     * End the current poll (stop accepting answers).
     */
    public Poll endPoll() {
        Poll poll = currentPoll.get();
        if (poll == null) {
            System.out.println("[PollManager] No active poll to end.");
            return null;
        }
        poll.active = false;
        System.out.println("[PollManager] Poll ended: " + poll.id);
        return poll;
    }
    
    /**
     * Reveal the correct answer.
     */
    public Poll revealAnswer() {
        Poll poll = currentPoll.get();
        if (poll == null) {
            System.out.println("[PollManager] No poll to reveal.");
            return null;
        }
        poll.revealed = true;
        System.out.println("[PollManager] Answer revealed: " + poll.getCorrectChoice());
        return poll;
    }
    
    /**
     * Record a student's answer.
     * Returns true if answer was recorded, false if poll not active or invalid.
     */
    public boolean tallyAnswer(String pollId, String choice, String studentName) {
        Poll poll = currentPoll.get();
        
        // Validate poll exists and is active
        if (poll == null || !poll.id.equals(pollId)) {
            return false;
        }
        if (!poll.active) {
            System.out.println("[PollManager] Poll not active, answer rejected.");
            return false;
        }
        
        // Convert choice (A/B/C/D) to index
        int index = Poll.choiceToIndex(choice);
        if (index < 0 || index >= poll.options.length) {
            System.out.println("[PollManager] Invalid choice: " + choice);
            return false;
        }
        
        // Increment count (thread-safe)
        poll.incrementCount(index);
        
        // Record student's answer if studentName is provided
        if (studentName != null && !studentName.isEmpty()) {
            poll.recordStudentAnswer(studentName, index);
        }
        
        System.out.println("[PollManager] Answer recorded: " + choice + " for " + pollId + 
                          (studentName != null ? " by " + studentName : ""));
        return true;
    }
    
    /**
     * Get current poll (may be null).
     */
    public Poll getCurrentPoll() {
        return currentPoll.get();
    }
    
    /**
     * Get a snapshot of current statistics for the dashboard.
     */
    public PollStats getStats() {
        Poll poll = currentPoll.get();
        if (poll == null) {
            return new PollStats(); // Empty stats
        }
        return new PollStats(poll);
    }
    
    /**
     * Check if there's an active poll.
     */
    public boolean hasActivePoll() {
        Poll poll = currentPoll.get();
        return poll != null && poll.active;
    }
    
    /**
     * Add a question from a student during Q&A session.
     * Returns the created Question object.
     */
    public Question addQuestion(String pollId, String studentName, String questionText) {
        if (pollId == null || studentName == null || questionText == null) {
            return null;
        }
        
        String qId = "q" + questionIdCounter.getAndIncrement();
        Question question = new Question(qId, studentName, pollId, questionText);
        
        // Get or create question map for this poll
        questions.computeIfAbsent(pollId, k -> new ConcurrentHashMap<>()).put(qId, question);
        
        System.out.println("[PollManager] Question added: " + qId + " from " + studentName);
        return question;
    }
    
    /**
     * Answer a question (instructor response).
     */
    public boolean answerQuestion(String questionId, String answerText) {
        if (questionId == null || answerText == null) {
            return false;
        }
        
        // Find the question across all polls
        for (ConcurrentHashMap<String, Question> pollQuestions : questions.values()) {
            Question q = pollQuestions.get(questionId);
            if (q != null) {
                q.answer = answerText;
                System.out.println("[PollManager] Question answered: " + questionId);
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Get all questions for a specific poll.
     */
    public java.util.List<Question> getQuestions(String pollId) {
        ConcurrentHashMap<String, Question> pollQuestions = questions.get(pollId);
        if (pollQuestions == null) {
            return new java.util.ArrayList<>();
        }
        return new java.util.ArrayList<>(pollQuestions.values());
    }
    
    /**
     * Get all questions for the current poll.
     */
    public java.util.List<Question> getCurrentPollQuestions() {
        Poll poll = currentPoll.get();
        if (poll == null) {
            return new java.util.ArrayList<>();
        }
        return getQuestions(poll.id);
    }
}

