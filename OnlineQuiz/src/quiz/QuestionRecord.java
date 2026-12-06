
package quiz;

import java.io.Serializable;
import java.util.Arrays;

public class QuestionRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private int qid;
    private String question;
    private String[] options;
    private int answer;
    private String category;
    private String difficulty;

    public QuestionRecord(
            int qid,
            String question,
            String[] options,
            int answer,
            String category,
            String difficulty) {

        this.qid = qid;
        this.question = question;
        this.options = Arrays.copyOf(options, options.length);
        this.answer = answer;
        this.category = category;
        this.difficulty = difficulty;
    }

    public int getQid() {
        return qid;
    }

    public String getQuestion() {
        return question;
    }

    public String[] getOptions() {
        return Arrays.copyOf(options, options.length);
    }

    public int getAnswer() {
        return answer;
    }

    public String getCategory() {
        return category;
    }

    public String getDifficulty() {
        return difficulty;
    }
}
