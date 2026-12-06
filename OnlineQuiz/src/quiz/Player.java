
package quiz;

import java.io.Serializable;

public class Player implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private int score;
    private int totalQuestions;
    private String category;
    private int timeLimit;

    // Total time spent answering all questions (milliseconds)
    private long totalTimeMs;

    public Player(
            String name,
            int score,
            int totalQuestions,
            String category,
            int timeLimit,
            long totalTimeMs
    ) {

        this.name = name;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.category = category;
        this.timeLimit = timeLimit;
        this.totalTimeMs = totalTimeMs;
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public String getCategory() {
        return category;
    }

    public int getTimeLimit() {
        return timeLimit;
    }

    public long getTotalTimeMs() {
        return totalTimeMs;
    }
}
