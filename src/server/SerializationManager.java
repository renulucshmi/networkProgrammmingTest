package server;

import java.io.*;
import java.util.Map;
import java.util.HashMap;
import server.Models.Poll;
import server.Models.Student;

/**
 * Poll State Persistence Manager using Java Object Serialization.
 * 
 * This class handles saving and loading poll data to/from disk, enabling:
 * - Server crash recovery (reload state after restart)
 * - Poll history archival (save completed polls)
 * - CSV export for data analysis
 * - Automatic periodic backups
 * 
 * Network Programming Concepts:
 * - Object Serialization - Converting objects to byte streams
 * - File I/O - Reading/writing binary data
 * - Data Persistence - Saving state across sessions
 * - CSV Export - Human-readable data format
 * 
 * How Serialization Works:
 * 1. Convert Java objects (Poll, Student) to byte stream
 * 2. Write byte stream to file (poll_state.ser)
 * 3. On recovery, read byte stream from file
 * 4. Reconstruct Java objects from byte stream
 * 
 * Why Use Serialization?
 * - Preserves entire object graph (including nested objects)
 * - Type-safe (knows the object's class)
 * - Handles complex data structures automatically
 * - Java built-in (no external libraries needed)
 * 
 * Real-World Usage:
 * - Session persistence in web servers
 * - Saving game state in video games
 * - Caching data to reduce database queries
 * - Distributed systems (RMI uses serialization)
 */
public class SerializationManager {
    
    // File where current poll state is saved
    private static final String STATE_FILE = "poll_state.ser";
    
    // Directory for archiving completed poll history
    private static final String HISTORY_DIR = "poll_history";
    
    /**
     * Save current poll state to disk for crash recovery.
     * 
     * Serializes the poll and all student data to a file. If the server crashes,
     * this file can be loaded to restore the exact state before the crash.
     * 
     * Process:
     * 1. Create a PollSnapshot object containing poll + students
     * 2. Open an ObjectOutputStream to the state file
     * 3. Write the snapshot object (automatically serializes nested objects)
     * 4. Close the stream (ensures data is flushed to disk)
     * 
     * @param poll - Current poll to save (null if no poll active)
     * @param students - Map of all connected students
     * @return true if save successful, false otherwise
     */
    public boolean savePollState(Poll poll, Map<String, Student> students) {
        if (poll == null) {
            System.out.println("[Serialization] No poll to save");
            return false;
        }
        
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(STATE_FILE))) {
            
            // Create snapshot containing all state to save
            PollSnapshot snapshot = new PollSnapshot(poll, students);
            
            // Serialize and write to file (Java handles the complexity)
            oos.writeObject(snapshot);
            
            System.out.println("[Serialization] State saved: " + poll.id + 
                             " (" + students.size() + " students)");
            return true;
            
        } catch (IOException e) {
            System.err.println("[Serialization] Save failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Load previously saved poll state from disk.
     * 
     * Reads the serialized state file and reconstructs the Poll and Student
     * objects exactly as they were when saved. Useful for server recovery
     * after crashes or restarts.
     * 
     * Process:
     * 1. Check if state file exists
     * 2. Open an ObjectInputStream to read the file
     * 3. Read the serialized object (automatic deserialization)
     * 4. Cast to PollSnapshot and return
     * 
     * @return PollSnapshot containing restored poll and students, or null if no saved state
     */
    public PollSnapshot loadPollState() {
        File stateFile = new File(STATE_FILE);
        if (!stateFile.exists()) {
            System.out.println("[Serialization] No saved state found");
            return null;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(STATE_FILE))) {
            
            // Read and deserialize the snapshot object
            PollSnapshot snapshot = (PollSnapshot) ois.readObject();
            
            // Calculate how old this saved state is
            long ageMinutes = (System.currentTimeMillis() - snapshot.snapshotTime) / 60000;
            System.out.println("[Serialization] State restored: " + snapshot.poll.id + 
                             " (saved " + ageMinutes + " minutes ago)");
            
            return snapshot;
            
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[Serialization] Load failed: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Archive a completed poll to the history directory.
     * 
     * Moves the poll to long-term storage, separate from the active state file.
     * Useful for maintaining records of all past polls for analysis.
     * 
     * @param poll - The completed poll to archive
     * @param students - Student data at time of poll completion
     * @return true if archival successful, false otherwise
     */
    public boolean archivePoll(Poll poll, Map<String, Student> students) {
        if (poll == null) return false;
        
        try {
            // Create history directory if it doesn't exist
            File historyDir = new File(HISTORY_DIR);
            if (!historyDir.exists()) {
                historyDir.mkdirs();
            }
            
            // Save with timestamp
            String filename = String.format("%s/%s_%d.ser", 
                                          HISTORY_DIR, 
                                          poll.id, 
                                          System.currentTimeMillis());
            
            try (ObjectOutputStream oos = new ObjectOutputStream(
                    new FileOutputStream(filename))) {
                
                PollSnapshot snapshot = new PollSnapshot(poll, students);
                oos.writeObject(snapshot);
                
                System.out.println("[Serialization] Poll archived: " + filename);
                return true;
            }
            
        } catch (IOException e) {
            System.err.println("[Serialization] Archive failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Delete current state file (after successful restore or reset).
     */
    public boolean clearSavedState() {
        File stateFile = new File(STATE_FILE);
        if (stateFile.exists()) {
            boolean deleted = stateFile.delete();
            if (deleted) {
                System.out.println("[Serialization] Saved state cleared");
            }
            return deleted;
        }
        return false;
    }
    
    /**
     * Export poll results to CSV format.
     */
    public boolean exportToCSV(Poll poll, Map<String, Student> students, String filepath) {
        if (poll == null) return false;
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(filepath))) {
            
            // CSV Header
            writer.println("Student Name,Answer Choice,Is Correct,Answered");
            
            // Data rows
            for (Student student : students.values()) {
                Integer answerIndex = poll.getStudentAnswer(student.name);
                String choice = answerIndex != null ? Poll.indexToChoice(answerIndex) : "N/A";
                boolean answered = answerIndex != null;
                boolean isCorrect = answered && answerIndex == poll.correctIndex;
                
                writer.println(String.format("%s,%s,%s,%s",
                    escapeCSV(student.name),
                    choice,
                    isCorrect ? "Yes" : "No",
                    answered ? "Yes" : "No"
                ));
            }
            
            System.out.println("[Serialization] Exported to CSV: " + filepath);
            return true;
            
        } catch (IOException e) {
            System.err.println("[Serialization] CSV export failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Escape CSV special characters.
     */
    private String escapeCSV(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
    
    /**
     * Serializable snapshot of poll state.
     */
    public static class PollSnapshot implements Serializable {
        private static final long serialVersionUID = 1L;
        
        public final SerializablePoll poll;
        public final Map<String, SerializableStudent> students;
        public final long snapshotTime;
        
        public PollSnapshot(Poll poll, Map<String, Student> students) {
            this.poll = new SerializablePoll(poll);
            this.students = new HashMap<>();
            
            // Convert to serializable students
            for (Map.Entry<String, Student> entry : students.entrySet()) {
                this.students.put(entry.getKey(), new SerializableStudent(entry.getValue()));
            }
            
            this.snapshotTime = System.currentTimeMillis();
        }
    }
    
    /**
     * Serializable version of Poll (without transient fields).
     */
    public static class SerializablePoll implements Serializable {
        private static final long serialVersionUID = 1L;
        
        public final String id;
        public final String question;
        public final String[] options;
        public final int correctIndex;
        public final boolean active;
        public final boolean revealed;
        public final Map<String, Integer> studentAnswers;
        
        public SerializablePoll(Poll poll) {
            this.id = poll.id;
            this.question = poll.question;
            this.options = poll.options.clone();
            this.correctIndex = poll.correctIndex;
            this.active = poll.active;
            this.revealed = poll.revealed;
            this.studentAnswers = new HashMap<>(poll.studentAnswers);
        }
        
        /**
         * Restore to Poll object.
         */
        public Poll toPoll() {
            Poll restored = new Poll(id, question, options, correctIndex, 300);
            restored.active = this.active;
            restored.revealed = this.revealed;
            restored.studentAnswers.putAll(this.studentAnswers);
            return restored;
        }
    }
    
    /**
     * Serializable version of Student.
     */
    public static class SerializableStudent implements Serializable {
        private static final long serialVersionUID = 1L;
        
        public final String name;
        public final String id;
        public String currentPollAnswered;
        
        public SerializableStudent(Student student) {
            this.name = student.name;
            this.id = student.id;
            this.currentPollAnswered = student.currentPollAnswered;
        }
        
        /**
         * Restore to Student object.
         */
        public Student toStudent() {
            Student restored = new Student(name, id);
            restored.currentPollAnswered = this.currentPollAnswered;
            return restored;
        }
    }
}
