
package quiz;

public class MultiplayerResultFrame {

    public static String getHtml() {

        return """

<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>IQNOVA | Multiplayer Results</title>

<style>

* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

body {
    min-height: 100vh;
    background:
        radial-gradient(circle at 15% 10%, rgba(124,58,237,0.16), transparent 35%),
        radial-gradient(circle at 85% 85%, rgba(59,130,246,0.12), transparent 35%),
        #0f172a;
    color: #f8fafc;
    font-family: Arial, sans-serif;
    padding: 20px;
}

.container {
    max-width: 800px;
    margin: 35px auto;
}

.header {
    text-align: center;
    margin-bottom: 28px;
    opacity: 0;
    animation: headerEnter 0.7s ease forwards;
}

.header h1 {
    color: #a78bfa;
    font-size: 32px;
    margin-bottom: 9px;
    text-shadow: 0 0 25px rgba(167,139,250,0.25);
}

.header p {
    color: #94a3b8;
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

/* =====================================
   CARDS AND ENTRANCE ANIMATIONS
===================================== */

.card {
    position: relative;
    overflow: hidden;
    background: rgba(30,41,59,0.92);
    border: 1px solid #334155;
    border-radius: 20px;
    padding: 25px;
    margin-bottom: 20px;
    box-shadow: 0 15px 45px rgba(0,0,0,0.22);
    backdrop-filter: blur(12px);
}

#personalResult {
    opacity: 0;
    animation: cardEnter 0.65s ease 0.12s forwards;
}

#waitingArea {
    opacity: 0;
    animation: cardEnter 0.65s ease 0.24s forwards;
}

#rankingArea {
    opacity: 0;
}

#rankingArea.card-enter {
    animation: cardEnter 0.65s ease forwards;
}

.actions-card {
    opacity: 0;
    animation: cardEnter 0.65s ease 0.36s forwards;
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
   WAITING SPINNER
===================================== */

.waiting-icon {
    display: flex;
    justify-content: center;
    align-items: center;
    margin: 10px auto 20px;
}

.loading-spinner {
    width: 48px;
    height: 48px;
    border: 5px solid #334155;
    border-top-color: #a78bfa;
    border-right-color: #8b5cf6;
    border-radius: 50%;
    animation: spin 0.9s linear infinite;
}

@keyframes spin {
    to {
        transform: rotate(360deg);
    }
}

/* =====================================
   PERSONAL RESULT
===================================== */

#personalResult {
    width: 100%;
    max-width: 800px;
    margin: 0 auto 20px;
    padding: 42px 32px 28px;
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

#personalResult::before {
    content: "";
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 4px;
    background: linear-gradient(90deg, #6366f1, #a78bfa, #38bdf8);
}

.personal-score-icon {
    font-size: 48px;
    margin-bottom: 15px;
    animation: iconPop .8s ease .4s both;
}

.personal-score-label {
    color: #a5b4fc;
    font-size: 13px;
    font-weight: bold;
    letter-spacing: 2px;
}

.result-score {
    font-size: 58px;
    font-weight: 900;
    margin: 12px 0;
    color: #f8fafc;
    text-shadow: 0 0 25px rgba(129,140,248,.2);
}

.personal-result-message {
    min-height: 22px;
    margin-bottom: 28px;
    color: #c4b5fd;
    font-size: 18px;
    font-weight: bold;
}

.personal-progress {
    width: 100%;
    max-width: 400px;
    height: 13px;
    margin: auto;
    overflow: hidden;
    border-radius: 20px;
    background: #334155;
}

.personal-progress-bar {
    width: 0%;
    height: 100%;
    border-radius: 20px;
    background: linear-gradient(90deg, #6366f1, #a78bfa);
    transition: width 1.4s cubic-bezier(.2,.8,.2,1);
}

.result-percentage {
    margin-top: 15px;
    color: #94a3b8;
    font-size: 14px;
}

.personal-total-time {
    display: flex;
    justify-content: center;
    align-items: baseline;
    flex-wrap: wrap;
    gap: 8px;
    margin-top: 20px;
    padding-top: 17px;
    border-top: 1px solid rgba(148,163,184,.15);
    color: #94a3b8;
    font-size: 14px;
}

.personal-total-time strong {
    color: #f8fafc;
    font-size: 15px;
}

#personalResult.score-perfect {
    border-color: rgba(251,191,36,.7);
    box-shadow: 0 20px 55px rgba(251,191,36,.12);
}

#personalResult.score-excellent {
    border-color: rgba(74,222,128,.6);
    box-shadow: 0 20px 55px rgba(74,222,128,.10);
}

#personalResult.score-good {
    border-color: rgba(96,165,250,.6);
    box-shadow: 0 20px 55px rgba(96,165,250,.10);
}

#personalResult.score-average {
    border-color: rgba(251,191,36,.5);
}

#personalResult.score-low {
    border-color: rgba(251,146,60,.5);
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

/* =====================================
   PROGRESS
===================================== */

.progress-track {
    width: 100%;
    height: 8px;
    background: #334155;
    border-radius: 10px;
    overflow: hidden;
    margin-top: 20px;
}

.progress-bar {
    height: 100%;
    width: 0%;
    background: linear-gradient(90deg,#7c3aed,#a78bfa);
    border-radius: 10px;
    transition: width 0.5s ease;
}

/* =====================================
   RANKING
===================================== */

.ranking-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 12px;
    padding: 15px;
    background: #0f172a;
    border: 1px solid rgba(71,85,105,0.45);
    border-radius: 12px;
    margin-bottom: 10px;
    opacity: 0;
    animation: rankingEntrance 0.5s ease forwards;
}

@keyframes rankingEntrance {
    from {
        opacity: 0;
        transform: translateX(-20px);
    }
    to {
        opacity: 1;
        transform: translateX(0);
    }
}

.ranking-row.first-place {
    border: 1px solid rgba(250,204,21,0.5);
    background: linear-gradient(
        110deg,
        rgba(250,204,21,0.12),
        #0f172a
    );
}

.rank-name {
    font-weight: bold;
    overflow-wrap: anywhere;
}

.rank-crown {
    display: inline-block;
    margin-right: 5px;
    font-size: 20px;
    animation: crownFloat 1.5s ease-in-out infinite alternate;
}

@keyframes crownFloat {
    to {
        transform: translateY(-4px) rotate(5deg);
    }
}

.rank-details {
    color: #94a3b8;
    font-size: 12px;
    margin-top: 5px;
}

.rank-score {
    color: #c4b5fd;
    font-weight: bold;
    white-space: nowrap;
}

.first-place .rank-score {
    color: #facc15;
}

/* CONNECTION STATUS */

.rank-status {
    display: inline-block;
    margin-top: 7px;
    padding: 5px 9px;
    border-radius: 20px;
    font-size: 10px;
    font-weight: bold;
    letter-spacing: 0.5px;
}

.status-connected {
    background: rgba(34,197,94,0.15);
    color: #4ade80;
    border: 1px solid rgba(34,197,94,0.35);
}

.status-disconnected {
    background: rgba(239,68,68,0.15);
    color: #f87171;
    border: 1px solid rgba(239,68,68,0.35);
}

/* =====================================
   BUTTONS
===================================== */

.back-btn {
    width: 100%;
    padding: 15px;
    border: 1px solid rgba(167,139,250,0.25);
    border-radius: 12px;
    background: linear-gradient(135deg,#7c3aed,#6d28d9);
    color: white;
    font-size: 15px;
    font-weight: bold;
    cursor: pointer;
    margin-top: 12px;
    transition:
        transform 0.25s ease,
        box-shadow 0.25s ease,
        filter 0.25s ease;
}

.back-btn:hover:not(:disabled) {
    transform: translateY(-3px);
    box-shadow: 0 9px 24px rgba(124,58,237,0.3);
    filter: brightness(1.1);
}

.back-btn:active:not(:disabled) {
    transform: scale(0.98);
}

.exit-btn {
    background: linear-gradient(135deg,#475569,#334155);
    border-color: #475569;
}

.exit-btn:hover:not(:disabled) {
    box-shadow: 0 9px 24px rgba(71,85,105,0.25);
}

.back-btn:disabled {
    opacity: 0.5;
    cursor: not-allowed;
    transform: none;
}

.hidden {
    display: none !important;
}

.action-description {
    color: #94a3b8;
    font-size: 13px;
    line-height: 1.5;
    text-align: center;
    margin-top: 12px;
}

/* =====================================
   CUSTOM MESSAGE BOX
===================================== */

.modal-overlay {
    position: fixed;
    inset: 0;
    background: rgba(2,6,23,0.82);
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
        visibility 0s linear 0.25s;
}

.modal-overlay.show {
    opacity: 1;
    visibility: visible;
    pointer-events: auto;
    transition:
        opacity 0.25s ease,
        visibility 0s;
}

.modal-box {
    width: 100%;
    max-width: 380px;
    background: linear-gradient(145deg,#243247,#1e293b);
    border: 1px solid #475569;
    border-radius: 20px;
    padding: 30px 24px;
    text-align: center;
    box-shadow: 0 25px 70px rgba(0,0,0,0.5);

    opacity: 0;
    transform: scale(0.82) translateY(25px);

    transition:
        opacity 0.25s ease,
        transform 0.25s cubic-bezier(0.2,0.8,0.2,1);
}

.modal-overlay.show .modal-box {
    opacity: 1;
    transform: scale(1) translateY(0);
}

/* Outro animation */

.modal-overlay.closing {
    opacity: 0;
    pointer-events: none;
    visibility: visible;
    transition:
        opacity 0.22s ease,
        visibility 0s linear 0.22s;
}

.modal-overlay.closing .modal-box {
    opacity: 0;
    transform: scale(0.88) translateY(18px);
}

.modal-icon {
    font-size: 48px;
    margin-bottom: 15px;
}

.modal-title {
    font-size: 22px;
    margin-bottom: 10px;
    color: #c4b5fd;
}

.modal-message {
    color: #cbd5e1;
    line-height: 1.6;
    margin-bottom: 22px;
    overflow-wrap: anywhere;
}

.modal-buttons {
    display: flex;
    gap: 10px;
}

.modal-button {
    flex: 1;
    border: none;
    border-radius: 10px;
    padding: 13px;
    color: white;
    font-size: 14px;
    font-weight: bold;
    cursor: pointer;
    transition:
        transform 0.2s ease,
        filter 0.2s ease;
}

.modal-button:hover {
    transform: translateY(-2px);
    filter: brightness(1.12);
}

.modal-confirm {
    background: linear-gradient(135deg,#7c3aed,#6d28d9);
}

.modal-cancel {
    background: #475569;
}

.modal-button:disabled {
    opacity: 0.5;
    cursor: not-allowed;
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

    box-shadow: 0 10px 35px rgba(0,0,0,0.35);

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
    background: rgba(248,113,113,0.15);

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

.connection-toast.connection-lost {
    border-color: #ef4444;
    border-left-color: #ef4444;
}

.connection-toast.connection-lost .connection-toast-title {
    color: #f87171;
}

.connection-toast.connection-lost .connection-toast-icon {
    color: #f87171;
    background: rgba(248,113,113,0.15);
}

/* =====================================
   MOBILE
===================================== */

@media(max-width:600px) {
    body {
        padding: 12px;
    }

    .container {
        margin-top: 15px;
    }

    .card {
        padding: 18px;
    }

    #personalResult {
        padding: 32px 16px;
    }

    .header h1 {
        font-size: 26px;
    }

    .result-score {
        font-size: 42px;
    }

    .personal-total-time {
        gap: 6px;
        font-size: 13px;
    }

    .ranking-row {
        padding: 12px;
    }

    .modal-box {
        padding: 25px 18px;
    }
}

@media(prefers-reduced-motion:reduce) {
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
<div class="disconnect-toast connection-lost" id="connectionToast">
    <div class="disconnect-toast-icon">!</div>

    <div>
        <div class="disconnect-toast-title" id="connectionToastTitle">
            Connection Lost
        </div>

        <div class="disconnect-toast-message" id="connectionToastMessage"></div>
    </div>
</div>
<div class="container">

    <div class="header">
        <h1>Multiplayer Results</h1>
        <p>Your performance and group ranking</p>
    </div>

    <!-- PERSONAL RESULT -->

    <div id="personalResult">

        <div class="personal-score-icon" id="scoreIcon">🏆</div>

        <div class="personal-score-label">YOUR FINAL SCORE</div>

        <div class="result-score" id="personalScore">0 / 10</div>

        <div class="personal-result-message" id="resultTier">
            Your performance summary
        </div>

        <div class="personal-progress">
            <div class="personal-progress-bar" id="personalProgressBar"></div>
        </div>

        <div class="result-percentage" id="resultPercentage">
            0% correct answers
        </div>

        <div class="personal-total-time">
            <span aria-hidden="true">⏱</span>
            <span>Total time:</span>
            <strong id="personalTime">-</strong>
        </div>

    </div>

    <!-- WAITING AREA -->

    <div class="card" id="waitingArea">

        <div class="waiting-icon">
            <div class="loading-spinner"></div>
        </div>

        <h2 style="text-align:center">
            Waiting for Other Players
        </h2>

        <p class="message" id="waitingMessage">
            Checking group results...
        </p>

        <div class="progress-track">
            <div class="progress-bar" id="playerProgress"></div>
        </div>

    </div>

    <!-- FINAL RANKING -->

    <div class="card hidden" id="rankingArea">

        <h2 style="text-align:center; margin-bottom:20px">
            Final Group Ranking
        </h2>

        <div id="rankingList"></div>

    </div>

    <!-- ACTION BUTTONS -->

    <div class="card actions-card">

        <button
            class="back-btn hidden"
            id="backGroupButton"
            onclick="backToGroup()"
        >
            Back to Group
        </button>

        <button
            class="back-btn exit-btn"
            id="exitButton"
            onclick="exitGroup()"
        >
            Exit Group
        </button>

        <p class="action-description" id="globalMessage"></p>

    </div>

</div>

<!-- CUSTOM MESSAGE BOX -->

<div class="modal-overlay" id="messageOverlay">

    <div class="modal-box">

        <div class="modal-icon" id="modalIcon">!</div>

        <h2 class="modal-title" id="modalTitle">
            Message
        </h2>

        <p class="modal-message" id="modalMessage"></p>

        <div class="modal-buttons" id="modalButtons"></div>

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

const isHost =
    sessionStorage.getItem("mpIsHost") === "true";

const TIME_LIMIT = 30;

let resultInterval = null;
let finalResultsShown = false;
let hostDisconnectNotificationShown = false;
let leavingGroup = false;
let rematchRequested = false;
let personalResultLoaded = false;
let audioContext = null;
let modalAction = null;
let modalCloseTimer = null;
let multiplayerHeartbeatTimer = null;

// ============================================
// CONNECTION MONITOR VARIABLES
// ============================================

let connectionFailureCount = 0;
let connectionMonitorInterval = null;
let serverConnectionLost = false;
let connectionCheckInProgress = false;

let connectionToastTimeout = null;
// ============================================
// ELEMENTS
// ============================================

const personalResult =
    document.getElementById("personalResult");

const waitingArea =
    document.getElementById("waitingArea");

const rankingArea =
    document.getElementById("rankingArea");

const waitingMessage =
    document.getElementById("waitingMessage");

const globalMessage =
    document.getElementById("globalMessage");

const backGroupButton =
    document.getElementById("backGroupButton");

const exitButton =
    document.getElementById("exitButton");

const messageOverlay =
    document.getElementById("messageOverlay");

// ============================================
// CONNECTION NOTIFICATION
// ============================================

const connectionToast =
    document.getElementById("connectionToast");


function showConnectionLostNotification() {

    clearTimeout(connectionToastTimeout);

    connectionToast.classList.remove("hide");
    connectionToast.classList.remove("show");

    document.getElementById("connectionToastTitle").textContent =
        "Connection Lost";

    document.getElementById("connectionToastMessage").textContent =
        "Unable to connect to the quiz server. Please check your connection.";

    connectionToast.querySelector(".disconnect-toast-icon").textContent = "!";
    connectionToast.classList.remove("connection-restored");
    connectionToast.classList.add("connection-lost");

    void connectionToast.offsetWidth;

    connectionToast.classList.add("show");

}


function hideConnectionLostNotification() {

    clearTimeout(connectionToastTimeout);

    connectionToast.classList.remove("show");
    connectionToast.classList.add("hide");

    setTimeout(function() {

        connectionToast.classList.remove("hide");

    }, 350);

}

function showHostDisconnectedNotification() {

    clearTimeout(connectionToastTimeout);

    connectionToast.classList.remove("hide");
    connectionToast.classList.remove("show");

    document.getElementById("connectionToastTitle").textContent =
        "Host Disconnected";

    document.getElementById("connectionToastMessage").textContent =
        "The host has left the group. Your final ranking is still available.";

    connectionToast.querySelector(".disconnect-toast-icon").textContent = "!";
    connectionToast.classList.remove("connection-restored");
    connectionToast.classList.add("connection-lost");

    void connectionToast.offsetWidth;

    connectionToast.classList.add("show");
}

function showConnectionRestoredNotification() {

    clearTimeout(connectionToastTimeout);

    connectionToast.classList.remove("hide");
    connectionToast.classList.remove("show");

    document.getElementById("connectionToastTitle").textContent =
        "Connection Restored";

    document.getElementById("connectionToastMessage").textContent =
        "Your connection to the quiz server has been restored.";

    connectionToast.querySelector(".disconnect-toast-icon").textContent = "✓";
    connectionToast.classList.remove("connection-lost");
    connectionToast.classList.add("connection-restored");

    void connectionToast.offsetWidth;

    connectionToast.classList.add("show");

    connectionToastTimeout = setTimeout(function() {

        hideConnectionLostNotification();

    }, 5000);
}

// ============================================
// SERVER CONNECTION MONITOR
// ============================================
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

        // Server reconnected.
        if (serverConnectionLost) {

    serverConnectionLost = false;

    // Preserve connection-restored information
    // for MultiplayerFrame.java.
    sessionStorage.setItem(
        "mpServerConnectionLost",
        "1"
    );

    // Show green notification for 5 seconds.
    showConnectionRestoredNotification();

}

    } catch (error) {

        connectionFailureCount++;

        // Wait for two failed checks.
if (
    connectionFailureCount >= 2 &&
    !serverConnectionLost
) {

    serverConnectionLost = true;

    // Preserve connection-loss state across page redirects.
    sessionStorage.setItem(
        "mpConnectionWasLost",
        "1"
    );

    showConnectionLostNotification();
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
// CUSTOM MESSAGE BOX
// ============================================

function showMessage(
    title,
    message,
    icon = "!",
    confirmText = "OK",
    onConfirm = null,
    cancelText = null
) {

    clearTimeout(modalCloseTimer);

    messageOverlay.classList.remove("closing");

    document.getElementById("modalTitle").textContent =
        title;

    document.getElementById("modalMessage").textContent =
        message;

    document.getElementById("modalIcon").textContent =
        icon;

    const buttons =
        document.getElementById("modalButtons");

    buttons.innerHTML = "";

    modalAction = onConfirm;

    if (cancelText) {

        const cancelButton =
            document.createElement("button");

        cancelButton.className =
            "modal-button modal-cancel";

        cancelButton.textContent = cancelText;

        cancelButton.onclick = function() {
            closeMessage();
        };

        buttons.appendChild(cancelButton);
    }

    const confirmButton =
        document.createElement("button");

    confirmButton.className =
        "modal-button modal-confirm";

    confirmButton.textContent = confirmText;

    confirmButton.onclick = function() {

        const action = modalAction;

        closeMessage(function() {

            if (typeof action === "function") {
                action();
            }

        });

    };

    buttons.appendChild(confirmButton);

    messageOverlay.classList.add("show");
}

// ============================================
// CLOSE MESSAGE WITH OUTRO ANIMATION
// ============================================

function closeMessage(afterClose = null) {

    if (!messageOverlay.classList.contains("show")) {
        return;
    }

    messageOverlay.classList.remove("show");
    messageOverlay.classList.add("closing");

    modalAction = null;

    clearTimeout(modalCloseTimer);

    modalCloseTimer = setTimeout(function() {

        messageOverlay.classList.remove("closing");

        if (typeof afterClose === "function") {
            afterClose();
        }

    }, 230);
}

// Click outside the message box to close it.

messageOverlay.addEventListener("click", function(event) {

    if (event.target === messageOverlay) {
        closeMessage();
    }

});

// Prevent clicks inside the message box from closing it.

document.querySelector(".modal-box").addEventListener(
    "click",
    function(event) {
        event.stopPropagation();
    }
);

// ============================================
// AUDIO
// ============================================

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
        return null;
    }
}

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
// SCORE ANIMATION AND SOUND
// ============================================

function animateScore(score) {

    const percentage =
        Math.round((score / 10) * 100);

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
    }

    personalResult.classList.remove(
        "score-perfect",
        "score-excellent",
        "score-good",
        "score-average",
        "score-low"
    );
    personalResult.classList.add(tier);

    const percentageElement =
        document.getElementById("resultPercentage");

    percentageElement.textContent =
        percentage + "% correct answers";

    const tierElement =
        document.getElementById("resultTier");

    tierElement.textContent = message;
    tierElement.style.color = color;

    document.getElementById("scoreIcon").textContent = icon;

    const progressBar =
        document.getElementById("personalProgressBar");

    progressBar.style.background =
        "linear-gradient(90deg, " + color + ", #a78bfa)";

    setTimeout(function() {
        progressBar.style.width = percentage + "%";
    }, 350);

    // Animate the score number.

    const scoreElement =
        document.getElementById("personalScore");

    const animationDuration = 1000;
    const startTime = performance.now();

    function updateScore(currentTime) {

        const progress = Math.min(
            (currentTime - startTime) / animationDuration,
            1
        );

        const displayedScore =
            Math.floor(progress * score);

        scoreElement.textContent =
            displayedScore + " / 10";

        if (progress < 1) {

            requestAnimationFrame(updateScore);

        } else {

            scoreElement.textContent =
                score + " / 10";
        }
    }

    requestAnimationFrame(updateScore);

    if (soundFunction) {
        soundFunction();
    }
}

// ============================================
// CHECK SESSION
// ============================================

if (!groupId || !playerToken || !playerName) {

    showMessage(
        "Session Missing",
        "Your multiplayer session is missing. Returning to multiplayer.",
        "!",
        "Continue",
        function() {
            window.location.replace("/multiplayer");
        }
    );
}

// ============================================
// SESSION CLEANUP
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
// HOST DISCONNECTED / GROUP CLOSED
// ============================================

function handleGroupClosed() {

    clearInterval(resultInterval);
    resultInterval = null;

    clearInterval(multiplayerHeartbeatTimer);
    multiplayerHeartbeatTimer = null;

    if (connectionMonitorInterval !== null) {
        clearInterval(connectionMonitorInterval);
        connectionMonitorInterval = null;
    }

    sessionStorage.setItem(
        "mpHostDisconnected",
        "The host has disconnected. The multiplayer group is no longer available."
    );

    // Preserve mpServerConnectionLost.
    // It may contain the Connection Restored notification.

    clearMultiplayerSession();

    window.location.replace("/multiplayer");
}

// ============================================
// LOAD PERSONAL RESULT
// ============================================

function showPersonalResult(data) {

    if (personalResultLoaded) {
        return;
    }

    personalResultLoaded = true;

    const score = Math.max(
        0,
        Math.min(10, Number(data.myScore || 0))
    );

    const totalTimeMs =
        Number(data.myTotalTimeMs || 0);

    document.getElementById("personalTime").textContent =
        (totalTimeMs / 1000).toFixed(2) +
        " seconds";

    animateScore(score);
}

// ============================================
// CHECK GROUP RESULTS
// ============================================
async function checkResults() {

    if (leavingGroup || rematchRequested) {
        return;
    }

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

        // GROUP NOT FOUND OR PLAYER SESSION INVALID
        // Do not redirect automatically.
        if (
            response.status === 404 ||
            response.status === 403
        ) {

            if (finalResultsShown) {
                return;
            }

            waitingMessage.textContent =
                "Unable to retrieve group results. " +
                "Please check your connection or exit the group.";

            return;
        }

        if (!response.ok) {
            throw new Error(
                data.message ||
                data.error ||
                "Unable to load group results."
            );
        }

        // HOST DISCONNECTS AFTER FINAL RANKING
if (
    data.hostConnected === false &&
    finalResultsShown &&
    !hostDisconnectNotificationShown
) {
    hostDisconnectNotificationShown = true;
    showHostDisconnectedNotification();
}

        // HOST HAS RESET THE GROUP
        if (data.status === "WAITING") {

            waitingMessage.textContent =
                "The group is ready for another game. " +
                "Click Back to Group when you are ready.";

            return;
        }

        // PERSONAL RESULT
        if (data.myFinished === true) {
            showPersonalResult(data);
        }

        // PLAYER PROGRESS
        const finishedPlayers =
            Number(data.finishedPlayers || 0);

        const totalPlayers =
            Number(data.totalPlayers || 0);

        const percentage = totalPlayers > 0
            ? (finishedPlayers / totalPlayers) * 100
            : 0;

        document.getElementById("playerProgress").style.width =
            percentage + "%";

        waitingMessage.textContent =
            finishedPlayers +
            " of " +
            totalPlayers +
            " players have finished.";

        // FINAL RANKING
        if (
            data.status === "FINISHED" &&
            Array.isArray(data.rankings)
        ) {
            showFinalRanking(data);
        }

    } catch (error) {

        if (!finalResultsShown) {
            globalMessage.textContent = error.message;
        }

    }
}
// ============================================
// START RESULT POLLING
// ============================================

function startResultPolling() {

    if (resultInterval !== null) {
        return;
    }

    checkResults();

    resultInterval = setInterval(function() {
        checkResults();
    }, 1500);
}

// ============================================
// SHOW FINAL RANKING
// ============================================

function showFinalRanking(data) {

    if (finalResultsShown) {
        return;
    }

    finalResultsShown = true;

    // Show notification if the host has disconnected.
if (
    data.hostConnected === false &&
    !hostDisconnectNotificationShown
) {
    hostDisconnectNotificationShown = true;
    showHostDisconnectedNotification();
}

    waitingArea.classList.add("hidden");

    rankingArea.classList.remove("hidden");
    rankingArea.classList.add("card-enter");

    const rankingList =
        document.getElementById("rankingList");

    rankingList.innerHTML = "";

    data.rankings.forEach(function(player, index) {

        const row = document.createElement("div");

        row.className = "ranking-row";

        row.style.animationDelay =
            (index * 0.12) + "s";

        if (index === 0) {
            row.classList.add("first-place");
        }

        // PLAYER NAME AND DETAILS

        const nameArea = document.createElement("div");

        const name = document.createElement("div");

        name.className = "rank-name";

        if (index === 0) {

            const crown = document.createElement("span");

            crown.className = "rank-crown";
            crown.textContent = "👑";

            name.appendChild(crown);
        }

        const nameText = document.createElement("span");

        nameText.textContent =
            (index + 1) + ". " + player.name;

        name.appendChild(nameText);

        const details = document.createElement("div");

        details.className = "rank-details";

        details.textContent =
            (Number(player.totalTimeMs || 0) / 1000)
            .toFixed(2) + " seconds";

        // CONNECTION STATUS

        const statusBadge = document.createElement("span");

        statusBadge.className = "rank-status";

        if (player.connected === false) {

            statusBadge.classList.add("status-disconnected");
            statusBadge.textContent = "DISCONNECTED";

        } else {

            statusBadge.classList.add("status-connected");
            statusBadge.textContent = "CONNECTED";
        }

        nameArea.appendChild(name);
        nameArea.appendChild(details);
        nameArea.appendChild(statusBadge);

        // PLAYER SCORE

        const score = document.createElement("div");

        score.className = "rank-score";

        score.textContent =
            player.score + " / 10";

        row.appendChild(nameArea);
        row.appendChild(score);

        rankingList.appendChild(row);
    });

    // SHOW BACK TO GROUP BUTTON

    backGroupButton.classList.remove("hidden");

    if (!isHost) {

        waitingMessage.textContent =
            "The final ranking is ready. " +
            "You can return to the group whenever you are ready.";
    }
}

// ============================================
// BACK TO GROUP
// ============================================
async function backToGroup() {

    if (rematchRequested) {
        return;
    }

    rematchRequested = true;

    backGroupButton.disabled = true;
    backGroupButton.textContent = "Checking Group...";

    try {

        // Check whether the group still exists
        // and whether the original host is connected.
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

if (
    !response.ok ||
    data.hostConnected !== true
) {
    clearInterval(resultInterval);

    if (multiplayerHeartbeatTimer !== null) {
        clearInterval(multiplayerHeartbeatTimer);
        multiplayerHeartbeatTimer = null;
    }

    // Show this message on MultiplayerFrame
    // only when the host has disconnected.
    if (
        response.ok &&
        data.hostConnected === false
    ) {
        sessionStorage.setItem(
            "mpHostDisconnected",
            "The host has left. You cannot return to this group."
        );
    }

    clearMultiplayerSession();

    window.location.replace("/multiplayer");
    return;
}

        // HOST PLAYER
        if (isHost) {

            backGroupButton.textContent =
                "Returning to Group...";

            const rematchResponse = await fetch(
                "/api/multiplayer/rematch",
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

            const rematchData = await rematchResponse.json();

            if (!rematchResponse.ok) {
                throw new Error(
                    rematchData.message ||
                    rematchData.error ||
                    "Unable to restart the game."
                );
            }
        }

        // NON-HOST PLAYER or successful HOST rematch
        clearInterval(resultInterval);

        window.location.replace("/multiplayer-room");

    } catch (error) {

        rematchRequested = false;

        backGroupButton.disabled = false;
        backGroupButton.textContent = "Back to Group";

        globalMessage.textContent = error.message;
    }
}

// ============================================
// EXIT GROUP
// ============================================


async function exitGroup() {

    if (leavingGroup) {
        return;
    }

    showMessage(
        "Exit Group?",
        "Are you sure you want to leave this multiplayer group?",
        "🚪",
        "Exit Group",
        async function() {

            leavingGroup = true;

            exitButton.disabled = true;
            exitButton.textContent = "Leaving Group...";

            try {

                await fetch(
                    "/api/multiplayer/leave",
                    {
                        method: "POST",
                        headers: {
                            "Content-Type": "application/json"
                        },
                        body: JSON.stringify({
                            groupId: groupId,
                            playerToken: playerToken
                        }),
                        keepalive: true
                    }
                );

            } catch (error) {

                console.warn(
                    "Unable to notify server about leaving:",
                    error
                );

            } finally {

                // Always stop local timers.
                if (resultInterval !== null) {
                    clearInterval(resultInterval);
                    resultInterval = null;
                }

                if (multiplayerHeartbeatTimer !== null) {
                    clearInterval(multiplayerHeartbeatTimer);
                    multiplayerHeartbeatTimer = null;
                }

                // Always clear the local multiplayer session.
                clearMultiplayerSession();

                // Always allow the player to exit.
                window.location.replace("/multiplayer");
            }
        },
        "Cancel"
    );
}

// ============================================
// MULTIPLAYER HEARTBEAT
// ============================================

async function sendMultiplayerHeartbeat() {

    if (
        !groupId ||
        !playerToken ||
        leavingGroup ||
        rematchRequested
    ) {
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
// INITIALIZE
// ============================================

startConnectionMonitor();

if (groupId && playerToken && playerName) {

    startResultPolling();

}

</script>

</body>
</html>

""".replace("<!-- DISCONNECT_TOAST_STYLES -->",
            DisconnectToastStyle.getCss());

    }

}
