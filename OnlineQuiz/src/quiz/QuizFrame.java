
package quiz;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class QuizFrame extends JFrame {

    // =====================================================
    // RMI SERVICE
    // =====================================================

    private QuizService service;

    // =====================================================
    // QUIZ DATA
    // =====================================================

    private List<Question> questions;
    private List<Integer> answers = new ArrayList<Integer>();

    private int current = 0;
    private int score = 0;

    private String playerName;
    private String selectedCategory;

    // =====================================================
    // TIMER
    // =====================================================

    private static final int TIME_LIMIT = 10;

    private int timeLeft = TIME_LIMIT;

    private JLabel lblTimer;
    private javax.swing.Timer questionTimer;

    // =====================================================
    // TOTAL FINISH TIME
    // =====================================================

    private long totalTimeMs = 0;
    private long questionStartTime;

    // =====================================================
    // DIFFICULTY
    // =====================================================

    private JLabel lblDifficulty;

    private boolean processingAnswer = false;

    // =====================================================
    // GUI COMPONENTS
    // =====================================================

    private JLabel lblWelcome;
    private JLabel lblCategory;
    private JLabel lblProgress;
    private JLabel lblScore;
    private JLabel lblQuestion;

    private JProgressBar progressBar;

    private JButton answer1;
    private JButton answer2;
    private JButton answer3;
    private JButton answer4;

    private JButton next;

    private int selectedAnswer = -1;

    // =====================================================
    // COLORS
    // =====================================================

    private final Color BACKGROUND = new Color(15, 23, 42);
    private final Color CARD = new Color(30, 41, 59);
    private final Color BUTTON = new Color(37, 50, 75);
    private final Color ACCENT = new Color(99, 102, 241);
    private final Color TEXT = new Color(248, 250, 252);
    private final Color SECONDARY_TEXT = new Color(148, 163, 184);
    private final Color SUCCESS = new Color(34, 197, 94);
    private final Color ERROR = new Color(239, 68, 68);

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public QuizFrame(String name, String category) {

        playerName = name;
        selectedCategory = category;

        timeLeft = TIME_LIMIT;

        service = OnlineQuiz.service;

        // =================================================
        // GET QUESTIONS FROM SERVER
        // =================================================

        try {

            if (service == null) {
                throw new Exception("Server is not connected.");
            }

            questions = service.getQuizQuestions(selectedCategory);

            if (questions == null || questions.isEmpty()) {

                JOptionPane.showMessageDialog(
                        null,
                        "No questions found for this category.\n"
                                + "Please choose another category.",
                        "No Questions Available",
                        JOptionPane.WARNING_MESSAGE
                );

                dispose();
                new NameFrame();
                return;
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    null,
                    "Cannot get quiz questions from server.\n"
                            + e.getMessage(),
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();

            dispose();
            new NameFrame();
            return;
        }

        // =================================================
        // FRAME SETTINGS
        // =================================================

        setTitle("IQNOVA | " + playerName);
        IQNOVABranding.applyWindowIcon(this);

        setSize(850, 650);
        setMinimumSize(new Dimension(750, 600));

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // =================================================
        // MAIN PANEL
        // =================================================

        JPanel mainPanel = new JPanel(
                new BorderLayout(0, 15)
        );

        mainPanel.setBackground(BACKGROUND);

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        25, 30, 25, 30
                )
        );

        // =================================================
        // HEADER
        // =================================================

        JPanel headerPanel = new JPanel(
                new BorderLayout()
        );

        headerPanel.setBackground(BACKGROUND);

        // PLAYER AND CATEGORY

        JPanel welcomePanel = new JPanel();

        welcomePanel.setLayout(
                new BoxLayout(
                        welcomePanel,
                        BoxLayout.Y_AXIS
                )
        );

        welcomePanel.setBackground(BACKGROUND);

        lblWelcome = new JLabel(
                "Welcome, " + playerName
        );

        lblWelcome.setFont(
                new Font("Inter", Font.BOLD, 21)
        );

        lblWelcome.setForeground(TEXT);

        lblCategory = new JLabel(
                "Category: " + getCategoryDisplayName()
        );

        lblCategory.setFont(
                new Font("Inter", Font.PLAIN, 12)
        );

        lblCategory.setForeground(SECONDARY_TEXT);

        welcomePanel.add(lblWelcome);
        welcomePanel.add(Box.createVerticalStrut(5));
        welcomePanel.add(lblCategory);

        // TIMER

        JPanel timerPanel = new JPanel(
                new GridLayout(2, 1)
        );

        timerPanel.setBackground(BACKGROUND);

        JLabel timerTitle = new JLabel(
                "TIME LEFT",
                SwingConstants.CENTER
        );

        timerTitle.setFont(
                new Font("Inter", Font.BOLD, 11)
        );

        timerTitle.setForeground(SECONDARY_TEXT);

        lblTimer = new JLabel(
                timeLeft + "s",
                SwingConstants.CENTER
        );

        lblTimer.setFont(
                new Font("Inter", Font.BOLD, 20)
        );

        lblTimer.setForeground(SUCCESS);

        timerPanel.add(timerTitle);
        timerPanel.add(lblTimer);

        // SCORE

        JPanel scorePanel = new JPanel(
                new GridLayout(2, 1)
        );

        scorePanel.setBackground(BACKGROUND);

        JLabel scoreTitle = new JLabel(
                "SCORE",
                SwingConstants.RIGHT
        );

        scoreTitle.setFont(
                new Font("Inter", Font.BOLD, 11)
        );

        scoreTitle.setForeground(SECONDARY_TEXT);

        lblScore = new JLabel(
                "0",
                SwingConstants.RIGHT
        );

        lblScore.setFont(
                new Font("Inter", Font.BOLD, 20)
        );

        lblScore.setForeground(TEXT);

        scorePanel.add(scoreTitle);
        scorePanel.add(lblScore);

        headerPanel.add(
                welcomePanel,
                BorderLayout.WEST
        );

        headerPanel.add(
                timerPanel,
                BorderLayout.CENTER
        );

        headerPanel.add(
                scorePanel,
                BorderLayout.EAST
        );

        mainPanel.add(
                headerPanel,
                BorderLayout.NORTH
        );

        // =================================================
        // QUIZ CARD
        // =================================================

        JPanel quizCard = new JPanel(
                new BorderLayout(0, 10)
        );

        quizCard.setBackground(CARD);

        quizCard.setBorder(
                BorderFactory.createEmptyBorder(
                        25, 30, 25, 30
                )
        );

        // =================================================
        // QUIZ CARD TOP
        // =================================================

        JPanel quizTopPanel = new JPanel(
                new BorderLayout()
        );

        quizTopPanel.setBackground(CARD);

        lblProgress = new JLabel(
                "QUESTION 1 OF " + questions.size()
        );

        lblProgress.setFont(
                new Font("Inter", Font.BOLD, 13)
        );

        lblProgress.setForeground(
                new Color(129, 140, 248)
        );

        lblDifficulty = new JLabel(
                "EASY",
                SwingConstants.CENTER
        );

        lblDifficulty.setFont(
                new Font("Inter", Font.BOLD, 15)
        );

        lblDifficulty.setForeground(
                new Color(34, 197, 94)
        );

        quizTopPanel.add(
                lblProgress,
                BorderLayout.WEST
        );

        quizTopPanel.add(
                lblDifficulty,
                BorderLayout.CENTER
        );

        progressBar = new JProgressBar(
                0,
                questions.size()
        );

        progressBar.setValue(1);

        progressBar.setPreferredSize(
                new Dimension(160, 10)
        );

        progressBar.setBorderPainted(false);
        progressBar.setForeground(ACCENT);

        progressBar.setBackground(
                new Color(51, 65, 85)
        );

        progressBar.setStringPainted(false);

        quizTopPanel.add(
                progressBar,
                BorderLayout.EAST
        );

        quizCard.add(
                quizTopPanel,
                BorderLayout.NORTH
        );

        // =================================================
        // CENTER AREA
        // =================================================

        JPanel centerPanel = new JPanel(
                new BorderLayout(0, 20)
        );

        centerPanel.setBackground(CARD);

        JPanel questionPanel = new JPanel(
                new GridBagLayout()
        );

        questionPanel.setBackground(CARD);

        GridBagConstraints questionConstraints =
                new GridBagConstraints();

        questionConstraints.gridx = 0;
        questionConstraints.gridy = 0;

        questionConstraints.weightx = 1;
        questionConstraints.weighty = 1;

        questionConstraints.fill =
                GridBagConstraints.BOTH;

        questionConstraints.anchor =
                GridBagConstraints.CENTER;

        questionConstraints.insets =
                new Insets(20, 45, 20, 45);

        lblQuestion = new JLabel(
                "",
                SwingConstants.CENTER
        );

        lblQuestion.setFont(
                new Font("Inter", Font.BOLD, 25)
        );

        lblQuestion.setForeground(TEXT);

        lblQuestion.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        lblQuestion.setVerticalAlignment(
                SwingConstants.CENTER
        );

        questionPanel.add(
                lblQuestion,
                questionConstraints
        );

        centerPanel.add(
                questionPanel,
                BorderLayout.CENTER
        );

        // =================================================
        // ANSWER BUTTON PANEL
        // =================================================

        JPanel answerPanel = new JPanel(
                new GridLayout(2, 2, 20, 18)
        );

        answerPanel.setBackground(CARD);

        answerPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 5, 10, 5
                )
        );

        answer1 = createAnswerButton();
        answer2 = createAnswerButton();
        answer3 = createAnswerButton();
        answer4 = createAnswerButton();

        answerPanel.add(answer1);
        answerPanel.add(answer2);
        answerPanel.add(answer3);
        answerPanel.add(answer4);

        centerPanel.add(
                answerPanel,
                BorderLayout.SOUTH
        );

        quizCard.add(
                centerPanel,
                BorderLayout.CENTER
        );

        // =================================================
        // BOTTOM PANEL
        // =================================================

        JPanel bottomPanel = new JPanel(
                new FlowLayout(
                        FlowLayout.CENTER, 0, 5
                )
        );

        bottomPanel.setBackground(CARD);

        next = new JButton("Next");

        next.setPreferredSize(
                new Dimension(150, 45)
        );

        next.setFont(
                new Font("Inter", Font.BOLD, 16)
        );

        next.setForeground(Color.WHITE);
        next.setBackground(ACCENT);

        next.setFocusPainted(false);

        next.setBorder(
                BorderFactory.createEmptyBorder()
        );

        next.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        bottomPanel.add(next);

        quizCard.add(
                bottomPanel,
                BorderLayout.SOUTH
        );

        mainPanel.add(
                quizCard,
                BorderLayout.CENTER
        );

        add(mainPanel);

        // =================================================
        // ANSWER BUTTON EVENTS
        // =================================================

        answer1.addActionListener(
                e -> selectAnswer(0)
        );

        answer2.addActionListener(
                e -> selectAnswer(1)
        );

        answer3.addActionListener(
                e -> selectAnswer(2)
        );

        answer4.addActionListener(
                e -> selectAnswer(3)
        );

        // =================================================
        // NEXT BUTTON
        // =================================================

        next.addActionListener(
                e -> processAnswer()
        );

        // =================================================
        // STOP TIMER WHEN WINDOW CLOSES
        // =================================================

        addWindowListener(
                new java.awt.event.WindowAdapter() {

                    @Override
                    public void windowClosing(
                            java.awt.event.WindowEvent e) {

                        if (questionTimer != null) {
                            questionTimer.stop();
                        }
                    }
                }
        );

        // =================================================
        // LOAD FIRST QUESTION
        // =================================================

        loadQuestion();

        setVisible(true);
    }

    // =====================================================
    // CATEGORY DISPLAY NAME
    // =====================================================

    private String getCategoryDisplayName() {

        if ("ALL".equalsIgnoreCase(selectedCategory)) {
            return "Random Challenge";
        }

        return selectedCategory;
    }

    // =====================================================
    // CREATE ANSWER BUTTON
    // =====================================================

    private JButton createAnswerButton() {

        JButton button = new JButton();

        button.setPreferredSize(
                new Dimension(250, 80)
        );

        button.setMinimumSize(
                new Dimension(200, 70)
        );

        button.setFont(
                new Font("Inter", Font.PLAIN, 16)
        );

        button.setForeground(TEXT);
        button.setBackground(BUTTON);

        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 15, 10, 15
                )
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // =====================================================
    // UPDATE DIFFICULTY DISPLAY
    // =====================================================

    private void updateDifficultyDisplay() {

        if (current < 3) {

            lblDifficulty.setText("EASY");

            lblDifficulty.setForeground(
                    new Color(34, 197, 94)
            );

        } else if (current < 7) {

            lblDifficulty.setText("MEDIUM");

            lblDifficulty.setForeground(
                    new Color(251, 191, 36)
            );

        } else {

            lblDifficulty.setText("HARD");

            lblDifficulty.setForeground(
                    new Color(239, 68, 68)
            );
        }
    }

    // =====================================================
    // SELECT ANSWER
    // =====================================================

    private void selectAnswer(int answer) {

        if (processingAnswer || timeLeft <= 0) {
            return;
        }

        selectedAnswer = answer;

        resetButtonStyle(answer1);
        resetButtonStyle(answer2);
        resetButtonStyle(answer3);
        resetButtonStyle(answer4);

        JButton selectedButton = null;

        if (answer == 0) {
            selectedButton = answer1;
        } else if (answer == 1) {
            selectedButton = answer2;
        } else if (answer == 2) {
            selectedButton = answer3;
        } else if (answer == 3) {
            selectedButton = answer4;
        }

        if (selectedButton != null) {

            selectedButton.setBackground(ACCENT);
            selectedButton.setForeground(Color.WHITE);

            selectedButton.setFont(
                    new Font("Inter", Font.BOLD, 16)
            );
        }
    }

    // =====================================================
    // RESET BUTTON STYLE
    // =====================================================

    private void resetButtonStyle(JButton button) {

        button.setBackground(BUTTON);
        button.setForeground(TEXT);

        button.setFont(
                new Font("Inter", Font.PLAIN, 16)
        );
    }

    // =====================================================
    // COUNTDOWN TIMER
    // =====================================================

    private void startQuestionTimer() {

        if (questionTimer != null) {
            questionTimer.stop();
        }

        timeLeft = TIME_LIMIT;

        lblTimer.setText(timeLeft + "s");
        lblTimer.setForeground(SUCCESS);

        questionTimer = new javax.swing.Timer(
                1000,
                e -> {

                    timeLeft--;

                    lblTimer.setText(timeLeft + "s");

                    if (timeLeft <= 3) {
                        lblTimer.setForeground(ERROR);
                    } else {
                        lblTimer.setForeground(SUCCESS);
                    }

                    if (timeLeft <= 0) {

                        questionTimer.stop();

                        processAnswer(true);
                    }
                }
        );

        questionTimer.start();
    }

    // =====================================================
    // LOAD QUESTION
    // =====================================================

    private void loadQuestion() {

        if (questions == null || questions.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "No questions available.",
                    "Quiz Error",
                    JOptionPane.ERROR_MESSAGE
            );

            dispose();
            return;
        }

        Question q = questions.get(current);

        updateDifficultyDisplay();

        // QUESTION PROGRESS

        lblProgress.setText(
                "QUESTION "
                        + (current + 1)
                        + " OF "
                        + questions.size()
        );

        progressBar.setMaximum(questions.size());
        progressBar.setValue(current + 1);

        // QUESTION TEXT

        String questionText = q.getQuestion();

        lblQuestion.setText(
                "<html><div style='text-align:center;'>"
                        + questionText
                        + "</div></html>"
        );

        // ANSWER OPTIONS

        String[] options = q.getOptions();

        answer1.setText(
                "<html><center>" + options[0] + "</center></html>"
        );

        answer2.setText(
                "<html><center>" + options[1] + "</center></html>"
        );

        answer3.setText(
                "<html><center>" + options[2] + "</center></html>"
        );

        answer4.setText(
                "<html><center>" + options[3] + "</center></html>"
        );

        // RESET SELECTION

        selectedAnswer = -1;
        processingAnswer = false;

        resetButtonStyle(answer1);
        resetButtonStyle(answer2);
        resetButtonStyle(answer3);
        resetButtonStyle(answer4);

        // NEXT / FINISH BUTTON

        if (current == questions.size() - 1) {
            next.setText("Finish");
        } else {
            next.setText("Next");
        }

        // RECORD START TIME FOR THIS QUESTION

        questionStartTime = System.nanoTime();

        // START COUNTDOWN

        startQuestionTimer();
    }

    // =====================================================
    // PROCESS ANSWER
    // =====================================================

    private void processAnswer() {

        processAnswer(false);
    }

    // =====================================================
    // PROCESS ANSWER WITH TIMEOUT SUPPORT
    // =====================================================

    private void processAnswer(boolean timedOut) {

        if (processingAnswer) {
            return;
        }

        if (!timedOut && selectedAnswer == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an answer first.",
                    "Answer Required",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        processingAnswer = true;

        // STOP TIMER

        if (questionTimer != null) {
            questionTimer.stop();
        }

        // =================================================
        // CALCULATE TIME USED FOR THIS QUESTION
        // =================================================

        long elapsedMs =
                (System.nanoTime() - questionStartTime) / 1_000_000L;

        // Maximum 10 seconds per question

        elapsedMs = Math.min(
                elapsedMs,
                TIME_LIMIT * 1000L
        );

        // Add to total quiz time

        totalTimeMs += elapsedMs;

        // =================================================
        // CHECK ANSWER
        // =================================================

        Question q = questions.get(current);

        int correctAnswer = q.getAnswer();

        String correctAnswerText =
                q.getOptions()[correctAnswer];

        answers.add(
                timedOut ? -1 : selectedAnswer
        );

        boolean isCorrect =
                !timedOut &&
                selectedAnswer == correctAnswer;

        // CORRECT ANSWER

        if (isCorrect) {

            score++;

            lblScore.setText(
                    String.valueOf(score)
            );

            showCorrectDialog();
        }

        // WRONG ANSWER OR TIMEOUT

        else {

            if (timedOut) {

                JOptionPane.showMessageDialog(
                        this,
                        "Time's up!\n\n"
                                + "Correct answer: "
                                + correctAnswerText,
                        "Time Up",
                        JOptionPane.WARNING_MESSAGE
                );

            } else {

                showWrongDialog(correctAnswerText);
            }
        }

        // =================================================
        // MOVE TO NEXT QUESTION
        // =================================================

        current++;

        if (current < questions.size()) {

            loadQuestion();

        } else {

            finishQuiz();
        }
    }

    // =====================================================
    // CORRECT ALERT
    // =====================================================

    private void showCorrectDialog() {

        JOptionPane.showMessageDialog(
                this,
                "Correct!\n\nGreat job!",
                "Correct Answer",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // =====================================================
    // WRONG ALERT
    // =====================================================

    private void showWrongDialog(String correctAnswer) {

        JOptionPane.showMessageDialog(
                this,
                "Incorrect!\n\n"
                        + "Correct answer: "
                        + correctAnswer,
                "Wrong Answer",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // =====================================================
    // FORMAT TOTAL TIME
    // =====================================================

    private String getFormattedTotalTime() {

        return String.format(
                "%.2f seconds",
                totalTimeMs / 1000.0
        );
    }

    // =====================================================
    // FINISH QUIZ
    // =====================================================

    private void finishQuiz() {

        if (questionTimer != null) {
            questionTimer.stop();
        }

        try {

            // SAVE SCORE AND TOTAL TIME THROUGH RMI

            service.saveScore(
                    playerName,
                    score,
                    questions.size(),
                    selectedCategory,
                    TIME_LIMIT,
                    totalTimeMs
            );

            dispose();

            // OPEN RESULT SCREEN

            new ResultFrame(
                    score,
                    questions.size(),
                    selectedCategory,
                    TIME_LIMIT,
                    totalTimeMs
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error submitting quiz.\n\n"
                            + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }
    



public static String getHtml() {

    return """

<!DOCTYPE html>
<html lang="en">

<head>

<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>IQNOVA | Quiz</title>

<style>

* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

body {
    min-height: 100vh;
    padding: 25px 18px;
    font-family: Inter, Arial, sans-serif;
    color: #f8fafc;
    background:
        radial-gradient(circle at 15% 10%, rgba(124,58,237,0.18), transparent 35%),
        radial-gradient(circle at 85% 85%, rgba(59,130,246,0.15), transparent 35%),
        #0f172a;
    overflow-x: hidden;
}

/* BACKGROUND GLOW */

.background-glow {
    position: fixed;
    width: 300px;
    height: 300px;
    border-radius: 50%;
    filter: blur(100px);
    opacity: 0.18;
    pointer-events: none;
    z-index: -1;
    animation: glowFloat 8s ease-in-out infinite alternate;
}

.glow-one {
    background: #7c3aed;
    top: -100px;
    left: -100px;
}

.glow-two {
    background: #2563eb;
    bottom: -100px;
    right: -100px;
    animation-delay: 2s;
}

@keyframes glowFloat {
    from {
        transform: translate(0, 0);
    }
    to {
        transform: translate(45px, 35px);
    }
}

/* MAIN CONTAINER */

.container {
    width: 100%;
    max-width: 850px;
    margin: 20px auto;
}

/* HEADER */

.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 15px;
    margin-bottom: 25px;
    animation: headerEnter 0.7s ease both;
}

@keyframes headerEnter {
    from {
        opacity: 0;
        transform: translateY(-22px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

.welcome h2 {
    font-size: 25px;
    margin-bottom: 8px;
    background: linear-gradient(90deg, #c4b5fd, #60a5fa);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
}

.welcome p {
    color: #94a3b8;
    font-size: 14px;
}

/* STATS */

.stats {
    display: flex;
    gap: 12px;
}

.stat {
    min-width: 100px;
    padding: 13px 16px;
    text-align: center;
    background: rgba(30,41,59,0.9);
    border: 1px solid #334155;
    border-radius: 14px;
    box-shadow: 0 8px 25px rgba(0,0,0,0.18);
    transition: 0.25s;
}

.stat:hover {
    transform: translateY(-3px);
    border-color: #8b5cf6;
}

.stat small {
    display: block;
    color: #94a3b8;
    font-size: 11px;
    font-weight: bold;
    letter-spacing: 1px;
    margin-bottom: 7px;
}

.stat strong {
    display: block;
    font-size: 23px;
    color: #c4b5fd;
}

#timer {
    color: #4ade80;
}

#timer.warning {
    color: #f87171;
    animation: timerPulse 0.7s ease-in-out infinite alternate;
}

@keyframes timerPulse {
    from {
        transform: scale(1);
    }
    to {
        transform: scale(1.12);
    }
}

/* QUIZ CARD */

.card {
    position: relative;
    padding: 32px;
    border-radius: 22px;
    background: rgba(30,41,59,0.94);
    border: 1px solid #334155;
    box-shadow: 0 20px 55px rgba(0,0,0,0.35);
    overflow: hidden;
    animation: cardEnter 0.8s ease both;
    animation-delay: 0.15s;
}

.card::before {
    content: "";
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 4px;
    background: linear-gradient(90deg, #7c3aed, #3b82f6, #06b6d4);
}

@keyframes cardEnter {
    from {
        opacity: 0;
        transform: translateY(35px) scale(0.97);
    }
    to {
        opacity: 1;
        transform: translateY(0) scale(1);
    }
}

/* QUESTION TOP */

.top {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 12px;
    flex-wrap: wrap;
    margin-bottom: 18px;
}

#progressText {
    color: #c4b5fd;
    font-size: 13px;
    font-weight: bold;
    letter-spacing: 1px;
}

#difficulty {
    padding: 7px 13px;
    border-radius: 20px;
    background: rgba(139,92,246,0.12);
    color: #4ade80;
    border: 1px solid rgba(139,92,246,0.25);
    font-size: 12px;
    font-weight: bold;
}

/* PROGRESS BAR */

.progress {
    width: 100%;
    height: 9px;
    background: #334155;
    border-radius: 20px;
    overflow: hidden;
    margin-bottom: 35px;
}

#progressBar {
    height: 100%;
    width: 0%;
    border-radius: 20px;
    background: linear-gradient(90deg, #7c3aed, #3b82f6);
    transition: width 0.5s ease;
    box-shadow: 0 0 12px rgba(139,92,246,0.5);
}

/* QUESTION */

#question {
    min-height: 115px;
    display: flex;
    align-items: center;
    justify-content: center;
    text-align: center;
    font-size: 25px;
    line-height: 1.5;
    font-weight: bold;
    color: #f8fafc;
    margin-bottom: 30px;
    animation: questionEnter 0.4s ease both;
}

@keyframes questionEnter {
    from {
        opacity: 0;
        transform: translateY(12px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

/* ANSWERS */

.answers {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 15px;
}

.answer {
    position: relative;
    min-height: 78px;
    padding: 17px;
    border: 2px solid #475569;
    border-radius: 14px;
    background: #0f172a;
    color: #f8fafc;
    font-size: 16px;
    line-height: 1.4;
    text-align: left;
    cursor: pointer;
    overflow-wrap: anywhere;
    transition:
        background 0.2s,
        border-color 0.2s,
        transform 0.2s,
        box-shadow 0.2s;
    animation: answerEnter 0.45s ease both;
}

.answer:nth-child(1) {
    animation-delay: 0.08s;
}

.answer:nth-child(2) {
    animation-delay: 0.14s;
}

.answer:nth-child(3) {
    animation-delay: 0.20s;
}

.answer:nth-child(4) {
    animation-delay: 0.26s;
}

@keyframes answerEnter {
    from {
        opacity: 0;
        transform: translateY(15px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

.answer:hover:not(:disabled) {
    background: #25344b;
    border-color: #8b5cf6;
    transform: translateY(-3px);
    box-shadow: 0 8px 20px rgba(0,0,0,0.2);
}

.answer.selected {
    background: #164e63;
    border-color: #38bdf8;
    box-shadow: 0 0 0 2px rgba(56,189,248,0.12);
}

.answer:disabled {
    cursor: not-allowed;
    opacity: 0.65;
}

/* NEXT BUTTON */

.bottom {
    display: flex;
    justify-content: center;
    margin-top: 30px;
}

#nextButton {
    width: 200px;
    padding: 15px 20px;
    border: none;
    border-radius: 12px;
    background: linear-gradient(135deg, #7c3aed, #5b21b6);
    color: white;
    font-size: 16px;
    font-weight: bold;
    cursor: pointer;
    box-shadow: 0 8px 22px rgba(124,58,237,0.25);
    transition: 0.25s;
}

#nextButton:hover:not(:disabled) {
    transform: translateY(-3px);
    box-shadow: 0 12px 28px rgba(124,58,237,0.4);
}

#nextButton:active:not(:disabled) {
    transform: scale(0.97);
}

#nextButton:disabled {
    opacity: 0.45;
    cursor: not-allowed;
    box-shadow: none;
}

#message {
    min-height: 18px;
    text-align: center;
    color: #fca5a5;
    margin-top: 15px;
    font-size: 13px;
}

/* =====================================
   TOP DISCONNECT NOTIFICATION
===================================== */

.disconnect-toast {
    position: fixed;
    top: 18px;
    left: 50%;
    width: calc(100% - 30px);
    max-width: 450px;
    display: flex;
    align-items: center;
    gap: 14px;
    padding: 16px 19px;
    background: rgba(30,41,59,0.97);
    border: 1px solid #ef4444;
    border-left: 5px solid #ef4444;
    border-radius: 14px;
    box-shadow: 0 15px 40px rgba(0,0,0,0.4);
    backdrop-filter: blur(15px);
    z-index: 10000;
    opacity: 0;
    visibility: hidden;
    pointer-events: none;
}

.disconnect-toast.show {
    visibility: visible;
    animation: toastEnter 0.4s cubic-bezier(0.2,0.8,0.2,1) forwards;
}

.disconnect-toast.hide {
    visibility: visible;
    animation: toastOutro 0.35s ease forwards;
}

.disconnect-toast-icon {
    width: 40px;
    height: 40px;
    flex-shrink: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    background: rgba(248,113,113,0.15);
    color: #f87171;
    font-size: 20px;
    font-weight: bold;
}

.disconnect-toast-title {
    color: #f87171;
    font-size: 15px;
    font-weight: bold;
    margin-bottom: 5px;
}

.disconnect-toast-message {
    color: #cbd5e1;
    font-size: 13px;
    line-height: 1.6;
}

@keyframes toastEnter {
    0% {
        opacity: 0;
        transform: translate(-50%, -35px) scale(0.96);
    }
    70% {
        opacity: 1;
        transform: translate(-50%, 4px) scale(1.01);
    }
    100% {
        opacity: 1;
        transform: translate(-50%, 0) scale(1);
    }
}

@keyframes toastOutro {
    from {
        opacity: 1;
        transform: translate(-50%, 0) scale(1);
    }
    to {
        opacity: 0;
        transform: translate(-50%, -30px) scale(0.96);
    }
}

/* FEEDBACK MODAL */

.feedback-overlay {
    position: fixed;
    inset: 0;
    z-index: 1000;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 20px;
    background: rgba(2,6,23,0.78);
    backdrop-filter: blur(8px);
    opacity: 0;
    visibility: hidden;
    pointer-events: none;
    transition:
        opacity 0.28s ease,
        visibility 0.28s ease;
}

.feedback-overlay.show {
    opacity: 1;
    visibility: visible;
    pointer-events: auto;
}

.feedback-overlay.closing {
    opacity: 0;
    visibility: visible;
    pointer-events: none;
}

.feedback-box {
    width: 100%;
    max-width: 420px;
    padding: 32px 28px;
    border-radius: 22px;
    text-align: center;
    background: #1e293b;
    border: 1px solid #475569;
    box-shadow: 0 25px 70px rgba(0,0,0,0.55);
    transform: translateY(25px) scale(0.88);
    transition: transform 0.28s cubic-bezier(.2,.8,.2,1);
}

.feedback-overlay.show .feedback-box {
    transform: translateY(0) scale(1);
}

.feedback-overlay.closing .feedback-box {
    transform: translateY(20px) scale(0.9);
}

.feedback-icon {
    width: 76px;
    height: 76px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 20px;
    border-radius: 50%;
    font-size: 38px;
    font-weight: bold;
    animation: iconPop 0.45s ease both;
}

@keyframes iconPop {
    0% {
        opacity: 0;
        transform: scale(0.4);
    }
    70% {
        transform: scale(1.12);
    }
    100% {
        opacity: 1;
        transform: scale(1);
    }
}

.feedback-box h2 {
    font-size: 25px;
    margin-bottom: 12px;
}

.feedback-box p {
    color: #cbd5e1;
    font-size: 15px;
    line-height: 1.6;
    margin-bottom: 10px;
}

.feedback-correct .feedback-icon {
    background: rgba(34,197,94,0.15);
    border: 2px solid #22c55e;
    color: #4ade80;
}

.feedback-correct h2 {
    color: #4ade80;
}

.feedback-incorrect .feedback-icon {
    background: rgba(239,68,68,0.15);
    border: 2px solid #ef4444;
    color: #f87171;
}

.feedback-incorrect h2 {
    color: #f87171;
}

.feedback-timeout .feedback-icon {
    background: rgba(245,158,11,0.15);
    border: 2px solid #f59e0b;
    color: #fbbf24;
}

.feedback-timeout h2 {
    color: #fbbf24;
}

#modalCorrectAnswer {
    display: none;
    margin: 15px 0 20px;
    padding: 12px;
    border-radius: 10px;
    background: rgba(34,197,94,0.1);
    border: 1px solid rgba(34,197,94,0.3);
    color: #4ade80;
    font-size: 14px;
    font-weight: bold;
}

#modalContinue {
    width: 100%;
    margin-top: 15px;
    padding: 14px;
    border: none;
    border-radius: 11px;
    background: linear-gradient(135deg, #7c3aed, #5b21b6);
    color: white;
    font-size: 15px;
    font-weight: bold;
    cursor: pointer;
    transition: 0.2s;
}

#modalContinue:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 20px rgba(124,58,237,0.3);
}

/* MOBILE */

@media (max-width: 600px) {

    body {
        padding: 12px;
    }

    .container {
        margin: 12px auto;
    }

    .header {
        align-items: flex-start;
        flex-direction: column;
    }

    .welcome h2 {
        font-size: 22px;
    }

    .stats {
        width: 100%;
    }

    .stat {
        flex: 1;
        min-width: 0;
    }

    .card {
        padding: 25px 18px;
        border-radius: 18px;
    }

    #question {
        min-height: 120px;
        font-size: 20px;
    }

    .answers {
        grid-template-columns: 1fr;
        gap: 12px;
    }

    .answer {
        min-height: 65px;
        font-size: 15px;
    }

    #nextButton {
        width: 100%;
    }

    .feedback-box {
        padding: 28px 20px;
    }

}

@media (prefers-reduced-motion: reduce) {
    *,
    *::before,
    *::after {
        animation-duration: 0.01ms !important;
        animation-iteration-count: 1 !important;
        transition-duration: 0.01ms !important;
    }
}

<!-- DISCONNECT_TOAST_STYLES -->
</style>

</head>

<body>
<!-- TOP NOTIFICATION -->
<div class="disconnect-toast" id="disconnectToast">

    <div class="disconnect-toast-icon">!</div>

    <div>
        <div class="disconnect-toast-title" id="disconnectToastTitle">
            Connection Lost
        </div>

        <div class="disconnect-toast-message" id="disconnectToastMessage"></div>
    </div>

</div>
<div class="background-glow glow-one"></div>
<div class="background-glow glow-two"></div>

<div class="container">

    <div class="header">

        <div class="welcome">

            <h2 id="welcome">Welcome!</h2>

            <p id="category">Category</p>

        </div>

        <div class="stats">

            <div class="stat">

                <small>TIME LEFT</small>

                <strong id="timer">10s</strong>

            </div>

            <div class="stat">

                <small>SCORE</small>

                <strong id="score">0</strong>

            </div>

        </div>

    </div>

    <div class="card">

        <div class="top">

            <span id="progressText">QUESTION 1</span>

            <span id="difficulty">EASY</span>

        </div>

        <div class="progress">

            <div id="progressBar"></div>

        </div>

        <h2 id="question">Loading question...</h2>

        <div class="answers">

            <button class="answer" id="answer0"></button>

            <button class="answer" id="answer1"></button>

            <button class="answer" id="answer2"></button>

            <button class="answer" id="answer3"></button>

        </div>

        <div class="bottom">

            <button id="nextButton" disabled>
                Next
            </button>

        </div>

        <p id="message"></p>

    </div>

</div>

<!-- CUSTOM ANSWER FEEDBACK MODAL -->

<div id="feedbackOverlay" class="feedback-overlay">

    <div id="feedbackBox" class="feedback-box">

        <div id="feedbackIcon" class="feedback-icon">
            ✓
        </div>

        <h2 id="feedbackTitle">Correct!</h2>

        <p id="feedbackMessage">
            Excellent! Your answer is correct.
        </p>

        <div id="modalCorrectAnswer"></div>

        <button id="modalContinue">
            Continue
        </button>

    </div>

</div>

<script>

// =====================================
// SESSION DATA
// =====================================

const sessionId = sessionStorage.getItem("quizSessionId");

const playerName = sessionStorage.getItem("playerName");

const category = sessionStorage.getItem("quizCategory");

const questions = JSON.parse(
    sessionStorage.getItem("quizQuestions") || "[]"
);

const TIME_LIMIT = 30;

let current = 0;
let selectedAnswer = -1;
let remainingTimeMs = TIME_LIMIT * 1000;
let timerInterval = null;
let answerLocked = false;
let submittingQuiz = false;
let audioContext = null;
let waitingForNext = false;

let feedbackClosing = false;

// Timer sound and vibration tracking.

let lastTimerSecond = null;

// =====================================
// ELEMENTS
// =====================================

const timerElement = document.getElementById("timer");

const questionElement = document.getElementById("question");

const nextButton = document.getElementById("nextButton");

const messageElement = document.getElementById("message");

const scoreElement = document.getElementById("score");

const feedbackOverlay =
    document.getElementById("feedbackOverlay");

const feedbackBox =
    document.getElementById("feedbackBox");

const feedbackIcon =
    document.getElementById("feedbackIcon");

const feedbackTitle =
    document.getElementById("feedbackTitle");

const feedbackMessage =
    document.getElementById("feedbackMessage");

const modalCorrectAnswer =
    document.getElementById("modalCorrectAnswer");

const modalContinue =
    document.getElementById("modalContinue");

const answerButtons = [

    document.getElementById("answer0"),

    document.getElementById("answer1"),

    document.getElementById("answer2"),

    document.getElementById("answer3")

];

// =====================================
// AUDIO
// =====================================

function getAudioContext() {

    if (!audioContext) {

        const AudioContextClass =
            window.AudioContext || window.webkitAudioContext;

        if (!AudioContextClass) {
            return null;
        }

        audioContext = new AudioContextClass();

    }

    if (audioContext.state === "suspended") {
        audioContext.resume();
    }

    return audioContext;

}

// =====================================
// GENERAL SOUND FUNCTION
// =====================================

function playTone(
    frequency,
    duration,
    delay = 0,
    volume = 0.12
) {

    try {

        const context = getAudioContext();

        if (!context) return;

        const startTime = context.currentTime + delay;

        const oscillator = context.createOscillator();

        const gain = context.createGain();

        oscillator.type = "sine";

        oscillator.frequency.setValueAtTime(
            frequency,
            startTime
        );

        gain.gain.setValueAtTime(
            volume,
            startTime
        );

        gain.gain.exponentialRampToValueAtTime(
            0.001,
            startTime + duration
        );

        oscillator.connect(gain);

        gain.connect(context.destination);

        oscillator.start(startTime);

        oscillator.stop(
            startTime + duration
        );

    } catch (error) {

        console.log("Audio unavailable:", error);

    }
}


// ============================================
// TIMER TICK SOUND
// ============================================

function playTimerTickSound() {

    playTone(850, 0.12, 0, 0.20);

}

// ============================================
// CORRECT ANSWER SOUND
// ============================================

function playCorrectSound() {

    playTone(523, 0.15, 0);

    playTone(659, 0.18, 0.13);

    playTone(784, 0.25, 0.26);

}

// ============================================
// INCORRECT ANSWER SOUND
// ============================================

function playIncorrectSound() {

    playTone(600, 0.30, 0, 0.45);

    playTone(400, 0.40, 0.25, 0.45);

}

// ============================================
// TIME'S UP SOUND
// ============================================

function playTimeoutSound() {

    playTone(700, 0.25, 0, 0.45);

    playTone(500, 0.25, 0.20, 0.45);

    playTone(350, 0.45, 0.40, 0.45);

}

// ============================================
// VIBRATION
// ============================================

function vibrateThreeSecondWarning() {

    if (
        "vibrate" in navigator &&
        typeof navigator.vibrate === "function"
    ) {

        navigator.vibrate(150);

    }

}


// =====================================
// CUSTOM FEEDBACK MODAL
// =====================================

function openFeedbackModal() {

    feedbackClosing = false;

    feedbackOverlay.classList.remove("closing");

    feedbackOverlay.classList.add("show");

}

function closeFeedbackModal() {

    if (feedbackClosing) return;

    if (!feedbackOverlay.classList.contains("show")) {
        return;
    }

    feedbackClosing = true;

    feedbackOverlay.classList.add("closing");

    feedbackOverlay.classList.remove("show");

    setTimeout(() => {

        feedbackOverlay.classList.remove("closing");

        feedbackClosing = false;

    }, 300);

}

// Clicking outside closes the modal.

feedbackOverlay.addEventListener("click", function(event) {

    if (event.target === feedbackOverlay) {

        closeFeedbackModal();

    }

});

// Escape key closes the modal.

document.addEventListener("keydown", function(event) {

    if (event.key === "Escape") {

        closeFeedbackModal();

    }

});

// Continue button.

modalContinue.addEventListener("click", function() {

    closeFeedbackModal();

    if (waitingForNext) {

        advanceQuestion();

    }

});

// =====================================
// INITIAL CHECK
// =====================================

if (!sessionId || !questions.length) {

    alert("Quiz session not found. Please start again.");

    window.location.href = "/name";

} else {

    document.getElementById("welcome").textContent =
        "Welcome, " + playerName;

    document.getElementById("category").textContent =
        "Category: " +
        (category === "ALL" ? "Random Challenge" : category);

    recoverProgress();

}
// =====================================
// DIFFICULTY
// =====================================

function updateDifficulty() {
    const difficulty =
        document.getElementById("difficulty");

    if (current < 3) {
        difficulty.textContent = "EASY";
        difficulty.style.color = "#4ade80";
    } else if (current < 7) {
        difficulty.textContent = "MEDIUM";
        difficulty.style.color = "#fbbf24";
    } else {
        difficulty.textContent = "HARD";
        difficulty.style.color = "#f87171";
    }
}
// =====================================
// RECOVER PROGRESS
// =====================================

async function recoverProgress() {

    try {

        const response = await fetch(
            "/api/progress?sessionId=" +
            encodeURIComponent(sessionId)
        );

        const data = await response.json();

        if (!response.ok) {

            throw new Error(
                data.error || "Could not recover quiz progress."
            );

        }

        // Quiz already completed.

        if (data.totalTimeMs !== undefined) {

            sessionStorage.setItem(
                "quizResult",
                JSON.stringify(data)
            );

            window.location.href = "/result";

            return;

        }

        current = data.currentQuestion;

        scoreElement.textContent = data.score;

        if (data.quizFinished) {

            await finishQuiz();

            return;

        }

        // Restore previous answer feedback.

        if (data.waitingForNext) {

            waitingForNext = true;

            answerLocked = true;

            showFeedback({

                correct: data.lastCorrect,

                timedOut: data.lastTimedOut,

                correctAnswer: data.lastCorrectAnswer,

                score: data.score

            });

            nextButton.textContent = "Continue";

            nextButton.disabled = false;

            return;

        }

        // Restore unanswered question.

        waitingForNext = false;

        answerLocked = false;

        remainingTimeMs = data.remainingTimeMs;

        loadQuestion();

    } catch (error) {

        console.error("Recovery error:", error);

        messageElement.textContent =
            error.message || "Could not recover quiz progress.";

    }

}

// =====================================
// LOAD QUESTION
// =====================================

function loadQuestion() {

    if (current >= questions.length) {

        finishQuiz();

        return;

    }

    clearInterval(timerInterval);

    answerLocked = false;

    selectedAnswer = -1;

    const q = questions[current];

    document.getElementById("progressText").textContent =
        "QUESTION " + (current + 1) +
        " OF " + questions.length;

    document.getElementById("progressBar").style.width =
        ((current + 1) / questions.length * 100) + "%";

    questionElement.textContent = q.question;

    // Replay question entrance animation.

    questionElement.style.animation = "none";

    void questionElement.offsetWidth;

    questionElement.style.animation = "";

    updateDifficulty();

    q.options.forEach((option, index) => {

        answerButtons[index].textContent = option;

        answerButtons[index].classList.remove("selected");

        answerButtons[index].disabled = false;

        // Replay answer entrance animation.

        answerButtons[index].style.animation = "none";

        void answerButtons[index].offsetWidth;

        answerButtons[index].style.animation = "";

    });

    nextButton.disabled = true;

    nextButton.textContent =
        current === questions.length - 1
            ? "Finish"
            : "Next";

    messageElement.textContent = "";

    startTimer();

}

// =====================================
// SELECT ANSWER
// =====================================

answerButtons.forEach((button, index) => {

    button.addEventListener("click", () => {

        if (answerLocked) return;

        selectedAnswer = index;

        answerButtons.forEach(btn =>
            btn.classList.remove("selected")
        );

        button.classList.add("selected");

        nextButton.disabled = false;

        // Unlock audio after user interaction.

        getAudioContext();

    });

});

// =====================================
// SERVER-CONTROLLED TIMER
// =====================================

function startTimer() {

    clearInterval(timerInterval);

    // Reset second tracking for each question.
    lastTimerSecond = null;

    const deadline = Date.now() + remainingTimeMs;

    function updateTimer() {

        remainingTimeMs = Math.max(
            0,
            deadline - Date.now()
        );

        const seconds = Math.ceil(
            remainingTimeMs / 1000
        );

        timerElement.textContent = seconds + "s";

        timerElement.classList.toggle(
            "warning",
            seconds <= 3
        );

        // Run sound and vibration only once per displayed second.
        if (seconds !== lastTimerSecond) {

            lastTimerSecond = seconds;

            if (remainingTimeMs > 0) {

                // Tick sound once per second.
                playTimerTickSound();

                // Vibrate at 3, 2 and 1 seconds.
                if (
                    seconds === 3 ||
                    seconds === 2 ||
                    seconds === 1
                ) {
                    vibrateThreeSecondWarning();
                }
            }
        }

        if (remainingTimeMs <= 0) {

            clearInterval(timerInterval);

            submitAnswer(-1);
        }
    }

    updateTimer();

    if (remainingTimeMs > 0) {

        timerInterval = setInterval(
            updateTimer,
            100
        );
    }
}

// =====================================
// NEXT BUTTON
// =====================================

nextButton.addEventListener("click", () => {

    if (waitingForNext) {

        advanceQuestion();

    } else if (
        selectedAnswer !== -1 &&
        !answerLocked
    ) {

        submitAnswer(selectedAnswer);

    }

});

// =====================================
// SUBMIT ANSWER
// =====================================

async function submitAnswer(answer) {

    if (answerLocked) return;

    answerLocked = true;

    clearInterval(timerInterval);

    nextButton.disabled = true;

    answerButtons.forEach(button => {
        button.disabled = true;
    });

    messageElement.textContent = "Checking answer...";

    try {

        const response = await fetch("/api/answer", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({

                sessionId: sessionId,

                questionIndex: current,

                answer: answer

            })

        });

        const data = await response.json();

        if (!response.ok) {

            throw new Error(
                data.error || "Could not check answer."
            );

        }

        scoreElement.textContent = data.score;

        showFeedback(data);

        waitingForNext = true;

        nextButton.disabled = false;

        if (data.quizFinished) {

            nextButton.textContent = "View Results";

        } else {

            nextButton.textContent = "Continue";

        }

        messageElement.textContent = "";

    } catch (error) {

        // Recover answer status from server.

        try {

            const response = await fetch(
                "/api/progress?sessionId=" +
                encodeURIComponent(sessionId)
            );

            const progress = await response.json();

            if (!response.ok) {

                throw new Error(
                    progress.error || "Could not recover progress."
                );

            }

            current = progress.currentQuestion;

            remainingTimeMs = progress.remainingTimeMs;

            scoreElement.textContent = progress.score;

            if (progress.quizFinished) {

                await finishQuiz();

                return;

            }

            if (progress.waitingForNext) {

                waitingForNext = true;

                answerLocked = true;

                showFeedback({

                    correct: progress.lastCorrect,

                    timedOut: progress.lastTimedOut,

                    correctAnswer: progress.lastCorrectAnswer,

                    score: progress.score

                });

                nextButton.textContent = "Continue";

                nextButton.disabled = false;

                return;

            }

            answerLocked = false;

            answerButtons.forEach(button => {
                button.disabled = false;
            });

            nextButton.disabled = selectedAnswer === -1;

            messageElement.textContent =
                "Your progress was recovered. Please try again.";

        } catch (recoveryError) {

            messageElement.textContent =
                recoveryError.message || error.message;

        }

    }

}

// =====================================
// ADVANCE QUESTION
// =====================================

async function advanceQuestion() {

    if (!waitingForNext) return;

    try {

        // Last question: submit quiz.

        if (current >= questions.length - 1) {

            await finishQuiz();

            return;

        }

        const response = await fetch("/api/next", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({

                sessionId: sessionId

            })

        });

        const data = await response.json();

        if (!response.ok) {

            throw new Error(
                data.error || "Unable to load next question."
            );

        }

        current = data.currentQuestion;

        remainingTimeMs = data.remainingTimeMs;

        waitingForNext = false;

        answerLocked = false;

        selectedAnswer = -1;

        loadQuestion();

    } catch (error) {

        console.error("Next question error:", error);

        messageElement.textContent =
            error.message || "Unable to load next question.";

    }

}

let disconnectToastTimeout = null;

const disconnectToast = document.getElementById("disconnectToast");

function showTopNotification(title, message, persistent = false) {

    clearTimeout(disconnectToastTimeout);

    disconnectToast.classList.remove("hide");
    disconnectToast.classList.remove("show");

    document.getElementById("disconnectToastTitle").textContent = title;

    document.getElementById("disconnectToastMessage").textContent = message;

    disconnectToast.classList.remove(
        "connection-lost",
        "connection-restored"
    );
    if (title === "Connection Restored") {
        disconnectToast.classList.add("connection-restored");
        disconnectToast.querySelector(".disconnect-toast-icon").textContent =
            "✓";
    } else {
        disconnectToast.classList.add("connection-lost");
        disconnectToast.querySelector(".disconnect-toast-icon").textContent =
            "!";
    }

    void disconnectToast.offsetWidth;

    disconnectToast.classList.add("show");

    if (persistent) {
        return;
    }

    disconnectToastTimeout = setTimeout(function() {

        disconnectToast.classList.remove("show");
        disconnectToast.classList.add("hide");

        setTimeout(function() {
            disconnectToast.classList.remove("hide");
        }, 350);

    }, 5000);
}

function showServerDisconnectNotification() {

    showTopNotification(
        "Connection Lost",
        "Unable to connect to the quiz server. Please check your connection.",
        true
    );

}

function hideServerDisconnectNotification() {

    clearTimeout(disconnectToastTimeout);

    disconnectToast.classList.remove("show");
    disconnectToast.classList.add("hide");

    setTimeout(function() {
        disconnectToast.classList.remove("hide");
    }, 350);

}

let connectionFailureCount = 0;
let connectionMonitorInterval = null;
let serverConnectionLost = false;

async function checkServerConnection() {

    try {

        const controller = new AbortController();

        const timeoutId = setTimeout(function() {
            controller.abort();
        }, 2500);

        try {

            const response = await fetch("/api/health", {
                method: "GET",
                cache: "no-store",
                signal: controller.signal
            });

            if (!response.ok) {
                throw new Error("Server unavailable");
            }

        } finally {
            clearTimeout(timeoutId);
        }

        connectionFailureCount = 0;

        if (serverConnectionLost) {

    serverConnectionLost = false;

    window.location.replace("/name?connectionRestored=1");

    return;
}

    } catch (error) {

        connectionFailureCount++;

        if (connectionFailureCount >= 2 && !serverConnectionLost) {

            serverConnectionLost = true;

            showServerDisconnectNotification();
        }
    }
}

function startConnectionMonitor() {

    if (connectionMonitorInterval !== null) {
        return;
    }

    checkServerConnection();

    connectionMonitorInterval = setInterval(
        checkServerConnection,
        3000
    );
}

// =====================================
// SHOW FEEDBACK
// =====================================

function showFeedback(data) {

    feedbackBox.className = "feedback-box";

    modalCorrectAnswer.style.display = "none";

    modalCorrectAnswer.textContent = "";

    if (data.timedOut) {

        feedbackBox.classList.add("feedback-timeout");

        feedbackIcon.textContent = "⏰";

        feedbackTitle.textContent = "Time's Up!";

        feedbackMessage.textContent =
            "You ran out of time for this question.";

        playTimeoutSound();

        if (data.correctAnswer) {

            modalCorrectAnswer.textContent =
                "Correct answer: " + data.correctAnswer;

            modalCorrectAnswer.style.display = "block";

        }

    } else if (data.correct) {

        feedbackBox.classList.add("feedback-correct");

        feedbackIcon.textContent = "✓";

        feedbackTitle.textContent = "Correct!";

        feedbackMessage.textContent =
            "Excellent! Your answer is correct.";

        playCorrectSound();

    } else {

        feedbackBox.classList.add("feedback-incorrect");

        feedbackIcon.textContent = "✕";

        feedbackTitle.textContent = "Incorrect!";

        feedbackMessage.textContent =
            "That's not the correct answer.";

        playIncorrectSound();

        if (data.correctAnswer) {

            modalCorrectAnswer.textContent =
                "Correct answer: " + data.correctAnswer;

            modalCorrectAnswer.style.display = "block";

        }

    }

    openFeedbackModal();

}

// =====================================
// FINISH QUIZ
// =====================================

async function finishQuiz() {

    if (submittingQuiz) return;

    submittingQuiz = true;

    clearInterval(timerInterval);

    closeFeedbackModal();

    questionElement.textContent =
        "Submitting your result...";

    answerButtons.forEach(button => {
        button.disabled = true;
    });

    nextButton.disabled = true;

    nextButton.textContent = "Submitting...";

    try {

        const response = await fetch("/api/submit", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({

                sessionId: sessionId

            })

        });

        const data = await response.json();

        if (!response.ok) {

            throw new Error(
                data.error || "Could not submit quiz."
            );

        }

        sessionStorage.setItem(
            "quizResult",
            JSON.stringify(data)
        );

        window.location.href = "/result";

    } catch (error) {

        submittingQuiz = false;

        questionElement.textContent =
            "Could not submit your result.";

        messageElement.textContent = error.message;

        nextButton.disabled = false;

        nextButton.textContent = "Try Again";

        nextButton.onclick = finishQuiz;

    }

}

startConnectionMonitor();
</script>

</body>
</html>

""".replace("<!-- DISCONNECT_TOAST_STYLES -->",
            DisconnectToastStyle.getCss());

}

}
