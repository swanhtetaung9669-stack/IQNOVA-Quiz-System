
package quiz;

import javax.swing.*;
import java.awt.*;

public class ResultFrame extends JFrame {

    // =========================================================
    // COLORS
    // =========================================================

    private final Color BACKGROUND = new Color(15, 23, 42);
    private final Color PANEL_COLOR = new Color(30, 41, 59);
    private final Color CARD_COLOR = new Color(15, 23, 42);
    private final Color PURPLE = new Color(99, 102, 241);
    private final Color PURPLE_LIGHT = new Color(129, 140, 248);
    private final Color WHITE = new Color(248, 250, 252);
    private final Color GRAY = new Color(148, 163, 184);

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public ResultFrame(
            int score,
            int totalQuestions,
            String category,
            int timeLimit,
            long totalTimeMs) {

        // Calculate percentage safely
        int percentage = totalQuestions > 0
                ? (score * 100) / totalQuestions
                : 0;

        String categoryName =
                "ALL".equalsIgnoreCase(category)
                        ? "Random Challenge"
                        : category;

        // Convert milliseconds to seconds
        String finishTime = String.format(
                "%.2f seconds",
                totalTimeMs / 1000.0
        );

        // =====================================================
        // FRAME
        // =====================================================

        setTitle("IQNOVA | Result");
        IQNOVABranding.applyWindowIcon(this);
        setSize(650, 620);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // =====================================================
        // MAIN PANEL
        // =====================================================

        JPanel mainPanel = new JPanel(new BorderLayout());

        mainPanel.setBackground(BACKGROUND);

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        25, 35, 30, 35
                )
        );

        // =====================================================
        // HEADER
        // =====================================================

        JPanel headerPanel = new JPanel(new BorderLayout());

        headerPanel.setOpaque(false);

        JLabel title = new JLabel("CHALLENGE COMPLETED");

        title.setFont(new Font("Inter", Font.BOLD, 26));
        title.setForeground(WHITE);

        JLabel subtitle = new JLabel(
                "Here is your final result"
        );

        subtitle.setFont(new Font("Inter", Font.PLAIN, 14));
        subtitle.setForeground(GRAY);

        JPanel titlePanel = new JPanel();

        titlePanel.setLayout(
                new BoxLayout(titlePanel, BoxLayout.Y_AXIS)
        );

        titlePanel.setOpaque(false);

        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        headerPanel.add(titlePanel, BorderLayout.WEST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // =====================================================
        // CENTER CONTENT
        // =====================================================

        JPanel centerPanel = new JPanel();

        centerPanel.setLayout(
                new BoxLayout(centerPanel, BoxLayout.Y_AXIS)
        );

        centerPanel.setOpaque(false);

        // =====================================================
        // SCORE CARD
        // =====================================================

        JPanel scoreCard = new JPanel();

        scoreCard.setLayout(
                new BoxLayout(scoreCard, BoxLayout.Y_AXIS)
        );

        scoreCard.setBackground(CARD_COLOR);

        scoreCard.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(55, 65, 90), 1
                        ),
                        BorderFactory.createEmptyBorder(
                                25, 30, 25, 30
                        )
                )
        );

        scoreCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        // SCORE LABEL

        JLabel scoreLabel = new JLabel("YOUR SCORE");

        scoreLabel.setFont(new Font("Inter", Font.BOLD, 14));
        scoreLabel.setForeground(PURPLE_LIGHT);
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // SCORE NUMBER

        JLabel lblScore = new JLabel(
                score + " / " + totalQuestions
        );

        lblScore.setFont(new Font("Inter", Font.BOLD, 48));
        lblScore.setForeground(WHITE);
        lblScore.setAlignmentX(Component.CENTER_ALIGNMENT);

        // RESULT MESSAGE

        JLabel message = new JLabel(getMessage(percentage));

        message.setFont(new Font("Inter", Font.BOLD, 18));
        message.setForeground(WHITE);
        message.setAlignmentX(Component.CENTER_ALIGNMENT);

        // PROGRESS BAR

        JProgressBar progressBar = new JProgressBar(0, 100);

        progressBar.setValue(percentage);

        progressBar.setMaximumSize(new Dimension(380, 12));
        progressBar.setPreferredSize(new Dimension(380, 12));

        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);

        progressBar.setForeground(PURPLE);
        progressBar.setBackground(new Color(55, 65, 81));

        progressBar.setBorderPainted(false);
        progressBar.setStringPainted(false);

        // ADD SCORE CARD COMPONENTS

        scoreCard.add(scoreLabel);
        scoreCard.add(Box.createVerticalStrut(8));

        scoreCard.add(lblScore);
        scoreCard.add(Box.createVerticalStrut(8));

        scoreCard.add(message);
        scoreCard.add(Box.createVerticalStrut(20));

        scoreCard.add(progressBar);

        centerPanel.add(Box.createVerticalStrut(20));
        centerPanel.add(scoreCard);

        // =====================================================
        // PERCENTAGE INFORMATION
        // =====================================================

        JLabel info = new JLabel(
                percentage + "% correct answers"
        );

        info.setFont(new Font("Inter", Font.PLAIN, 14));
        info.setForeground(GRAY);
        info.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(info);

        // =====================================================
        // QUIZ DETAILS CARD
        // =====================================================

        JPanel detailsCard = new JPanel(
                new GridLayout(3, 2, 15, 12)
        );

        detailsCard.setBackground(PANEL_COLOR);

        detailsCard.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(55, 65, 90), 1
                        ),
                        BorderFactory.createEmptyBorder(
                                15, 20, 15, 20
                        )
                )
        );

        detailsCard.setMaximumSize(
                new Dimension(520, 130)
        );

        detailsCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        addDetail(
                detailsCard,
                "CATEGORY",
                categoryName
        );

        addDetail(
                detailsCard,
                "FINISH TIME",
                finishTime
        );

        addDetail(
                detailsCard,
                "TIME LIMIT",
                timeLimit + " seconds / question"
        );

        addDetail(
                detailsCard,
                "QUESTIONS",
                String.valueOf(totalQuestions)
        );

        addDetail(
                detailsCard,
                "CORRECT",
                String.valueOf(score)
        );

        addDetail(
                detailsCard,
                "INCORRECT / SKIPPED",
                String.valueOf(totalQuestions - score)
        );

        centerPanel.add(Box.createVerticalStrut(18));
        centerPanel.add(detailsCard);

        // =====================================================
        // HOME BUTTON
        // =====================================================

        JButton home = new JButton("Back to Home");

        home.setFont(new Font("Inter", Font.BOLD, 16));

        home.setForeground(Color.WHITE);
        home.setBackground(PURPLE);

        home.setFocusPainted(false);
        home.setBorderPainted(false);

        home.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        home.setPreferredSize(new Dimension(180, 48));
        home.setMaximumSize(new Dimension(180, 48));

        home.setAlignmentX(Component.CENTER_ALIGNMENT);

        // HOVER EFFECT

        home.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseEntered(
                            java.awt.event.MouseEvent e) {

                        home.setBackground(PURPLE_LIGHT);
                    }

                    @Override
                    public void mouseExited(
                            java.awt.event.MouseEvent e) {

                        home.setBackground(PURPLE);
                    }
                }
        );

        centerPanel.add(Box.createVerticalStrut(20));
        centerPanel.add(home);

        // HOME BUTTON ACTION

        home.addActionListener(e -> {
            dispose();
            new OnlineQuiz();
        });

        // =====================================================
        // ADD CENTER PANEL
        // =====================================================

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);

        setVisible(true);
    }

    // =========================================================
    // ADD DETAIL TO DETAILS CARD
    // =========================================================

    private void addDetail(
            JPanel panel,
            String label,
            String value) {

        JPanel item = new JPanel();

        item.setLayout(
                new BoxLayout(item, BoxLayout.Y_AXIS)
        );

        item.setOpaque(false);

        JLabel lblTitle = new JLabel(label);

        lblTitle.setFont(new Font("Inter", Font.BOLD, 10));
        lblTitle.setForeground(GRAY);

        JLabel lblValue = new JLabel(value);

        lblValue.setFont(new Font("Inter", Font.BOLD, 13));
        lblValue.setForeground(WHITE);

        item.add(lblTitle);
        item.add(Box.createVerticalStrut(3));
        item.add(lblValue);

        panel.add(item);
    }

    // =========================================================
    // RESULT MESSAGE
    // =========================================================

    private String getMessage(int percentage) {

        if (percentage == 100) {
            return "Excellent! Perfect Score!";
        }

        if (percentage >= 80) {
            return "Amazing! Great Work!";
        }

        if (percentage >= 60) {
            return "Good Job! Keep It Up!";
        }

        if (percentage >= 40) {
            return "Not Bad! Keep Practicing!";
        }

        if (percentage > 0) {
            return "Keep Learning and Improving!";
        }

        return "Better Luck Next Time!";
    }
    
 // =========================================================
 // WEB RESULT PAGE
 // =========================================================


public static String getHtml() {

    return """

<!DOCTYPE html>
<html lang="en">

<head>

<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>IQNOVA | Quiz Result</title>

<style>

* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

body {
    min-height: 100vh;
    padding: 35px 16px;
    font-family: Inter, Arial, sans-serif;
    color: #f8fafc;
    background:
        radial-gradient(circle at 15% 15%, rgba(99,102,241,.17), transparent 35%),
        radial-gradient(circle at 85% 80%, rgba(139,92,246,.13), transparent 35%),
        #080f20;
    overflow-x: hidden;
}

.container {
    width: 100%;
    max-width: 680px;
    margin: auto;
}

/* HEADER */

.header {
    text-align: center;
    margin-bottom: 28px;
    opacity: 0;
    animation: fadeDown .7s ease forwards;
}

.header h1 {
    font-size: 30px;
    font-weight: 900;
    letter-spacing: 1px;
    background: linear-gradient(90deg, #a5b4fc, #c4b5fd, #818cf8);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
}

.header p {
    color: #94a3b8;
    font-size: 14px;
    margin-top: 9px;
}

/* SCORE CARD */

.score-card {
    position: relative;
    overflow: hidden;
    text-align: center;
    padding: 38px 22px;
    border-radius: 22px;
    border: 1px solid rgba(148,163,184,.2);
    background: linear-gradient(145deg, #1e293b, #111c32);
    box-shadow: 0 20px 55px rgba(0,0,0,.3);
    opacity: 0;
    animation: cardEnter .8s ease .2s forwards;
    transition: border-color .4s, box-shadow .4s;
}

.score-card::before {
    content: "";
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 4px;
    background: linear-gradient(90deg, #6366f1, #a78bfa, #38bdf8);
}

.score-icon {
    font-size: 48px;
    margin-bottom: 15px;
    animation: iconPop .8s ease .7s both;
}

.score-label {
    color: #a5b4fc;
    font-size: 13px;
    font-weight: bold;
    letter-spacing: 2px;
}

.score {
    font-size: 58px;
    font-weight: 900;
    margin: 12px 0;
    color: #f8fafc;
    text-shadow: 0 0 25px rgba(129,140,248,.2);
}

.message {
    font-size: 18px;
    font-weight: bold;
    margin-bottom: 28px;
    color: #c4b5fd;
    animation: messageEnter .6s ease both;
}

.progress {
    width: 100%;
    max-width: 400px;
    height: 13px;
    margin: auto;
    overflow: hidden;
    border-radius: 20px;
    background: #334155;
}

.progress-bar {
    width: 0%;
    height: 100%;
    border-radius: 20px;
    background: linear-gradient(90deg, #6366f1, #a78bfa);
    transition: width 1.4s cubic-bezier(.2,.8,.2,1);
}

.percentage {
    margin-top: 15px;
    color: #94a3b8;
    font-size: 14px;
}

/* SCORE TIERS */

.score-perfect {
    border-color: rgba(251,191,36,.7);
    box-shadow: 0 20px 55px rgba(251,191,36,.12);
}

.score-excellent {
    border-color: rgba(74,222,128,.6);
    box-shadow: 0 20px 55px rgba(74,222,128,.10);
}

.score-good {
    border-color: rgba(96,165,250,.6);
    box-shadow: 0 20px 55px rgba(96,165,250,.10);
}

.score-average {
    border-color: rgba(251,191,36,.5);
}

.score-low {
    border-color: rgba(251,146,60,.5);
}

/* DETAILS */

.details {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 14px;
    margin-top: 20px;
}

.detail-item {
    padding: 19px 16px;
    min-width: 0;
    border-radius: 15px;
    border: 1px solid rgba(148,163,184,.13);
    background: rgba(30,41,59,.85);
    opacity: 0;
    animation: cardEnter .6s ease forwards;
    transition: transform .25s, border-color .25s;
}

.detail-item:hover {
    transform: translateY(-4px);
    border-color: rgba(129,140,248,.5);
}

.detail-item:nth-child(1) { animation-delay: .45s; }
.detail-item:nth-child(2) { animation-delay: .52s; }
.detail-item:nth-child(3) { animation-delay: .59s; }
.detail-item:nth-child(4) { animation-delay: .66s; }
.detail-item:nth-child(5) { animation-delay: .73s; }
.detail-item:nth-child(6) { animation-delay: .80s; }

.detail-label {
    color: #94a3b8;
    font-size: 11px;
    font-weight: bold;
    letter-spacing: 1px;
    margin-bottom: 9px;
}

.detail-value {
    color: #f8fafc;
    font-size: 15px;
    font-weight: bold;
    overflow-wrap: anywhere;
}

/* BUTTONS */

.buttons {
    display: flex;
    flex-direction: column;
    gap: 12px;
    margin-top: 25px;
    opacity: 0;
    animation: fadeUp .7s ease 1s forwards;
}

button {
    width: 100%;
    padding: 16px;
    border: none;
    border-radius: 12px;
    background: linear-gradient(100deg, #6366f1, #8b5cf6);
    color: white;
    font-size: 15px;
    font-weight: bold;
    cursor: pointer;
    transition: transform .2s, filter .2s, box-shadow .2s;
}

button:hover {
    transform: translateY(-3px);
    filter: brightness(1.12);
    box-shadow: 0 8px 25px rgba(99,102,241,.25);
}

button:active {
    transform: scale(.98);
}

.secondary {
    background: #263449;
    border: 1px solid #475569;
}

.secondary:hover {
    background: #334155;
}

/* =====================================
   CONNECTION NOTIFICATION
===================================== */

.connection-toast {
    position: fixed;
    top: 20px;
    left: 50%;
    transform: translateX(-50%) translateY(-120px);

    width: min(450px, calc(100% - 30px));
    padding: 16px 20px;

    display: flex;
    align-items: center;
    gap: 14px;

    background: #1e1b2e;
    border: 1px solid #ef4444;
    border-left: 5px solid #ef4444;
    border-radius: 12px;

    box-shadow: 0 10px 35px rgba(0, 0, 0, 0.35);

    opacity: 0;
    visibility: hidden;
    z-index: 99999;

    transition:
        transform 0.35s ease,
        opacity 0.35s ease,
        visibility 0.35s ease;
}

.connection-toast.show {
    transform: translateX(-50%) translateY(0);
    opacity: 1;
    visibility: visible;
}

.connection-toast.hide {
    transform: translateX(-50%) translateY(-120px);
    opacity: 0;
    visibility: hidden;
}

.connection-toast-icon {
    width: 35px;
    height: 35px;
    min-width: 35px;

    display: flex;
    align-items: center;
    justify-content: center;

    border-radius: 50%;
    background: rgba(248, 113, 113, 0.15);

    color: #f87171;
    font-size: 20px;
    font-weight: bold;
}

.connection-toast-title {
    color: #f87171;
    font-size: 15px;
    font-weight: bold;
    margin-bottom: 4px;
}

.connection-toast-message {
    color: #d1d5db;
    font-size: 13px;
    line-height: 1.5;
}

/* CONNECTION LOST - RED */

.connection-toast.connection-lost {
    border-color: #ef4444;
    border-left-color: #ef4444;
}

.connection-toast.connection-lost .connection-toast-icon {
    background: rgba(248, 113, 113, 0.15);
    color: #f87171;
}

.connection-toast.connection-lost .connection-toast-title {
    color: #f87171;
}

/* CONNECTION RESTORED - GREEN */

.connection-toast.connection-restored {
    border-color: #22c55e;
    border-left-color: #22c55e;
}

.connection-toast.connection-restored .connection-toast-icon {
    background: rgba(34, 197, 94, 0.15);
    color: #4ade80;
}

.connection-toast.connection-restored .connection-toast-title {
    color: #4ade80;
}

/* ERROR */

.error {
    text-align: center;
    padding: 35px 20px;
    border-radius: 18px;
    background: #1e293b;
    border: 1px solid #475569;
    animation: cardEnter .5s ease;
}

.error h2 {
    color: #f87171;
    margin-bottom: 12px;
}

.error p {
    color: #cbd5e1;
    margin-bottom: 20px;
}

/* ANIMATIONS */

@keyframes fadeDown {
    from {
        opacity: 0;
        transform: translateY(-25px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

@keyframes fadeUp {
    from {
        opacity: 0;
        transform: translateY(25px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

@keyframes cardEnter {
    from {
        opacity: 0;
        transform: translateY(35px) scale(.97);
    }
    to {
        opacity: 1;
        transform: translateY(0) scale(1);
    }
}

@keyframes iconPop {
    0% {
        opacity: 0;
        transform: scale(.4) rotate(-20deg);
    }
    70% {
        transform: scale(1.15) rotate(8deg);
    }
    100% {
        opacity: 1;
        transform: scale(1) rotate(0);
    }
}

@keyframes messageEnter {
    from {
        opacity: 0;
        transform: translateY(10px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

/* MOBILE */

@media (max-width: 450px) {

    body {
        padding: 25px 13px;
    }

    .header h1 {
        font-size: 24px;
    }

    .score-card {
        padding: 32px 16px;
    }

    .score {
        font-size: 48px;
    }

    .message {
        font-size: 16px;
    }

    .details {
        gap: 10px;
    }

    .detail-item {
        padding: 15px 12px;
    }

    .detail-value {
        font-size: 13px;
    }

}

@media (prefers-reduced-motion: reduce) {

    *,
    *::before,
    *::after {
        animation-duration: .01ms !important;
        animation-iteration-count: 1 !important;
        transition-duration: .01ms !important;
    }

}

<!-- DISCONNECT_TOAST_STYLES -->
</style>

</head>

<body>
<div class="disconnect-toast connection-lost" id="connectionToast">
    <div class="disconnect-toast-icon">!</div>

    <div>
        <div class="disconnect-toast-title" id="connectionToastTitle">
            Connection Lost
        </div>

        <div class="disconnect-toast-message" id="connectionToastMessage"></div>
    </div>
</div>
<div class="container" id="resultPage">

    <div class="header">
        <h1>CHALLENGE COMPLETED</h1>
        <p>Your performance summary</p>
    </div>

    <div class="score-card" id="scoreCard">

        <div class="score-icon" id="scoreIcon">🏆</div>

        <div class="score-label">YOUR FINAL SCORE</div>

        <div class="score" id="score">0 / 0</div>

        <div class="message" id="message">
            Loading result...
        </div>

        <div class="progress">
            <div class="progress-bar" id="progressBar"></div>
        </div>

        <div class="percentage" id="percentage">
            0% correct answers
        </div>

    </div>

    <div class="details">

        <div class="detail-item">
            <div class="detail-label">CATEGORY</div>
            <div class="detail-value" id="category">-</div>
        </div>

        <div class="detail-item">
            <div class="detail-label">FINISH TIME</div>
            <div class="detail-value" id="finishTime">-</div>
        </div>

        <div class="detail-item">
            <div class="detail-label">TIME LIMIT</div>
            <div class="detail-value" id="timeLimit">-</div>
        </div>

        <div class="detail-item">
            <div class="detail-label">QUESTIONS</div>
            <div class="detail-value" id="totalQuestions">-</div>
        </div>

        <div class="detail-item">
            <div class="detail-label">CORRECT</div>
            <div class="detail-value" id="correct">-</div>
        </div>

        <div class="detail-item">
            <div class="detail-label">INCORRECT / SKIPPED</div>
            <div class="detail-value" id="incorrect">-</div>
        </div>

    </div>

    <div class="buttons">

        <button onclick="goHome()">
            Back to Home
        </button>

        <button class="secondary" onclick="goLeaderboard()">
            View Leaderboard
        </button>

    </div>

</div>

<script>


let connectionFailureCount = 0;
let connectionMonitorInterval = null;
let serverConnectionLost = false;
let connectionCheckInProgress = false;
let connectionToastTimeout = null;

const connectionToast =
    document.getElementById("connectionToast");
// ============================================
// AUDIO CONTEXT
// ============================================

let audioContext = null;

function getAudioContext() {

    try {

        if (!audioContext) {

            const AudioContextClass =
                window.AudioContext ||
                window.webkitAudioContext;

            if (!AudioContextClass) return null;

            audioContext = new AudioContextClass();

        }

        return audioContext;

    } catch (error) {

        console.log("Audio unavailable.");

        return null;

    }

}


// ============================================
// PLAY TONE
// ============================================

function playTone(
    frequency,
    duration,
    delay = 0,
    volume = 0.30,
    type = "sine"
) {

    const context = getAudioContext();

    if (!context) return;

    function createSound() {

        try {

            const oscillator =
                context.createOscillator();

            const gain =
                context.createGain();

            const startTime =
                context.currentTime + delay;

            oscillator.type = type;

            oscillator.frequency.setValueAtTime(
                frequency,
                startTime
            );

            gain.gain.setValueAtTime(
                0.001,
                startTime
            );

            gain.gain.exponentialRampToValueAtTime(
                volume,
                startTime + 0.025
            );

            gain.gain.exponentialRampToValueAtTime(
                0.001,
                startTime + duration
            );

            oscillator.connect(gain);

            gain.connect(context.destination);

            oscillator.start(startTime);

            oscillator.stop(
                startTime + duration + 0.04
            );

        } catch (error) {

            console.log("Result sound unavailable.");

        }

    }

    if (context.state === "suspended") {

        context.resume()
            .then(createSound)
            .catch(function() {});

    } else {

        createSound();

    }

}


// ============================================
// SCORE SOUNDS
// ============================================

function playPerfectSound() {

    playTone(523, 0.20, 0, 0.35);
    playTone(659, 0.20, 0.16, 0.35);
    playTone(784, 0.25, 0.32, 0.40);
    playTone(1047, 0.50, 0.52, 0.40);

}

function playExcellentSound() {

    playTone(523, 0.20, 0, 0.35);
    playTone(659, 0.25, 0.17, 0.35);
    playTone(784, 0.35, 0.34, 0.35);

}

function playGoodSound() {

    playTone(440, 0.22, 0, 0.30);
    playTone(554, 0.25, 0.18, 0.30);
    playTone(659, 0.30, 0.36, 0.30);

}

function playAverageSound() {

    playTone(440, 0.25, 0, 0.30);
    playTone(523, 0.35, 0.23, 0.30);

}

function playEncouragementSound() {

    playTone(392, 0.30, 0, 0.25);
    playTone(440, 0.35, 0.28, 0.25);

}


// ============================================
// ANIMATE SCORE AND PLAY SOUND
// ============================================

function animateScore(score, total) {

    const percentage = total > 0
        ? Math.round((score / total) * 100)
        : 0;

    let tier = "";
    let message = "";
    let soundFunction = null;
    let color = "#fb923c";
    let icon = "📚";

    if (percentage === 100) {

        tier = "score-perfect";
        message = "PERFECT SCORE!";
        soundFunction = playPerfectSound;
        color = "#fbbf24";
        icon = "🏆";

    } else if (percentage >= 80) {

        tier = "score-excellent";
        message = "EXCELLENT WORK!";
        soundFunction = playExcellentSound;
        color = "#4ade80";
        icon = "🌟";

    } else if (percentage >= 60) {

        tier = "score-good";
        message = "GOOD JOB!";
        soundFunction = playGoodSound;
        color = "#60a5fa";
        icon = "🎯";

    } else if (percentage >= 40) {

        tier = "score-average";
        message = "KEEP IMPROVING!";
        soundFunction = playAverageSound;
        color = "#fbbf24";
        icon = "💪";

    } else {

        tier = "score-low";
        message = "KEEP PRACTICING!";
        soundFunction = playEncouragementSound;
        color = "#fb923c";
        icon = "📚";

    }

    // Apply score tier.

    const scoreCard =
        document.getElementById("scoreCard");

    scoreCard.classList.add(tier);

    // Update result message and icon.

    document.getElementById("scoreIcon").textContent =
        icon;

    const messageElement =
        document.getElementById("message");

    messageElement.textContent = message;

    messageElement.style.color = color;

    document.getElementById("percentage").textContent =
        percentage + "% correct answers";

    // Animate progress bar.

    const progressBar =
        document.getElementById("progressBar");

    progressBar.style.background =
        "linear-gradient(90deg, " + color + ", #a78bfa)";

    setTimeout(function() {

        progressBar.style.width =
            percentage + "%";

    }, 500);

    // Animate score number.

    const scoreElement =
        document.getElementById("score");

    const animationDuration = 1200;

    const startTime = performance.now();

    function updateScore(now) {

        const progress = Math.min(
            (now - startTime) / animationDuration,
            1
        );

        const eased =
            1 - Math.pow(1 - progress, 3);

        const currentScore =
            Math.floor(score * eased);

        scoreElement.textContent =
            currentScore + " / " + total;

        if (progress < 1) {

            requestAnimationFrame(updateScore);

        } else {

            scoreElement.textContent =
                score + " / " + total;

        }

    }

    requestAnimationFrame(updateScore);

    // Play matching score sound once.

    if (soundFunction) {

        soundFunction();

    }

}

function showConnectionNotification(title, message, persistent = false) {

    clearTimeout(connectionToastTimeout);

    connectionToast.classList.remove("hide");
    connectionToast.classList.remove("show");

    document.getElementById("connectionToastTitle").textContent = title;

    document.getElementById("connectionToastMessage").textContent = message;
    connectionToast.querySelector(".disconnect-toast-icon").textContent =
        title === "Connection Restored" ? "✓" : "!";

    connectionToast.classList.remove(
        "connection-lost",
        "connection-restored"
    );

    if (title === "Connection Lost") {
        connectionToast.classList.add("connection-lost");
    } else if (title === "Connection Restored") {
        connectionToast.classList.add("connection-restored");
    }

    void connectionToast.offsetWidth;

    connectionToast.classList.add("show");

    // Keep the notification visible until reconnection.
    if (persistent) {
        return;
    }

    // Automatically hide after 5 seconds.
    connectionToastTimeout = setTimeout(function() {

        connectionToast.classList.remove("show");
        connectionToast.classList.add("hide");

        setTimeout(function() {
            connectionToast.classList.remove("hide");
        }, 350);

    }, 5000);
}

async function checkServerConnection() {

    if (connectionCheckInProgress) {
        return;
    }

    connectionCheckInProgress = true;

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

        // Server has reconnected.
        if (serverConnectionLost) {

            serverConnectionLost = false;

            showConnectionNotification(
                "Connection Restored",
                "You are connected to the quiz server again."
            );
        }

    } catch (error) {

        connectionFailureCount++;

        // Wait for 2 failed checks before showing the notification.
        if (connectionFailureCount >= 2 && !serverConnectionLost) {

            serverConnectionLost = true;

            showConnectionNotification(
                "Connection Lost",
                "Unable to connect to the quiz server. Please check your connection.",
                true
            );
        }

    } finally {
        connectionCheckInProgress = false;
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

// ============================================
// LOAD RESULT
// ============================================

const resultText =
    sessionStorage.getItem("quizResult");

if (!resultText) {

    document.getElementById("resultPage").innerHTML =

        '<div class="error">' +
        '<h2>Result Not Found</h2>' +
        '<p>Please complete a quiz first.</p>' +
        '<button onclick="goHome()">Back to Home</button>' +
        '</div>';

} else {

    try {

        const result = JSON.parse(resultText);

        const score = Math.max(
            0,
            Number(result.score) || 0
        );

        const total = Math.max(
            0,
            Number(result.totalQuestions) || 0
        );

        const incorrect =
            Math.max(0, total - score);

        const category =
            result.category === "ALL"
                ? "Random Challenge"
                : result.category || "-";

        const finishTime =
            (Number(result.totalTimeMs || 0) / 1000)
                .toFixed(2) + " seconds";

        // Initial score display.

        document.getElementById("score").textContent =
            "0 / " + total;

        document.getElementById("category").textContent =
            category;

        document.getElementById("finishTime").textContent =
            finishTime;

        document.getElementById("timeLimit").textContent =
            (result.timeLimit || 30) +
            " seconds / question";

        document.getElementById("totalQuestions").textContent =
            total;

        document.getElementById("correct").textContent =
            score;

        document.getElementById("incorrect").textContent =
            incorrect;

        // Start score animation and sound.

        animateScore(score, total);

    } catch (error) {

        console.log("Unable to load result:", error);

        document.getElementById("resultPage").innerHTML =

            '<div class="error">' +
            '<h2>Unable to Load Result</h2>' +
            '<p>Please try again.</p>' +
            '<button onclick="goHome()">Back to Home</button>' +
            '</div>';

    }

}


// ============================================
// NAVIGATION
// ============================================

function goHome() {

    sessionStorage.removeItem("quizResult");
    sessionStorage.removeItem("quizQuestions");
    sessionStorage.removeItem("quizSessionId");
    sessionStorage.removeItem("playerName");
    sessionStorage.removeItem("quizCategory");

    window.location.href = "/";

}

function goLeaderboard() {

    window.location.href = "/leaderboard";

}
startConnectionMonitor();
</script>

</body>
</html>

""".replace("<!-- DISCONNECT_TOAST_STYLES -->",
            DisconnectToastStyle.getCss());

}

}
