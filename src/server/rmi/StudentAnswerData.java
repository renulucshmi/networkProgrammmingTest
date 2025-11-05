package server.rmi;

import java.io.Serializable;

/**
 * Individual student answer data for RMI transmission.
 */
public class StudentAnswerData implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public String studentName;
    public String answer;
    public boolean isCorrect;
    public long timestamp;
    
    public StudentAnswerData(String studentName, String answer, boolean isCorrect) {
        this.studentName = studentName;
        this.answer = answer;
        this.isCorrect = isCorrect;
        this.timestamp = System.currentTimeMillis();
    }
}
