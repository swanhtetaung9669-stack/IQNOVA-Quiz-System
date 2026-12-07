package quiz;

import javax.swing.*;
import java.awt.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import java.util.List;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OnlineQuiz extends JFrame {

    // Colors
    private final Color BACKGROUND = new Color(15, 23, 42);
    private final Color CARD = new Color(15, 23, 42);
    private final Color BUTTON = new Color(8, 145, 178);
    private final Color BUTTON_HOVER = new Color(14, 116, 144);
    private final Color TEXT = new Color(248, 250, 252);
    private final Color SECONDARY_TEXT =
            new Color(148, 163, 184);

    // RMI SERVER SETTINGS
    public static final String SERVER_IP = "localhost";
    public static final int RMI_PORT = 1099;

    public static QuizService service;

    // SERVER MONITOR
    private javax.swing.Timer serverMonitor;
    private boolean disconnected = false;
    private boolean checkingServer = false;

    public OnlineQuiz() {

        // CONNECT TO RMI SERVER
        try {

            Registry registry =
                    LocateRegistry.getRegistry(
                            SERVER_IP,
                            RMI_PORT
                    );

            service =
                    (QuizService) registry.lookup(
                            "QuizService"
                    );


        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    null,
                    "Cannot connect to Quiz Server.\n\n"
                    + "Server: "
                    + SERVER_IP
                    + ":"
                    + RMI_PORT,
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // FRAME
        setTitle("IQNOVA");
        IQNOVABranding.applyWindowIcon(this);

        setSize(600, 500);

        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        setLocationRelativeTo(null);

        setResizable(false);

        // MAIN BACKGROUND
        JPanel mainPanel = new JPanel(
                new BorderLayout()
        );

        mainPanel.setBackground(BACKGROUND);

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        35, 50, 35, 50
                )
        );

        // HEADER
        JPanel headerPanel = new JPanel();

        headerPanel.setLayout(
                new BoxLayout(
                        headerPanel,
                        BoxLayout.Y_AXIS
                )
        );

        headerPanel.setBackground(BACKGROUND);

        // Small label
        JLabel smallTitle = new JLabel(
                "WELCOME TO IQNOVA"
        );

        smallTitle.setFont(
                new Font(
                        "Inter",
                        Font.BOLD,
                        14
                )
        );

        smallTitle.setForeground(SECONDARY_TEXT);

        smallTitle.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        // Main title
        JLabel title = new JLabel(
                "IQNOVA"
        );

        title.setFont(
                new Font(
                        "Inter",
                        Font.BOLD,
                        34
                )
        );

        title.setForeground(TEXT);

        title.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        // Subtitle
        JLabel subtitle = new JLabel(
                "Test your knowledge! Challenge yourself! Have fun!"
        );

        subtitle.setFont(
                new Font(
                        "Inter",
                        Font.PLAIN,
                        14
                )
        );

        subtitle.setForeground(SECONDARY_TEXT);

        subtitle.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        headerPanel.add(smallTitle);

        headerPanel.add(
                Box.createVerticalStrut(8)
        );

        headerPanel.add(title);

        headerPanel.add(
                Box.createVerticalStrut(8)
        );

        headerPanel.add(subtitle);

        mainPanel.add(
                headerPanel,
                BorderLayout.NORTH
        );

        // CENTER CARD
        JPanel cardPanel = new JPanel();

        cardPanel.setLayout(
                new BoxLayout(
                        cardPanel,
                        BoxLayout.Y_AXIS
                )
        );

        cardPanel.setBackground(CARD);

        cardPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        35, 45, 35, 45
                )
        );

        // START QUIZ BUTTON
        JButton startBtn = createButton(
                "Start Quiz"
        );

        cardPanel.add(startBtn);

        cardPanel.add(
                Box.createVerticalStrut(15)
        );

        // LEADERBOARD BUTTON
        JButton leaderBtn = createButton(
                "Leaderboard"
        );

        cardPanel.add(leaderBtn);

        cardPanel.add(
                Box.createVerticalStrut(15)
        );

        // EXIT BUTTON
        JButton exitBtn = createButton(
                "Exit"
        );

        cardPanel.add(exitBtn);

        mainPanel.add(
                cardPanel,
                BorderLayout.CENTER
        );

        // FOOTER
        JLabel footer = new JLabel(
                "IQNOVA"
        );

        footer.setFont(
                new Font(
                        "Inter",
                        Font.PLAIN,
                        12
                )
        );

        footer.setForeground(SECONDARY_TEXT);

        footer.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        footer.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 0, 0, 0
                )
        );

        mainPanel.add(
                footer,
                BorderLayout.SOUTH
        );

        // ADD MAIN PANEL
        add(mainPanel);

        // START QUIZ
        startBtn.addActionListener(e -> {

            dispose();

            new NameFrame();

        });

        // LEADERBOARD
        leaderBtn.addActionListener(e -> {

            dispose();

            new LeaderboardFrame();

        });

        // EXIT
        exitBtn.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to exit?",
                    "Exit Quiz",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (choice == JOptionPane.YES_OPTION) {

                stopServerMonitor();

                System.exit(0);

            }

        });

        // SHOW FRAME
        setVisible(true);

        // START SERVER CONNECTION MONITOR
        startServerMonitor();
    }

    // ==========================================
    // SERVER CONNECTION MONITOR
    // ==========================================

    private void startServerMonitor() {

        serverMonitor = new javax.swing.Timer(
                3000,
                e -> checkServerConnection()
        );

        serverMonitor.start();
    }

    private void checkServerConnection() {

        if (disconnected || checkingServer) {
            return;
        }

        checkingServer = true;

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground()
                    throws Exception {

                if (service == null) {
                    return false;
                }

                return service.ping();
            }

            @Override
            protected void done() {

                checkingServer = false;

                try {

                    if (!get()) {
                        shutdownClient();
                    }

                } catch (Exception e) {

                    shutdownClient();

                }
            }

        }.execute();
    }

    // ==========================================
    // CLOSE CLIENT WHEN SERVER STOPS
    // ==========================================

    private void shutdownClient() {

        if (disconnected) {
            return;
        }

        disconnected = true;

        stopServerMonitor();

        JOptionPane.showMessageDialog(
                null,
                "The IQNOVA quiz server has been stopped.\n\n"
                + "IQNOVA will now close.",
                "IQNOVA | Server Disconnected",
                JOptionPane.WARNING_MESSAGE
        );

        System.exit(0);
    }

    private void stopServerMonitor() {

        if (serverMonitor != null) {
            serverMonitor.stop();
        }
    }

    // ==========================================
    // CREATE COOL BUTTON
    // ==========================================

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setPreferredSize(
                new Dimension(300, 55)
        );

        button.setMaximumSize(
                new Dimension(300, 55)
        );

        button.setMinimumSize(
                new Dimension(300, 55)
        );

        button.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        button.setFont(
                new Font(
                        "Inter",
                        Font.BOLD,
                        16
                )
        );

        button.setForeground(TEXT);

        button.setBackground(BUTTON);

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        button.setOpaque(true);

        button.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );

        // Hover effect
        button.addMouseListener(
                new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(
                    java.awt.event.MouseEvent e
            ) {

                button.setBackground(
                        BUTTON_HOVER
                );

            }

            @Override
            public void mouseExited(
                    java.awt.event.MouseEvent e
            ) {

                button.setBackground(
                        BUTTON
                );

            }
        });

        return button;
    }


    // ==========================================
    // WEB HOME PAGE
    // ==========================================



public static String getHtml() {

    return """

<!DOCTYPE html>
<html lang="en">

<head>

<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>IQNOVA</title>

<style>

* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

body {
    min-height: 100vh;
    font-family: Inter, Arial, sans-serif;
    background: #0b1120;
    color: #f8fafc;
    display: flex;
    flex-direction: column;
    overflow-x: hidden;
    position: relative;
}

/* =====================================
   TOP CONNECTION NOTIFICATION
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

    border: 1px solid #22c55e;
    border-left: 5px solid #22c55e;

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

    background: rgba(34,197,94,0.15);
    color: #4ade80;

    font-size: 20px;
    font-weight: bold;
}

.disconnect-toast-title {

    color: #4ade80;

    font-size: 15px;
    font-weight: bold;

    margin-bottom: 5px;
}

.disconnect-toast-message {

    color: #cbd5e1;

    font-size: 13px;
    line-height: 1.6;
}

/* RED - CONNECTION LOST */

.disconnect-toast.connection-lost {
    border-color: #ef4444;
    border-left-color: #ef4444;
}

.disconnect-toast.connection-lost .disconnect-toast-icon {
    background: rgba(248,113,113,0.15);
    color: #f87171;
}

.disconnect-toast.connection-lost .disconnect-toast-title {
    color: #f87171;
}

/* GREEN - CONNECTION RESTORED */

.disconnect-toast.connection-restored {
    border-color: #22c55e;
    border-left-color: #22c55e;
}

.disconnect-toast.connection-restored .disconnect-toast-icon {
    background: rgba(34,197,94,0.15);
    color: #4ade80;
}

.disconnect-toast.connection-restored .disconnect-toast-title {
    color: #4ade80;
}

/* NOTIFICATION ANIMATIONS */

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

/* =====================================
   ANIMATED BACKGROUND
===================================== */

.background-glow {

    position: fixed;

    width: 350px;
    height: 350px;

    border-radius: 50%;

    filter: blur(100px);
    opacity: 0.18;

    pointer-events: none;
    z-index: 0;

    animation: floatGlow 8s ease-in-out infinite alternate;
}

.glow-one {
    background: #6366f1;
    top: -120px;
    left: -100px;
}

.glow-two {

    background: #9333ea;

    bottom: -130px;
    right: -100px;

    animation-delay: 2s;
}

@keyframes floatGlow {

    from {
        transform: translate(0, 0) scale(1);
    }

    to {
        transform: translate(45px, 35px) scale(1.2);
    }

}

/* =====================================
   MAIN CONTENT
===================================== */

header {

    text-align: center;

    padding: 48px 20px 28px;

    position: relative;
    z-index: 1;

    animation: fadeDown 0.9s ease both;
}

header::before {
    content: "";
    position: absolute;
    top: 12px;
    left: 50%;
    width: min(520px, 92vw);
    height: 210px;
    transform: translateX(-50%);
    background: radial-gradient(
        ellipse,
        rgba(8, 145, 178, 0.15),
        rgba(99, 102, 241, 0.08) 48%,
        transparent 74%
    );
    filter: blur(12px);
    pointer-events: none;
    z-index: -1;
}

header::after {
    content: "";
    position: absolute;
    bottom: 0;
    left: 50%;
    width: min(460px, 78vw);
    height: 1px;
    transform: translateX(-50%);
    background: linear-gradient(
        90deg,
        transparent,
        rgba(34, 211, 238, 0.42),
        rgba(129, 140, 248, 0.48),
        transparent
    );
}

.iqnova-brand {
    width: 58px;
    height: 58px;
    display: grid;
    place-items: center;
    margin: 0 auto 15px;

    border: 1px solid rgba(18, 217, 232, 0.28);
    border-radius: 18px;

    background: #08031F;

    box-shadow:
        0 8px 26px rgba(0, 0, 0, 0.25),
        0 0 24px rgba(18, 217, 232, 0.12),
        inset 0 1px 0 rgba(255, 255, 255, 0.08);
}

.iqnova-brand img {
    display: block;
    width: 42px;
    height: 42px;
    object-fit: contain;
}

h1 {

    font-size: clamp(42px, 8vw, 64px);

    font-weight: 900;
    letter-spacing: 0.04em;

    margin-bottom: 10px;
    color: transparent;
    background: linear-gradient(105deg, #f8fafc 10%, #67e8f9 52%, #a5b4fc 92%);
    background-clip: text;
    -webkit-background-clip: text;
    text-shadow: 0 8px 34px rgba(8, 145, 178, 0.12);
}

.highlight {

    background: linear-gradient(
        120deg,
        #818cf8,
        #c084fc,
        #67e8f9
    );

    background-clip: text;
    -webkit-background-clip: text;

    color: transparent;
}

.subtitle {

    color: #94a3b8;

    font-size: 16px;
    line-height: 1.7;

    animation: fadeIn 1.2s ease both;
    animation-delay: 0.3s;
}

.language-toggle {
    display: inline-flex;
    width: auto;
    min-height: 34px;
    margin-top: 20px;
    padding: 3px;
    gap: 3px;
    background: rgba(15, 23, 42, 0.94);
    border: 1px solid rgba(129, 140, 248, 0.55);
    border-radius: 10px;
    box-shadow:
        0 0 18px rgba(99, 102, 241, 0.2),
        inset 0 1px 0 rgba(255, 255, 255, 0.06);
}

.language-option {
    width: 38px;
    min-height: 26px;
    padding: 3px 8px;
    background: transparent;
    border: 1px solid transparent;
    border-radius: 7px;
    color: #a5b4fc;
    font: 700 12px Inter, Arial, sans-serif;
    line-height: 18px;
    transition:
        background 0.18s ease,
        border-color 0.18s ease,
        color 0.18s ease,
        box-shadow 0.18s ease;
}

#languageToggle .language-option {
    font-family: Inter, Arial, sans-serif !important;
}

.language-option:hover {
    filter: none;
    transform: none;
    box-shadow: none;
    background: rgba(99, 102, 241, 0.16);
    border-color: rgba(129, 140, 248, 0.25);
    color: #e0e7ff;
}

.language-option.active,
.language-option.active:hover {
    background: linear-gradient(120deg, #6366f1, #7c3aed);
    border-color: rgba(199, 210, 254, 0.38);
    color: #fff;
    box-shadow: 0 3px 10px rgba(99, 102, 241, 0.38);
}

.language-option:focus-visible {
    outline: 2px solid #67e8f9;
    outline-offset: 2px;
}

/* =====================================
   MAIN CONTAINER
===================================== */

main {

    width: 100%;
    max-width: 520px;

    margin: auto;
    padding: 30px 22px;

    display: flex;
    flex-direction: column;
    gap: 18px;

    position: relative;
    z-index: 1;
}

/* =====================================
   MAIN QUIZ CARD
===================================== */

.card {

    position: relative;
    overflow: hidden;

    background: rgba(30, 41, 59, 0.88);

    border: 1px solid rgba(129, 140, 248, 0.25);

    border-radius: 24px;

    padding: 40px 28px;

    text-align: center;

    box-shadow:
        0 20px 60px rgba(0,0,0,0.3),
        0 0 35px rgba(99,102,241,0.08);

    animation: cardEnter 0.9s cubic-bezier(
        0.16, 1, 0.3, 1
    ) both;

    animation-delay: 0.2s;
}

.card::before {

    content: "";

    position: absolute;

    top: 0;
    left: 20%;

    width: 60%;
    height: 2px;

    background: linear-gradient(
        90deg,
        transparent,
        #818cf8,
        #c084fc,
        transparent
    );
}

.icon {

    width: 85px;
    height: 85px;

    margin: 0 auto 22px;

    display: flex;
    align-items: center;
    justify-content: center;

    font-size: 80px;

    animation: iconFloat 3s ease-in-out infinite;
}

.card h2 {

    font-size: 25px;

    margin-bottom: 12px;
}

.card p {

    color: #94a3b8;

    font-size: 14px;
    line-height: 1.8;

    margin-bottom: 28px;
}

/* =====================================
   BUTTONS
===================================== */

button {

    width: 100%;
    min-height: 55px;

    padding: 15px 20px;

    border: none;
    border-radius: 12px;

    background: linear-gradient(
        120deg,
        #0891b2,
        #6366f1
    );

    color: white;

    font-size: 16px;
    font-weight: bold;

    cursor: pointer;

    transition:
        transform 0.25s ease,
        box-shadow 0.25s ease,
        filter 0.25s ease;
}

button:hover {

    transform: translateY(-3px);

    box-shadow: 0 10px 25px rgba(99,102,241,0.3);

    filter: brightness(1.12);
}

button:active {
    transform: scale(0.97);
}

.single-btn {
    margin-bottom: 12px;
}

.multiplayer-btn {

    background: linear-gradient(
        120deg,
        #0891b2,
        #2563eb
    );
}

.multiplayer-btn:hover {
    box-shadow: 0 10px 25px rgba(37,99,235,0.3);
}

/* =====================================
   LEADERBOARD BUTTON
===================================== */

.leaderboard-btn {

    background: rgba(30,41,59,0.9);

    border: 1px solid #475569;

    animation: cardEnter 0.9s ease both;
    animation-delay: 0.45s;
}

.leaderboard-btn:hover {

    background: #334155;

    box-shadow: 0 10px 25px rgba(0,0,0,0.2);
}

/* =====================================
   FEATURES
===================================== */

.features {

    display: grid;

    grid-template-columns: repeat(3, 1fr);

    gap: 12px;

    animation: cardEnter 0.9s ease both;
    animation-delay: 0.6s;
}

.feature {

    background: rgba(30,41,59,0.85);

    border: 1px solid #334155;

    border-radius: 15px;

    padding: 20px 8px;

    text-align: center;

    transition:
        transform 0.25s ease,
        border-color 0.25s ease;
}

.feature:hover {

    transform: translateY(-5px);

    border-color: #818cf8;
}

.feature-icon {

    font-size: 25px;

    margin-bottom: 10px;
}

.feature span {

    display: block;

    color: #cbd5e1;

    font-size: 12px;
}

/* =====================================
   FOOTER
===================================== */

footer {

    text-align: center;

    padding: 25px 15px;

    color: #64748b;

    font-size: 12px;

    position: relative;
    z-index: 1;

    animation: fadeIn 1.2s ease both;
    animation-delay: 0.8s;
}

/* =====================================
   ANIMATIONS
===================================== */

@keyframes fadeDown {

    from {
        opacity: 0;
        transform: translateY(-30px);
    }

    to {
        opacity: 1;
        transform: translateY(0);
    }

}

@keyframes fadeIn {

    from {
        opacity: 0;
    }

    to {
        opacity: 1;
    }

}

@keyframes cardEnter {

    from {
        opacity: 0;
        transform: translateY(45px) scale(0.96);
    }

    to {
        opacity: 1;
        transform: translateY(0) scale(1);
    }

}

@keyframes iconFloat {

    0%, 100% {
        transform: translateY(0);
    }

    50% {
        transform: translateY(-7px);
    }

}

/* =====================================
   MOBILE
===================================== */

@media (max-width: 480px) {

    header {
        padding: 38px 18px 22px;
    }

    h1 {
        font-size: 39px;
    }

    .subtitle {
        font-size: 14px;
    }

    main {
        padding: 20px 16px;
    }

    .card {
        padding: 32px 20px;
    }

    .card h2 {
        font-size: 22px;
    }

    .features {
        gap: 8px;
    }

    .feature {
        padding: 15px 5px;
    }

    .feature span {
        font-size: 11px;
    }

}

/* =====================================
   ACCESSIBILITY
===================================== */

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

<!-- TOP CONNECTION NOTIFICATION -->

<div class="disconnect-toast" id="disconnectToast">

    <div class="disconnect-toast-icon">!</div>

    <div>

        <div class="disconnect-toast-title"
             id="disconnectToastTitle">
            Connection Lost
        </div>

        <div class="disconnect-toast-message"
             id="disconnectToastMessage"></div>

    </div>

</div>

<div class="background-glow glow-one"></div>

<div class="background-glow glow-two"></div>

<header>

    <div class="iqnova-brand">
        <img src="/assets/images/iqnova-logo.jpg" alt="IQNOVA logo">
    </div>

    <h1>
        IQNOVA
    </h1>

    <p class="subtitle">
        Test your knowledge! Challenge yourself! Have fun!
    </p>

    <div id="languageToggle" class="language-toggle" role="group"
         aria-label="Language">
        <button class="language-option" data-language="en" type="button">EN</button>
        <button class="language-option" data-language="my" type="button">MM</button>
    </div>

</header>

<main>

    <section class="card">

        <div class="icon">🎯</div>

        <h2>Ready for the Challenge?</h2>

        <p>
            Explore different categories, answer exciting
            questions, and see how well you perform!
        </p>

        <button
            class="single-btn"
            onclick="startQuiz()">

            🎮 &nbsp; Single Player

        </button>

        <button
            class="multiplayer-btn"
            onclick="location.href='/multiplayer'">

            👥 &nbsp; Multiplayer

        </button>

    </section>

    <button
        class="leaderboard-btn"
        onclick="openLeaderboard()">

        🏆 &nbsp; View Leaderboard

    </button>

    <section class="features">

        <div class="feature">
            <div class="feature-icon">🧠</div>
            <span>Test Knowledge</span>
        </div>

        <div class="feature">
            <div class="feature-icon">⏱️</div>
            <span>Beat the Timer</span>
        </div>

        <div class="feature">
            <div class="feature-icon">🏆</div>
            <span>Earn Your Rank</span>
        </div>

    </section>

</main>

<footer>
    IQNOVA · Think Beyond. Play Smarter.
</footer>

<script>

// =====================================
// ELEMENTS
// =====================================

let disconnectToastTimeout = null;

const disconnectToast =
    document.getElementById("disconnectToast");

// =====================================
// TOP NOTIFICATION
// =====================================

function showTopNotification(title, message, persistent = false) {

    clearTimeout(disconnectToastTimeout);

    disconnectToast.classList.remove("hide");
    disconnectToast.classList.remove("show");

    document.getElementById("disconnectToastTitle").textContent =
        title;

    document.getElementById("disconnectToastMessage").textContent =
        message;

    disconnectToast.querySelector(".disconnect-toast-icon").textContent =
        title === "Connection Restored" ? "✓" : "!";

    // Reset notification color.

    disconnectToast.classList.remove(
        "connection-lost",
        "connection-restored"
    );

    // Select notification color.

    if (title === "Connection Lost") {

        disconnectToast.classList.add("connection-lost");

    } else if (title === "Connection Restored") {

        disconnectToast.classList.add("connection-restored");

    }

    // Restart entrance animation.

    void disconnectToast.offsetWidth;

    disconnectToast.classList.add("show");

    // Persistent notification.

    if (persistent) {
        return;
    }

    // Hide after 5 seconds.

    disconnectToastTimeout = setTimeout(function() {

        disconnectToast.classList.remove("show");

        disconnectToast.classList.add("hide");

        setTimeout(function() {

            disconnectToast.classList.remove("hide");

        }, 350);

    }, 5000);

}

// =====================================
// CONNECTION NOTIFICATIONS
// =====================================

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

// =====================================
// SERVER CONNECTION MONITOR
// =====================================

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

        // Server reconnected.

        if (serverConnectionLost) {

            serverConnectionLost = false;

            showTopNotification(

                "Connection Restored",

                "You are connected to the quiz server again."

            );

        }

    } catch (error) {

        connectionFailureCount++;

        // Wait for two failed checks.

        if (
            connectionFailureCount >= 2 &&
            !serverConnectionLost
        ) {

            serverConnectionLost = true;

            showServerDisconnectNotification();

        }

    }

}

// =====================================
// START CONNECTION MONITOR
// =====================================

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
// NAVIGATION
// =====================================

function startQuiz() {

    window.location.href = "/name";

}

function openLeaderboard() {

    window.location.href = "/leaderboard";

}

// =====================================
// INITIALIZE
// =====================================

startConnectionMonitor();

</script>

</body>

</html>

""".replace("<!-- DISCONNECT_TOAST_STYLES -->",
            DisconnectToastStyle.getCss());

}



    
    // ==========================================
    // MAIN
    // ==========================================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> {

                    new OnlineQuiz();

                }
        );
    }
}
