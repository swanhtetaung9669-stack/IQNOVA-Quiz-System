package quiz;

import java.io.Serializable;
import java.util.*;

public class Question implements Serializable {

    private String question;
    private String[] options;
    private int answer;

    public Question(String question, String[] options, int answer) {

        this.question = question;

        // Store the correct answer text
        String correctAnswer = options[answer];

        // Copy options so the original array isn't changed
        List<String> optionList =
                new ArrayList<>(Arrays.asList(options));

        // Randomly shuffle options
        Collections.shuffle(optionList);

        this.options =
                optionList.toArray(new String[0]);

        // Find where the correct answer moved
        this.answer =
                optionList.indexOf(correctAnswer);
    }

    public String getQuestion() {
        return question;
    }

    public String[] getOptions() {
        return options;
    }

    public int getAnswer() {
        return answer;
    }
}