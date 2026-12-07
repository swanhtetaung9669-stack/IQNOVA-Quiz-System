
package quiz;

public class MultiplayerQuizFrame {

    public static String getHtml() {

        return """

<!DOCTYPE html>
<html lang="en">

<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>IQNOVA | Multiplayer Quiz</title>

<style>

* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

:root {
    --bg: #080d1b;
    --card: rgba(23, 33, 58, 0.94);
    --purple: #a78bfa;
    --blue: #60a5fa;
    --muted: #94a3b8;
    --text: #f8fafc;
}

body {
    min-height: 100vh;
    background:
        radial-gradient(circle at 10% 10%, rgba(124,58,237,0.19), transparent 35%),
        radial-gradient(circle at 90% 85%, rgba(37,99,235,0.16), transparent 35%),
        var(--bg);
    color: var(--text);
    font-family: Arial, sans-serif;
    padding: 20px;
    overflow-x: hidden;
}

/* =====================================
   BACKGROUND GLOW
===================================== */

.background-glow {
    position: fixed;
    width: 350px;
    height: 350px;
    border-radius: 50%;
    filter: blur(110px);
    opacity: 0.15;
    pointer-events: none;
    z-index: 0;
    animation: glowFloat 10s ease-in-out infinite alternate;
}

.glow-one {
    background: #7c3aed;
    top: -150px;
    left: -120px;
}

.glow-two {
    background: #2563eb;
    bottom: -150px;
    right: -120px;
    animation-delay: 2s;
}

@keyframes glowFloat {
    from {
        transform: translate(0, 0);
    }

    to {
        transform: translate(40px, 35px);
    }
}

/* =====================================
   MAIN CONTAINER
===================================== */

.container {
    max-width: 800px;
    margin: 35px auto;
    position: relative;
    z-index: 1;
}

/* =====================================
   HEADER
===================================== */

.header {
    text-align: center;
    margin-bottom: 30px;
    animation: headerEnter 0.7s ease both;
}

.header-icon {
    width: 65px;
    height: 65px;
    margin: 0 auto 15px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 60px;
    animation: iconFloat 3s ease-in-out infinite;
}

.header h1 {
    background: linear-gradient(90deg, #c4b5fd, #60a5fa);
    background-clip: text;
    -webkit-background-clip: text;
    color: transparent;
    font-size: clamp(26px, 5vw, 34px);
    margin-bottom: 9px;
    letter-spacing: -0.5px;
}

.header p {
    color: var(--muted);
    font-size: 14px;
    line-height: 1.6;
}

@keyframes headerEnter {
    from {
        opacity: 0;
        transform: translateY(-25px);
    }

    to {
        opacity: 1;
        transform: translateY(0);
    }
}

@keyframes iconFloat {
    0%, 100% {
        transform: translateY(0);
    }

    50% {
        transform: translateY(-6px);
    }
}

/* =====================================
   QUIZ CARD
===================================== */

.card {
    position: relative;
    overflow: hidden;
    background: var(--card);
    border: 1px solid rgba(148,163,184,0.16);
    border-radius: 22px;
    padding: 28px;
    box-shadow: 0 20px 60px rgba(0,0,0,0.3);
    backdrop-filter: blur(15px);

    opacity: 0;
    animation: cardEnter 0.7s ease 0.15s forwards;

    transition:
        border-color 0.3s ease,
        box-shadow 0.3s ease;
}

.card::before {
    content: "";
    position: absolute;
    top: 0;
    left: 0;
    height: 3px;
    width: 100%;
    background: linear-gradient(90deg, #8b5cf6, #3b82f6);
}

.card:hover {
    border-color: rgba(167,139,250,0.3);
    box-shadow: 0 25px 65px rgba(0,0,0,0.38);
}

@keyframes cardEnter {
    from {
        opacity: 0;
        transform: translateY(30px) scale(0.97);
    }

    to {
        opacity: 1;
        transform: translateY(0) scale(1);
    }
}

/* =====================================
   TOP INFORMATION
===================================== */

.top-info {
    display: flex;
    justify-content: space-between;
    gap: 12px;
    margin-bottom: 23px;
}

.info {
    background: rgba(8,13,27,0.8);
    border: 1px solid rgba(148,163,184,0.12);
    padding: 12px 17px;
    border-radius: 11px;
    color: #c4b5fd;
    font-weight: bold;
    font-size: 13px;
    transition: 0.25s ease;
}

.info:hover {
    border-color: rgba(167,139,250,0.4);
    transform: translateY(-2px);
}

/* =====================================
   PROGRESS BAR
===================================== */

.progress-track {
    width: 100%;
    height: 9px;
    background: #0f172a;
    border-radius: 20px;
    overflow: hidden;
    margin-bottom: 25px;
    border: 1px solid rgba(148,163,184,0.1);
}

.progress-bar {
    height: 100%;
    width: 0%;
    background: linear-gradient(90deg, #8b5cf6, #3b82f6);
    border-radius: 20px;
    transition: width 0.45s ease;
    box-shadow: 0 0 12px rgba(139,92,246,0.45);
}

/* =====================================
   TIMER
===================================== */

.timer-area {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 23px;
    color: var(--muted);
    font-size: 14px;
}

.timer {
    min-width: 48px;
    height: 48px;
    display: flex;
    justify-content: center;
    align-items: center;
    border-radius: 14px;
    background: rgba(22,163,74,0.12);
    border: 1px solid rgba(74,222,128,0.25);
    color: #4ade80;
    font-size: 23px;
    font-weight: bold;
    transition: 0.25s ease;
}

.timer.warning {
    background: rgba(220,38,38,0.14);
    border-color: rgba(248,113,113,0.5);
    color: #f87171;
    animation: timerPulse 0.65s ease infinite alternate;
}

@keyframes timerPulse {
    from {
        transform: scale(1);
    }

    to {
        transform: scale(1.08);
    }
}

/* =====================================
   QUESTION
===================================== */

.question {
    font-size: 22px;
    line-height: 1.55;
    margin-bottom: 25px;
    color: #f1f5f9;
    animation: questionEnter 0.45s ease both;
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

/* =====================================
   OPTIONS
===================================== */

.options {
    display: flex;
    flex-direction: column;
    gap: 13px;
}

.option {
    width: 100%;
    padding: 16px 18px;
    background: rgba(8,13,27,0.8);
    border: 1px solid #334155;
    color: #e2e8f0;
    border-radius: 12px;
    text-align: left;
    font-size: 15px;
    cursor: pointer;

    opacity: 0;
    animation: optionEnter 0.4s ease forwards;

    transition:
        background 0.25s ease,
        border-color 0.25s ease,
        transform 0.25s ease,
        box-shadow 0.25s ease;
}

.option:hover:not(:disabled) {
    border-color: #a78bfa;
    background: rgba(76,29,149,0.35);
    transform: translateX(4px);
    box-shadow: 0 5px 18px rgba(124,58,237,0.12);
}

.option.selected {
    background: linear-gradient(
        110deg,
        rgba(124,58,237,0.38),
        rgba(37,99,235,0.2)
    );
    border-color: #a78bfa;
    box-shadow: 0 0 0 2px rgba(167,139,250,0.12);
    color: white;
}

.option:disabled {
    cursor: not-allowed;
    opacity: 0.7;
}

@keyframes optionEnter {
    from {
        opacity: 0;
        transform: translateX(-15px);
    }

    to {
        opacity: 1;
        transform: translateX(0);
    }
}

/* =====================================
   SUBMIT BUTTON
===================================== */

.submit-btn {
    width: 100%;
    margin-top: 24px;
    padding: 16px;
    background: linear-gradient(110deg, #7c3aed, #9333ea, #2563eb);
    background-size: 200% 100%;
    color: white;
    border: none;
    border-radius: 12px;
    font-size: 16px;
    font-weight: bold;
    cursor: pointer;
    box-shadow: 0 8px 22px rgba(124,58,237,0.22);

    transition:
        transform 0.25s ease,
        filter 0.25s ease,
        box-shadow 0.25s ease,
        background-position 0.4s ease;
}

.submit-btn:hover:not(:disabled) {
    transform: translateY(-3px);
    filter: brightness(1.1);
    background-position: 100% 0;
    box-shadow: 0 12px 28px rgba(124,58,237,0.35);
}

.submit-btn:active:not(:disabled) {
    transform: scale(0.98);
}

.submit-btn:disabled {
    opacity: 0.45;
    cursor: not-allowed;
    box-shadow: none;
}

/* =====================================
   QUIZ MESSAGE
===================================== */

.message {
    text-align: center;
    color: #94a3b8;
    line-height: 1.6;
    margin-top: 16px;
    font-size: 13px;
}

.hidden {
    display: none !important;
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

/* =====================================
   ANSWER / ALERT MODAL
===================================== */

.modal-overlay {
    position: fixed;
    inset: 0;
    background: rgba(2,6,23,0.82);
    backdrop-filter: blur(6px);

    display: flex;
    justify-content: center;
    align-items: center;
    padding: 20px;

    z-index: 9999;
    opacity: 0;
    visibility: hidden;
    pointer-events: none;

    transition:
        opacity 0.25s ease,
        visibility 0.25s ease;
}

.modal-overlay.show {
    opacity: 1;
    visibility: visible;
    pointer-events: auto;
}

.modal-box {
    width: 100%;
    max-width: 390px;
    background: linear-gradient(145deg, #1e293b, #17213a);
    border: 1px solid rgba(167,139,250,0.28);
    border-radius: 21px;
    padding: 30px 25px;
    text-align: center;

    box-shadow: 0 25px 70px rgba(0,0,0,0.55);

    transform: translateY(30px) scale(0.92);
    opacity: 0;

    transition:
        transform 0.3s cubic-bezier(0.2,0.8,0.2,1),
        opacity 0.25s ease;
}

.modal-overlay.show .modal-box {
    transform: translateY(0) scale(1);
    opacity: 1;
}

/* MODAL EXIT ANIMATION */

.modal-overlay.closing {
    opacity: 0;
    visibility: visible;
    pointer-events: none;
}

.modal-overlay.closing .modal-box {
    transform: translateY(20px) scale(0.95);
    opacity: 0;
}

.modal-icon {
    width: 75px;
    height: 75px;
    border-radius: 50%;
    display: flex;
    justify-content: center;
    align-items: center;
    margin: 0 auto 18px;
    font-size: 36px;
    font-weight: bold;
}

.modal-title {
    font-size: 24px;
    margin-bottom: 12px;
}

.modal-message {
    color: #cbd5e1;
    line-height: 1.6;
    margin-bottom: 10px;
    font-size: 14px;
}

.modal-detail {
    color: #94a3b8;
    font-size: 14px;
    line-height: 1.5;
    margin-top: 8px;
}

.modal-continue {
    width: 100%;
    margin-top: 23px;
    padding: 14px;
    border: none;
    border-radius: 11px;
    background: linear-gradient(110deg, #7c3aed, #9333ea);
    color: white;
    font-size: 16px;
    font-weight: bold;
    cursor: pointer;

    transition:
        transform 0.2s ease,
        filter 0.2s ease;
}

.modal-continue:hover {
    filter: brightness(1.15);
    transform: translateY(-2px);
}

.modal-box.correct .modal-icon {
    background: rgba(74,222,128,0.15);
    color: #4ade80;
}

.modal-box.correct .modal-title {
    color: #4ade80;
}

.modal-box.incorrect .modal-icon {
    background: rgba(248,113,113,0.15);
    color: #f87171;
}

.modal-box.incorrect .modal-title {
    color: #f87171;
}

.modal-box.timeout .modal-icon {
    background: rgba(251,191,36,0.15);
    color: #fbbf24;
}

.modal-box.timeout .modal-title {
    color: #fbbf24;
}

/* =====================================
   MOBILE
===================================== */

@media(max-width: 600px) {

    body {
        padding: 12px;
    }

    .container {
        margin-top: 18px;
    }

    .header {
        margin-bottom: 24px;
    }

    .header h1 {
        font-size: 26px;
    }

    .header-icon {
        width: 58px;
        height: 58px;
        font-size: 27px;
    }

    .card {
        padding: 19px;
        border-radius: 17px;
    }

    .top-info {
        flex-direction: column;
        gap: 9px;
    }

    .info {
        text-align: center;
        padding: 11px;
    }

    .question {
        font-size: 19px;
    }

    .option {
        padding: 15px;
        font-size: 14px;
    }

    .timer {
        width: 44px;
        height: 44px;
        font-size: 21px;
    }

    .disconnect-toast {
        top: 12px;
        padding: 13px;
    }

    .modal-box {
        padding: 25px 19px;
    }
}

/* =====================================
   REDUCE MOTION
===================================== */

@media(prefers-reduced-motion: reduce) {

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

<div class="background-glow glow-one"></div>
<div class="background-glow glow-two"></div>

<div class="container">

    <div class="header">

        <div class="header-icon">🎯</div>

        <h1>Multiplayer Quiz</h1>

        <p>Compete with your friends and prove your knowledge!</p>

    </div>

    <div class="card" id="quizArea">

        <div class="top-info">

            <div class="info" id="questionNumber">
                Question 1 / 10
            </div>

            <div class="info" id="playerDisplay">
                Player
            </div>

        </div>

        <div class="progress-track">

            <div class="progress-bar" id="progressBar"></div>

        </div>

        <div class="timer-area">

            <span>Time remaining</span>

            <span class="timer" id="timer">10</span>

        </div>

        <h2 class="question" id="questionText">
            Loading question...
        </h2>

        <div class="options" id="options"></div>

        <button
            class="submit-btn"
            id="submitBtn"
            onclick="submitAnswer()"
            disabled
        >
            Submit Answer
        </button>

        <div class="message" id="quizMessage"></div>

    </div>

</div>

<!-- TOP NOTIFICATION -->

<div class="disconnect-toast connection-lost" id="disconnectToast">

    <div class="disconnect-toast-icon">
        !
    </div>

    <div>

        <div class="disconnect-toast-title" id="disconnectToastTitle">
            Player Disconnected
        </div>

        <div
            class="disconnect-toast-message"
            id="disconnectToastMessage"
        ></div>

    </div>

</div>

<!-- SERVER CONNECTION NOTIFICATION -->

<div class="disconnect-toast connection-lost" id="connectionToast">

    <div class="disconnect-toast-icon" id="connectionToastIcon">
        !
    </div>

    <div>

        <div class="disconnect-toast-title" id="connectionToastTitle">
            Connection Lost
        </div>

        <div
            class="disconnect-toast-message"
            id="connectionToastMessage"
        ></div>

    </div>

</div>

<!-- CUSTOM ANSWER / ALERT MODAL -->

<div class="modal-overlay" id="messageOverlay">

    <div class="modal-box" id="messageBox">

        <div class="modal-icon" id="modalIcon"></div>

        <h2 class="modal-title" id="modalTitle"></h2>

        <p class="modal-message" id="modalMessage"></p>

        <p class="modal-detail" id="modalDetail"></p>

        <button
            class="modal-continue"
            id="modalContinue"
            onclick="continueAfterAnswer()"
        >
            Continue
        </button>

    </div>

</div>

<script>

// ============================================
// SESSION
// ============================================

const groupId =
    sessionStorage.getItem("mpGroupId");

const playerToken =
    sessionStorage.getItem("mpPlayerToken");

const playerName =
    sessionStorage.getItem("mpPlayerName");

let questions = [];

try {
    questions = JSON.parse(
        sessionStorage.getItem("mpQuestions") || "[]"
    );
} catch (error) {
    questions = [];
}

const TIME_LIMIT = 30;

let currentQuestion = 0;
let selectedAnswer = -1;

let timerInterval = null;
let multiplayerHeartbeatTimer = null;
let disconnectPollingTimer = null;
let disconnectToastTimeout = null;
let groupClosedRedirectTimeout = null;

let questionStartTime = 0;
let timeLeft = TIME_LIMIT;

let submitting = false;
let quizFinished = false;
let initializing = true;

let pendingContinueAction = null;
let modalClosing = false;

const knownDisconnectedPlayers = new Set();

// ============================================
// ELEMENTS
// ============================================

const quizArea =
    document.getElementById("quizArea");

const submitButton =
    document.getElementById("submitBtn");

const quizMessage =
    document.getElementById("quizMessage");

const messageOverlay =
    document.getElementById("messageOverlay");

const messageBox =
    document.getElementById("messageBox");

const disconnectToast =
    document.getElementById("disconnectToast");

const connectionToast =
    document.getElementById("connectionToast");

const modalContinue =
    document.getElementById("modalContinue");

document.getElementById("playerDisplay").textContent =
    playerName || "Player";

// ============================================
// CHECK SESSION
// ============================================

if (!groupId || !playerToken || !playerName) {
    window.location.href = "/multiplayer";
}

// ============================================
// HTML ESCAPE
// ============================================

function escapeHtml(value) {

    return String(value ?? "").replace(/[&<>"']/g, function(char) {

        const entities = {
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#39;"
        };

        return entities[char];

    });

}

// ============================================
// SOUND EFFECTS
// ============================================

let audioContext = null;

function getAudioContext() {

    try {

        if (!audioContext) {

            const AudioContextClass =
                window.AudioContext ||
                window.webkitAudioContext;

            if (!AudioContextClass) {
                return null;
            }

            audioContext = new AudioContextClass();

        }

        return audioContext;

    } catch (error) {

        console.log("Audio is unavailable.");
        return null;

    }

}

// Unlock audio after the player's first interaction.

function unlockAudio() {

    const context = getAudioContext();

    if (context && context.state === "suspended") {

        context.resume().catch(function() {});

    }

}

document.addEventListener(
    "pointerdown",
    unlockAudio,
    { once: true }
);

document.addEventListener(
    "keydown",
    unlockAudio,
    { once: true }
);

// ============================================
// PLAY TONE
// ============================================

function playTone(
    frequency,
    duration,
    delay = 0,
    volume = 0.30
) {

    const context = getAudioContext();

    if (!context) return;

    function createSound() {

        try {

            const oscillator = context.createOscillator();
            const gain = context.createGain();

            const startTime = context.currentTime + delay;

            oscillator.type = "sine";

            oscillator.frequency.setValueAtTime(
                frequency,
                startTime
            );

            gain.gain.setValueAtTime(0.001, startTime);

            gain.gain.exponentialRampToValueAtTime(
                volume,
                startTime + 0.02
            );

            gain.gain.exponentialRampToValueAtTime(
                0.001,
                startTime + duration
            );

            oscillator.connect(gain);
            gain.connect(context.destination);

            oscillator.start(startTime);
            oscillator.stop(startTime + duration + 0.03);

        } catch (error) {

            console.log("Unable to play sound:", error);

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


// ============================================
// TOP NOTIFICATION - PLAYER DISCONNECTED
// ============================================

function showTopNotification(title, message, persistent = false) {

    clearTimeout(disconnectToastTimeout);

    disconnectToast.classList.remove("hide");
    disconnectToast.classList.remove("show");

    document.getElementById("disconnectToastTitle").textContent = title;
    document.getElementById("disconnectToastMessage").textContent = message;

    disconnectToast.classList.remove("connection-restored");
    disconnectToast.classList.add("connection-lost");
    disconnectToast.querySelector(".disconnect-toast-icon").textContent =
        title === "Connection Restored" ? "✓" : "!";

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

// ============================================
// PLAYER DISCONNECT NOTIFICATION
// ============================================

function showDisconnectNotification(name) {

    showTopNotification(
        "Player Disconnected",
        name + " has disconnected. Their result will remain in the ranking."
    );

}

// ============================================
// CONNECTION NOTIFICATION
// ============================================

let connectionToastTimeout = null;

function showServerDisconnectNotification() {

    clearTimeout(connectionToastTimeout);

    connectionToast.classList.remove("show", "hide");

    document.getElementById("connectionToastTitle").textContent =
        "Connection Lost";

    document.getElementById("connectionToastMessage").textContent =
        "Unable to connect to the quiz server. Please check your connection.";

    connectionToast.classList.remove("connection-restored");
    connectionToast.classList.add("connection-lost");
    document.getElementById("connectionToastIcon").textContent = "!";

    void connectionToast.offsetWidth;

    connectionToast.classList.add("show");

}

function hideServerDisconnectNotification() {

    clearTimeout(connectionToastTimeout);

    connectionToast.classList.remove("show");
    connectionToast.classList.add("hide");

    connectionToastTimeout = setTimeout(function() {

        connectionToast.classList.remove("hide");

    }, 350);

}

// ============================================
// SERVER CONNECTION MONITOR
// ============================================

let connectionFailureCount = 0;

let connectionMonitorInterval = null;

let serverConnectionLost = false;

let connectionCheckInProgress = false;

async function checkServerConnection() {

    if (connectionCheckInProgress || quizFinished) {
        return;
    }

    connectionCheckInProgress = true;

    let timeoutId = null;

    try {

        const controller = new AbortController();

        timeoutId = setTimeout(function() {
            controller.abort();
        }, 2500);

        const response = await fetch("/api/health", {

            method: "GET",

            cache: "no-store",

            signal: controller.signal

        });

        if (!response.ok) {
            throw new Error("Server unavailable");
        }

        connectionFailureCount = 0;

        // Server has reconnected.
        if (serverConnectionLost) {

            serverConnectionLost = false;

            // Save reconnection information for MultiplayerFrame.
            sessionStorage.setItem(
                "mpServerConnectionLost",
                "1"
            );

            hideServerDisconnectNotification();

        }

    } catch (error) {

        connectionFailureCount++;

        // Wait for two failed checks.
        if (
            connectionFailureCount >= 2 &&
            !serverConnectionLost
        ) {

            serverConnectionLost = true;

            // Show the connection-lost notification.
// The restored flag will be saved after reconnection.
showServerDisconnectNotification();

        }

    } finally {

        if (timeoutId !== null) {
            clearTimeout(timeoutId);
        }

        connectionCheckInProgress = false;

    }

}

// ============================================
// START CONNECTION MONITOR
// ============================================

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
// SHOW ANSWER / ALERT MODAL
// ============================================

function showAnswerMessage(
    type,
    title,
    message,
    detail,
    onContinue,
    buttonText = "Continue"
) {

    if (modalClosing) return;

    const icon =
        document.getElementById("modalIcon");

    messageBox.className = "modal-box " + type;

    if (type === "correct") {

        icon.textContent = "✓";

    } else if (type === "incorrect") {

        icon.textContent = "✕";

    } else {

        icon.textContent = "!";

    }

    document.getElementById("modalTitle").textContent =
        title;

    document.getElementById("modalMessage").textContent =
        message;

    document.getElementById("modalDetail").textContent =
        detail || "";

    modalContinue.textContent = buttonText;

    pendingContinueAction = onContinue;

    messageOverlay.classList.remove("closing");

    messageOverlay.classList.add("show");

}

// ============================================
// CUSTOM ALERT
// ============================================

function showCustomAlert(title, message, onClose) {

    showAnswerMessage(
        "timeout",
        title,
        message,
        "",
        onClose,
        "OK"
    );

}

// ============================================
// CLOSE MODAL WITH OUTRO ANIMATION
// ============================================

function closeAnswerModal(callback) {

    if (modalClosing) return;

    modalClosing = true;

    messageOverlay.classList.remove("show");
    messageOverlay.classList.add("closing");

    setTimeout(function() {

        messageOverlay.classList.remove("closing");

        modalClosing = false;

        if (typeof callback === "function") {
            callback();
        }

    }, 270);

}

// ============================================
// CONTINUE AFTER ANSWER
// ============================================

function continueAfterAnswer() {

    if (quizFinished || modalClosing) return;

    const action = pendingContinueAction;

    pendingContinueAction = null;

    closeAnswerModal(function() {

        modalContinue.textContent = "Continue";

        if (typeof action === "function") {
            action();
        }

    });

}

// Clicking outside the modal also continues.

messageOverlay.addEventListener("click", function(event) {

    if (event.target === messageOverlay) {

        continueAfterAnswer();

    }

});

// ============================================
// CHECK WHETHER PLAYER ALREADY FINISHED
// ============================================

async function checkExistingProgress() {

    try {

        const response = await fetch(
            "/api/multiplayer/results",
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    groupId: groupId,
                    playerToken: playerToken
                })
            }
        );

        const data = await response.json();

        if (response.status === 404 || response.status === 403) {

            handleGroupClosed();
            return true;

        }

        if (!response.ok) {

            throw new Error(
                data.error || "Unable to check quiz progress."
            );

        }

        if (data.status === "WAITING") {

            window.location.href = "/multiplayer-room";
            return true;

        }

        if (
            data.myFinished === true ||
            data.status === "FINISHED"
        ) {

            window.location.href = "/multiplayer-result";
            return true;

        }

        return false;

    } catch (error) {

        console.error(
            "Could not check quiz progress:",
            error
        );

        return false;

    }

}

// ============================================
// LOAD QUESTION
// ============================================


async function loadQuestion() {

    if (quizFinished) return;

    if (currentQuestion >= questions.length) {
        goToResultPage();
        return;
    }

    const questionIndex = currentQuestion;
    const question = questions[questionIndex];

    selectedAnswer = -1;
    submitting = false;

    document.getElementById("questionNumber").textContent =
        "Question " + (questionIndex + 1)
        + " / " + questions.length;

    document.getElementById("questionText").textContent =
        question.question;

    document.getElementById("progressBar").style.width =
        ((questionIndex / questions.length) * 100) + "%";

    quizMessage.textContent = "";

    submitButton.disabled = true;
    submitButton.textContent = "Submit Answer";

    const optionsArea = document.getElementById("options");
    optionsArea.innerHTML = "";

    question.options.forEach(function(option, index) {

        const button = document.createElement("button");

        button.className = "option";
        button.style.animationDelay = (index * 0.09) + "s";

        button.textContent =
            String.fromCharCode(65 + index) + ". " + option;

        button.onclick = function() {
            selectOption(index);
        };

        optionsArea.appendChild(button);
    });

    // Restart question entrance animation.
    const questionText = document.getElementById("questionText");

    questionText.style.animation = "none";
    void questionText.offsetWidth;
    questionText.style.animation = "";

    // Ask the server to start or recover this question's timer.
    try {

        const response = await fetch(
            "/api/multiplayer/start-question",
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    groupId: groupId,
                    playerToken: playerToken,
                    questionIndex: questionIndex
                })
            }
        );

        const data = await response.json();

        if (!response.ok) {
            throw new Error(
                data.error || "Unable to start question timer."
            );
        }

        // Ignore an outdated response.
        if (quizFinished || currentQuestion !== questionIndex) {
            return;
        }

        const remainingMs = Number(data.remainingTimeMs);

        startTimer(
            Number.isFinite(remainingMs)
                ? Math.max(0, Math.min(TIME_LIMIT * 1000, remainingMs))
                : TIME_LIMIT * 1000
        );

    } catch (error) {

        console.error("Question timer error:", error);

        showCustomAlert(
            "Timer Error",
            "Unable to start the question timer. Please return to the room.",
            function() {
                window.location.href = "/multiplayer-room";
            }
        );
    }
}


// ============================================
// SELECT OPTION
// ============================================

function selectOption(index) {

    if (submitting || quizFinished) return;

    selectedAnswer = index;

    const buttons =
        document.querySelectorAll(".option");

    buttons.forEach(function(button, buttonIndex) {

        button.classList.toggle(
            "selected",
            buttonIndex === index
        );

    });

    submitButton.disabled = false;

}

// ============================================
// START TIMER
// ============================================

function startTimer(remainingMs = TIME_LIMIT * 1000) {

    clearInterval(timerInterval);

    timeLeft = Math.ceil(remainingMs / 1000);

    questionStartTime = Date.now();

    const timerElement =
        document.getElementById("timer");

    timerElement.textContent = timeLeft;

    timerElement.classList.remove("warning");

    if (timeLeft <= 3 && timeLeft >= 1) {

        timerElement.classList.add("warning");

        vibrateThreeSecondWarning();

    }

    timerInterval = setInterval(function() {

        if (quizFinished || submitting) return;

        timeLeft--;

        timerElement.textContent = timeLeft;

        if (timeLeft > 0) {

            playTimerTickSound();

        }

        if (timeLeft <= 3 && timeLeft >= 1) {

            timerElement.classList.add("warning");

            vibrateThreeSecondWarning();

        }

        if (timeLeft <= 0) {

    clearInterval(timerInterval);

    sendAnswer(-1, TIME_LIMIT * 1000);

}

    }, 1000);

}

// ============================================
// SUBMIT ANSWER BUTTON
// ============================================

function submitAnswer() {

    if (selectedAnswer < 0) return;

    const elapsed = Math.min(
        TIME_LIMIT * 1000,
        Math.max(0, Date.now() - questionStartTime)
    );

    sendAnswer(selectedAnswer, elapsed);

}

// ============================================
// SEND ANSWER TO SERVER
// ============================================

async function sendAnswer(answer, elapsedMs) {

    if (submitting || quizFinished) return;

    submitting = true;

    const submittedQuestionIndex = currentQuestion;

    clearInterval(timerInterval);

    submitButton.disabled = true;
    submitButton.textContent = "Submitting...";

    document.querySelectorAll(".option").forEach(function(button) {

        button.disabled = true;

    });

    try {

        const response = await fetch(
            "/api/multiplayer/answer",
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    groupId: groupId,
                    playerToken: playerToken,
                    questionIndex: submittedQuestionIndex,
                    answer: answer,
                    timeMs: Math.round(elapsedMs)
                })
            }
        );

        const data = await response.json();

        if (response.status === 404 || response.status === 403) {

            handleGroupClosed();
            return;

        }

        if (!response.ok) {

            throw new Error(
                data.error || "Unable to submit answer."
            );

        }

        if (currentQuestion !== submittedQuestionIndex) {
            return;
        }

        if (
            Number(data.answeredCount) !==
            submittedQuestionIndex + 1
        ) {

            throw new Error(
                "Question progress is out of sync. Please refresh."
            );

        }

        currentQuestion = submittedQuestionIndex + 1;

        console.log("[ANSWER RESPONSE DEBUG]", {
            questionIndex: submittedQuestionIndex,
            answerSent: answer,
            serverIsCorrect: data.isCorrect,
            correctAnswer: data.correctAnswer,
            answeredCount: data.answeredCount,
            currentQuestion: currentQuestion
        });

        const isCorrect = data.isCorrect === true;

        const correctAnswer = data.correctAnswer || "";

        const isTimedOut = answer === -1;

        const isLastQuestion =
            data.finished === true ||
            currentQuestion >= questions.length;

        if (isTimedOut) {

            playTimeoutSound();

            showAnswerMessage(
                "timeout",
                "Time's Up!",
                "You ran out of time for this question.",
                correctAnswer
                    ? "Correct answer: " + correctAnswer
                    : "No point earned for this question.",
                function() {
                    continueQuiz(isLastQuestion, data);
                }
            );

        } else if (isCorrect) {

            playCorrectSound();

            showAnswerMessage(
                "correct",
                "Correct Answer!",
                "Excellent! You earned 1 point.",
                "Your answer is correct.",
                function() {
                    continueQuiz(isLastQuestion, data);
                }
            );

        } else {

            playIncorrectSound();

            showAnswerMessage(
                "incorrect",
                "Incorrect Answer",
                "That's not correct.",
                correctAnswer
                    ? "Correct answer: " + correctAnswer
                    : "No point earned for this question.",
                function() {
                    continueQuiz(isLastQuestion, data);
                }
            );

        }

    } catch (error) {

        submitting = false;

        submitButton.disabled = false;

        submitButton.textContent = "Retry Submit";

        document.querySelectorAll(".option").forEach(function(button) {

            button.disabled = false;

        });

        quizMessage.textContent = error.message;

    }

}

// ============================================
// CONTINUE QUIZ
// ============================================


function continueQuiz(isLastQuestion, data) {

    if (quizFinished) return;

    if (isLastQuestion) {

        quizFinished = true;

        goToResultPage();

        return;
    }

    submitButton.textContent = "Submit Answer";

    loadQuestion();
}


// ============================================
// GO TO RESULT PAGE
// ============================================

function goToResultPage() {

    quizFinished = true;

    clearInterval(timerInterval);
    clearInterval(multiplayerHeartbeatTimer);
    clearInterval(disconnectPollingTimer);
    clearInterval(connectionMonitorInterval);

    clearTimeout(disconnectToastTimeout);
    clearTimeout(groupClosedRedirectTimeout);

    window.location.href = "/multiplayer-result";

}

// ============================================
// CLEAR MULTIPLAYER SESSION
// ============================================

function clearMultiplayerSession() {

    sessionStorage.removeItem("mpGroupId");
    sessionStorage.removeItem("mpPlayerToken");
    sessionStorage.removeItem("mpPlayerName");
    sessionStorage.removeItem("mpIsHost");
    sessionStorage.removeItem("mpQuestions");
    sessionStorage.removeItem("mpTimeLimit");

}

// ============================================
// GROUP CLOSED
// ============================================

function handleGroupClosed() {

    if (quizFinished) return;

    quizFinished = true;
    submitting = true;

    clearInterval(timerInterval);
    clearInterval(multiplayerHeartbeatTimer);
    clearInterval(disconnectPollingTimer);
    clearInterval(connectionMonitorInterval);

    clearTimeout(disconnectToastTimeout);
    clearTimeout(connectionToastTimeout);

    document.querySelectorAll(".option").forEach(function(button) {
        button.disabled = true;
    });

    messageOverlay.classList.remove("show");
    messageOverlay.classList.remove("closing");

    // Save host disconnection independently.
    sessionStorage.setItem(
        "mpHostDisconnected",
        "The host has left. The multiplayer group has been closed."
    );

    // Do not remove mpServerConnectionLost here.
    clearMultiplayerSession();

    window.location.replace("/multiplayer");
}

// ============================================
// MULTIPLAYER HEARTBEAT
// ============================================

async function sendMultiplayerHeartbeat() {

    if (!groupId || !playerToken || quizFinished) {
        return;
    }

    try {

        const response = await fetch(
            "/api/multiplayer/heartbeat",
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    groupId: groupId,
                    playerToken: playerToken
                })
            }
        );

        if (
            response.status === 404 ||
            response.status === 403
        ) {

            handleGroupClosed();

        }

    } catch (error) {

        console.log(
            "Heartbeat connection temporarily unavailable."
        );

    }

}

multiplayerHeartbeatTimer = setInterval(
    sendMultiplayerHeartbeat,
    5000
);

sendMultiplayerHeartbeat();

// ============================================
// CHECK DISCONNECTED PLAYERS
// ============================================

async function checkDisconnectedPlayers() {

    if (quizFinished) return;

    try {

        const response = await fetch(
            "/api/multiplayer/results",
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    groupId: groupId,
                    playerToken: playerToken
                })
            }
        );

        if (
            response.status === 404 ||
            response.status === 403
        ) {

            handleGroupClosed();
            return;

        }

        if (!response.ok) return;

        const data = await response.json();

        if (!Array.isArray(data.disconnectedPlayers)) {
            return;
        }

        data.disconnectedPlayers.forEach(function(name) {

            if (knownDisconnectedPlayers.has(name)) {
                return;
            }

            knownDisconnectedPlayers.add(name);

            showDisconnectNotification(name);

        });

    } catch (error) {

        console.log("Could not check disconnected players.");

    }

}

disconnectPollingTimer = setInterval(
    checkDisconnectedPlayers,
    5000
);

// ============================================
// INITIALIZE QUIZ
// ============================================

async function initializeQuiz() {

    if (!groupId || !playerToken || !playerName) {
        return;
    }

    const alreadyFinished = await checkExistingProgress();

    if (alreadyFinished || quizFinished) {
        return;
    }

    if (questions.length !== 10) {

        showCustomAlert(
            "Quiz Questions Missing",
            "Quiz questions were not received correctly.",
            function() {
                window.location.href = "/multiplayer-room";
            }
        );

        return;

    }

    try {

        const response = await fetch(
            "/api/multiplayer/room?groupId="
            + encodeURIComponent(groupId)
            + "&token="
            + encodeURIComponent(playerToken)
        );

        const data = await response.json();

        if (
            response.status === 404 ||
            response.status === 403
        ) {

            handleGroupClosed();
            return;

        }

        if (!response.ok) {

            throw new Error(
                data.error || "Unable to recover quiz progress."
            );

        }

        if (data.status === "WAITING") {

            window.location.href = "/multiplayer-room";
            return;

        }

        currentQuestion = Number(data.myAnsweredCount || 0);

        if (
            data.myFinished === true ||
            currentQuestion >= questions.length
        ) {

            window.location.href = "/multiplayer-result";
            return;

        }

        initializing = false;

        loadQuestion();

    } catch (error) {

        console.error(
            "Could not recover multiplayer progress:",
            error
        );

        showCustomAlert(
            "Unable to Load Quiz",
            "Unable to recover your quiz progress. Please try again.",
            function() {
                window.location.href = "/multiplayer-room";
            }
        );

    }

}

// ============================================
// START THE QUIZ
// ============================================

initializeQuiz();
startConnectionMonitor();
</script>

</body>
</html>

""".replace("<!-- DISCONNECT_TOAST_STYLES -->",
            DisconnectToastStyle.getCss());

    }

}
