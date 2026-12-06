
package quiz;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MultiplayerPlayer {

    // =========================================
    // PLAYER INFORMATION
    // =========================================

    private final String token;
    private final String name;
    private final boolean host;

    // =========================================
    // PLAYER STATUS
    // =========================================

    private boolean ready = false;
    private boolean connected = true;
    private boolean finished = false;

    // =========================================
    // QUIZ INFORMATION
    // =========================================

    private final List<Integer> answers =
            new ArrayList<>();

    private final List<Long> questionTimesMs =
            new ArrayList<>();

    private int score = 0;
    private long totalTimeMs = 0;

    private volatile long lastHeartbeat = System.currentTimeMillis();
    
 // =========================================
 // CURRENT QUESTION TIMER
 // =========================================

 private long questionStartTime = 0;

 private long questionDeadline = 0;

 private static final long QUESTION_TIME_LIMIT_MS = 30000;

//Small allowance for HTTP request transit and processing.
private static final long ANSWER_SUBMISSION_GRACE_MS = 500;
    
    // =========================================
    // CONSTRUCTOR
    // =========================================

    public MultiplayerPlayer(
            String token,
            String name,
            boolean host
    ) {

        this.token = token;
        this.name = name;
        this.host = host;
    }

    // =========================================
    // GETTERS
    // =========================================

    public String getToken() {
        return token;
    }

    public String getName() {
        return name;
    }

    public boolean isHost() {
        return host;
    }

    public synchronized boolean isReady() {
        return ready;
    }

    public synchronized boolean isConnected() {
        return connected;
    }

    public synchronized boolean isFinished() {
        return finished;
    }

    public synchronized int getScore() {
        return score;
    }

    public synchronized long getTotalTimeMs() {
        return totalTimeMs;
    }

    public synchronized List<Integer> getAnswers() {

        return Collections.unmodifiableList(
                new ArrayList<>(answers)
        );
    }

    public synchronized List<Long> getQuestionTimesMs() {

        return Collections.unmodifiableList(
                new ArrayList<>(questionTimesMs)
        );
    }

    // =========================================
    // READY STATUS
    // =========================================

    public synchronized void setReady(boolean ready) {

        if (!finished && connected) {
            this.ready = ready;
        }
    }

    // =========================================
    // CONNECTION STATUS
    // =========================================

    public synchronized void setConnected(boolean connected) {

        this.connected = connected;

        if (connected) {
            heartbeat();
        } else {
            ready = false;
        }
    }

    // =========================================
    // QUIZ ANSWERS
    // =========================================

    public synchronized boolean submitAnswer(
            int answer,
            long timeMs
    ) {

        if (finished || !connected) {
            return false;
        }

        if (answer < -1 || answer > 3) {
            return false;
        }

        if (timeMs < 0 || timeMs > QUESTION_TIME_LIMIT_MS) {
            return false;
        }

        answers.add(answer);
        questionTimesMs.add(timeMs);

        totalTimeMs += timeMs;

        return true;
    }

    public synchronized void resetQuestionTimer() {
        questionStartTime = 0;
        questionDeadline = 0;
    }
    
    // =========================================
    // FINISH QUIZ
    // =========================================

    public synchronized boolean finishQuiz(int score) {

        if (finished) {
            return false;
        }

        if (score < 0) {
            return false;
        }

        this.score = score;
        this.finished = true;

        return true;
    }

    public synchronized void finishQuizForDisconnect(
            List<Question> questions) {

        // Do not calculate the result more than once.
        if (finished) {
            return;
        }

        int finalScore = 0;

        // Calculate points from answers already submitted.
        for (int i = 0; i < answers.size(); i++) {

            if (i < questions.size()
                    && answers.get(i) == questions.get(i).getAnswer()) {

                finalScore++;
            }
        }

        // Unanswered questions count as incorrect.
        int unansweredCount = questions.size() - answers.size();

        if (unansweredCount > 0) {
            totalTimeMs += unansweredCount * QUESTION_TIME_LIMIT_MS;
        }

        score = finalScore;
        finished = true;
        connected = false;
        ready = false;
    }
    
    // =========================================
    // QUIZ PROGRESS
    // =========================================

    public synchronized int getAnsweredCount() {
        return answers.size();
    }

    public synchronized void resetReady() {
        ready = false;
    }
    
    public void heartbeat() {
        lastHeartbeat = System.currentTimeMillis();
    }

    public boolean isDisconnected(long timeoutMs) {
        return System.currentTimeMillis() - lastHeartbeat > timeoutMs;
    }
    
    public synchronized void resetForNewGame() {

        ready = false;
        finished = false;

        answers.clear();
        questionTimesMs.clear();

        score = 0;
        totalTimeMs = 0;

        // Reset question timer for the next game.
        questionStartTime = 0;
        questionDeadline = 0;
        
        heartbeat();
    }
    
 // =========================================
 // QUESTION TIMER MANAGEMENT
 // =========================================

    public synchronized void startQuestionTimer() {

        if (questionStartTime != 0) {
            return;
        }

        questionStartTime = System.currentTimeMillis();

        questionDeadline =
                questionStartTime + QUESTION_TIME_LIMIT_MS;
    }

 public synchronized long getRemainingTimeMs() {

     if (questionDeadline == 0) {
         return QUESTION_TIME_LIMIT_MS;
     }

     return Math.max(
             0,
             questionDeadline - System.currentTimeMillis()
     );
 }

 public synchronized long getElapsedTimeMs() {

     if (questionStartTime == 0) {
         return 0;
     }

     return Math.min(
             QUESTION_TIME_LIMIT_MS,
             Math.max(
                     0,
                     System.currentTimeMillis() - questionStartTime
             )
     );
 }

 public synchronized boolean isQuestionTimeExpired() {
	    return questionDeadline != 0
	            && System.currentTimeMillis()
	                    > questionDeadline + ANSWER_SUBMISSION_GRACE_MS;
	}
}
