
package quiz;

public class MultiplayerRoomFrame {

    public static String getHtml() {

        return """

<!DOCTYPE html>
<html lang="en">

<head>

<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>IQNOVA | Multiplayer Waiting Room</title>


<style>
* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

:root {
    --bg: #080d1b;
    --card: rgba(23, 33, 58, 0.9);
    --border: rgba(148, 163, 184, 0.16);
    --purple: #a78bfa;
    --blue: #60a5fa;
    --muted: #94a3b8;
    --text: #f8fafc;
}

body {
    min-height: 100vh;
    background:
        radial-gradient(circle at 10% 10%, rgba(124,58,237,0.16), transparent 35%),
        radial-gradient(circle at 90% 85%, rgba(37,99,235,0.14), transparent 35%),
        var(--bg);
    color: var(--text);
    font-family: Arial, sans-serif;
    padding: 25px 18px;
    overflow-x: hidden;
}

/* BACKGROUND GLOW */
.background-glow {
    position: fixed;
    width: 330px;
    height: 330px;
    border-radius: 50%;
    filter: blur(110px);
    opacity: 0.16;
    pointer-events: none;
    z-index: 0;
    animation: glowFloat 9s ease-in-out infinite alternate;
}

.glow-one {
    background: #7c3aed;
    top: -130px;
    left: -100px;
}

.glow-two {
    background: #2563eb;
    bottom: -140px;
    right: -100px;
    animation-delay: 2s;
}

@keyframes glowFloat {
    from { transform: translate(0, 0); }
    to { transform: translate(35px, 40px); }
}

/* MAIN CONTAINER */
.container {
    max-width: 850px;
    margin: 20px auto;
    position: relative;
    z-index: 1;
}

/* HEADER */
.header {
    text-align: center;
    margin-bottom: 32px;
    animation: headerEnter 0.7s ease both;
}

.header .top-label {
    display: inline-block;
    padding: 8px 15px;
    border-radius: 30px;
    background: rgba(139,92,246,0.12);
    border: 1px solid rgba(139,92,246,0.25);
    color: #c4b5fd;
    font-size: 11px;
    font-weight: bold;
    letter-spacing: 2px;
    margin-bottom: 16px;
}

.header h1 {
    color: #c4b5fd;
    font-size: clamp(27px, 5vw, 36px);
    margin-bottom: 10px;
    letter-spacing: -0.5px;
}

.header p {
    color: var(--muted);
    font-size: 14px;
    line-height: 1.6;
}

/* CARDS */
.card {
    position: relative;
    overflow: hidden;
    background: var(--card);
    border: 1px solid var(--border);
    border-radius: 20px;
    padding: 25px;
    margin-bottom: 20px;
    box-shadow: 0 15px 45px rgba(0,0,0,0.25);
    backdrop-filter: blur(14px);

    opacity: 0;
    animation: cardEnter 0.65s ease both;

    transition:
        border-color 0.3s ease,
        box-shadow 0.3s ease,
        transform 0.3s ease;
}

.group-card {
    animation-delay: 0.12s;
}

.player-card {
    animation-delay: 0.2s;
}

.action-card {
    animation-delay: 0.3s;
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
    border-color: rgba(139,92,246,0.35);
    box-shadow: 0 20px 50px rgba(0,0,0,0.32);
}

/* GROUP INFORMATION */
.group-info {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 14px;
    text-align: center;
}

.info-box {
    background: rgba(8,13,27,0.75);
    border: 1px solid rgba(148,163,184,0.1);
    border-radius: 15px;
    padding: 20px 10px;
    transition: 0.25s ease;
}

.info-box:hover {
    border-color: rgba(139,92,246,0.4);
    transform: translateY(-3px);
}

.info-label {
    color: var(--muted);
    font-size: 11px;
    font-weight: bold;
    letter-spacing: 1.5px;
    margin-bottom: 12px;
}

.info-value {
    font-size: 21px;
    font-weight: bold;
    color: #c4b5fd;
    overflow-wrap: anywhere;
}

.group-id {
    font-size: 29px;
    letter-spacing: 5px;
    color: #a78bfa;
}

.copy-btn {
    margin-top: 12px;
    padding: 8px 13px;
    width: auto;
    background: #334155;
    color: white;
    border: 1px solid #475569;
    border-radius: 8px;
    font-size: 12px;
    cursor: pointer;
    transition: 0.2s;
}

.copy-btn:hover {
    background: #475569;
    transform: translateY(-2px);
}

/* PLAYER SECTION */
.section-title {
    font-size: 19px;
    margin-bottom: 20px;
    display: flex;
    align-items: center;
    gap: 10px;
}

.section-title::before {
    content: "";
    width: 4px;
    height: 21px;
    background: linear-gradient(#a78bfa, #3b82f6);
    border-radius: 5px;
}

.player-list {
    display: flex;
    flex-direction: column;
    gap: 11px;
}

.player {
    background: rgba(8,13,27,0.75);
    border: 1px solid rgba(148,163,184,0.12);
    padding: 15px 17px;
    border-radius: 12px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 12px;
}

.player:hover {
    border-color: rgba(139,92,246,0.35);
    box-shadow: 0 8px 20px rgba(0,0,0,0.25);
}

/* YOUR PLAYER NAME */
.player.me {
    background: linear-gradient(
        110deg,
        rgba(124,58,237,0.17),
        rgba(37,99,235,0.10)
    );
    border-color: rgba(167,139,250,0.48);
    box-shadow: inset 3px 0 0 #a78bfa;
}

.player.me .player-name {
    color: #c4b5fd;
    text-shadow: 0 0 12px rgba(167,139,250,0.2);
}

.player-name {
    font-weight: bold;
    color: #e2e8f0;
    overflow-wrap: anywhere;
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;
}

.you-badge {
    display: inline-block;
    padding: 4px 8px;
    background: rgba(139,92,246,0.2);
    color: #c4b5fd;
    border: 1px solid rgba(167,139,250,0.4);
    border-radius: 20px;
    font-size: 10px;
    font-weight: bold;
    letter-spacing: 0.7px;
}

.player-role {
    display: inline-block;
    padding: 4px 8px;
    background: rgba(245,158,11,0.13);
    color: #fbbf24;
    border: 1px solid rgba(245,158,11,0.3);
    border-radius: 20px;
    font-size: 10px;
    font-weight: bold;
    letter-spacing: 0.7px;
}

.player-status {
    font-size: 12px;
    font-weight: bold;
    white-space: nowrap;
}

.ready {
    color: #4ade80;
}

.not-ready {
    color: #fbbf24;
}

.waiting {
    color: var(--muted);
    text-align: center;
    padding: 15px;
    font-size: 14px;
}

/* STATUS MESSAGE */
.status-message {
    text-align: center;
    color: var(--muted);
    margin-top: 22px;
    line-height: 1.7;
    font-size: 13px;
    padding: 13px;
    background: rgba(8,13,27,0.4);
    border-radius: 10px;
}

.host-note {
    color: #c4b5fd;
    font-size: 12px;
    margin-top: 13px;
    text-align: center;
    line-height: 1.5;
}

/* ACTION BUTTONS */
.actions {
    display: flex;
    flex-direction: column;
    gap: 12px;
}

button {
    border: none;
    border-radius: 10px;
    padding: 14px;
    font-size: 14px;
    font-weight: bold;
    cursor: pointer;
    transition:
        transform 0.2s ease,
        filter 0.2s ease,
        box-shadow 0.2s ease;
}

button:disabled {
    opacity: 0.45;
    cursor: not-allowed;
    transform: none;
}

.ready-btn {
    background: linear-gradient(110deg, #15803d, #16a34a);
    color: white;
    box-shadow: 0 7px 20px rgba(22,163,74,0.15);
}

.ready-btn:hover:not(:disabled) {
    transform: translateY(-2px);
    filter: brightness(1.1);
}

.start-btn {
    background: linear-gradient(110deg, #7c3aed, #9333ea);
    color: white;
    box-shadow: 0 7px 20px rgba(124,58,237,0.2);
}

.start-btn:hover:not(:disabled) {
    transform: translateY(-2px);
    filter: brightness(1.1);
}

.leave-btn {
    background: rgba(71,85,105,0.7);
    border: 1px solid rgba(148,163,184,0.2);
    color: #e2e8f0;
}

.leave-btn:hover:not(:disabled) {
    background: #475569;
    transform: translateY(-2px);
}

/* CHANGE CATEGORY */
.change-category-btn {
    display: none;
    width: 100%;
    margin-top: 18px;
    background: linear-gradient(110deg, #2563eb, #3b82f6);
    color: white;
}

.change-category-btn:hover:not(:disabled) {
    transform: translateY(-2px);
    filter: brightness(1.1);
}

/* ERROR */
.error {
    display: none;
    background: rgba(127,29,29,0.35);
    border: 1px solid rgba(239,68,68,0.4);
    color: #fecaca;
    padding: 14px;
    border-radius: 10px;
    margin-bottom: 17px;
    font-size: 13px;
    line-height: 1.5;
    animation: messageEnter 0.3s ease both;
}

/* TOAST */
.toast {
    position: fixed;
    top: 20px;
    left: 50%;
    width: calc(100% - 30px);
    max-width: 460px;
    padding: 16px 20px;
    border-radius: 13px;
    background: rgba(30,41,59,0.97);
    border: 1px solid #64748b;
    border-left: 5px solid #8b5cf6;
    box-shadow: 0 15px 40px rgba(0,0,0,0.4);
    backdrop-filter: blur(15px);
    z-index: 99999;
    opacity: 0;
    visibility: hidden;
    pointer-events: none;
}

.toast.show {
    visibility: visible;
    pointer-events: auto;
    animation: toastEnter 0.4s cubic-bezier(0.2,0.8,0.2,1) forwards;
}

.toast.hide {
    visibility: visible;
    animation: toastOutro 0.35s ease forwards;
}

.toast h3 {
    color: #c4b5fd;
    font-size: 15px;
    margin-bottom: 6px;
}

.toast p {
    color: #e2e8f0;
    font-size: 13px;
    line-height: 1.6;
}

.toast.success-toast {
    border-color: #22c55e;
    border-left-color: #22c55e;
}

.toast.success-toast h3 {
    color: #4ade80;
}

.toast.warning-toast {
    border-color: #ef4444;
    border-left-color: #ef4444;
}

.toast.warning-toast h3 {
    color: #f87171;
}


/* =====================================
   TOP DISCONNECT ALERT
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

/* MODAL */
.modal-overlay {
    position: fixed;
    inset: 0;
    background: rgba(0,0,0,0.72);
    backdrop-filter: blur(5px);
    z-index: 100000;
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 20px;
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
    background: #17213a;
    border: 1px solid rgba(167,139,250,0.25);
    border-radius: 18px;
    padding: 27px;
    text-align: center;
    box-shadow: 0 25px 70px rgba(0,0,0,0.55);
    transform: translateY(25px) scale(0.94);
    opacity: 0;
    transition:
        transform 0.28s cubic-bezier(0.2,0.8,0.2,1),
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
    transform: translateY(18px) scale(0.96);
    opacity: 0;
}

.modal-icon {
    font-size: 38px;
    margin-bottom: 13px;
}

.modal-box h2 {
    color: #c4b5fd;
    font-size: 21px;
    margin-bottom: 10px;
}

.modal-box p {
    color: #cbd5e1;
    font-size: 13px;
    line-height: 1.7;
    margin-bottom: 22px;
    overflow-wrap: anywhere;
}

/* CATEGORY SELECT */
.modal-category-select {
    display: none;
    width: 100%;
    padding: 14px;
    margin: 5px 0 22px;
    background: #0c1427;
    color: white;
    border: 1px solid #475569;
    border-radius: 10px;
    font-size: 14px;
    outline: none;
}

.modal-category-select:focus {
    border-color: #a78bfa;
    box-shadow: 0 0 0 3px rgba(139,92,246,0.13);
}

.modal-category-select option {
    background: #0c1427;
    color: white;
}

.modal-buttons {
    display: flex;
    gap: 10px;
}

.modal-buttons button {
    flex: 1;
}

.modal-cancel {
    background: #475569;
    color: white;
}

.modal-confirm {
    background: linear-gradient(110deg, #7c3aed, #9333ea);
    color: white;
}

.modal-buttons button:hover {
    filter: brightness(1.12);
    transform: translateY(-2px);
}

/* ANIMATIONS */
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

@keyframes messageEnter {
    from {
        opacity: 0;
        transform: translateY(8px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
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

/* MOBILE */
@media(max-width: 600px) {
    body {
        padding: 15px 12px;
    }

    .container {
        margin-top: 15px;
    }

    .header {
        margin-bottom: 25px;
    }

    .header h1 {
        font-size: 27px;
    }

    .card {
        padding: 19px;
    }

    .group-info {
        grid-template-columns: 1fr;
        gap: 11px;
    }

    .info-box {
        padding: 15px 10px;
    }

    .group-id {
        font-size: 27px;
    }

    .player {
        padding: 13px;
    }

    .player-name {
        font-size: 13px;
    }

    .player-status {
        font-size: 11px;
    }

    .toast {
        top: 12px;
    }

    .modal-box {
        padding: 23px 19px;
    }
}

/* REDUCE MOTION */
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

<!-- CUSTOM TOAST -->

<div id="toast" class="toast">

    <h3 id="toastTitle"></h3>

    <p id="toastMessage"></p>

</div>


<!-- SERVER CONNECTION NOTIFICATION -->

<div class="disconnect-toast connection-lost" id="connectionToast">

    <div class="disconnect-toast-icon">!</div>

    <div>
        <div
            class="disconnect-toast-title"
            id="connectionToastTitle">

            Connection Lost

        </div>

        <div
            class="disconnect-toast-message"
            id="connectionToastMessage">

            Unable to connect to the server. Please wait...

        </div>
    </div>

</div>


<!-- CUSTOM MESSAGE BOX -->

<div id="modalOverlay" class="modal-overlay">

    <div class="modal-box">

        <div id="modalIcon" class="modal-icon">⚠️</div>

        <h2 id="modalTitle">Message</h2>

        <p id="modalMessage"></p>

        <select
            id="modalCategorySelect"
            class="modal-category-select">
        </select>

        <div class="modal-buttons" id="modalButtons">

            <button
                class="modal-cancel"
                id="modalCancel"
                onclick="closeModal()">

                Cancel

            </button>

            <button
                class="modal-confirm"
                id="modalConfirm">

                Continue

            </button>

        </div>

    </div>

</div>

<div class="container">

    <div class="header">

        <div class="top-label">MULTIPLAYER MODE</div>

        <h1>Multiplayer Waiting Room</h1>

        <p>Invite your friends, get ready, and start the challenge!</p>

    </div>

    <!-- GROUP INFORMATION -->

    <div class="card group-card">

        <div class="group-info">

            <div class="info-box">

                <div class="info-label">GROUP ID</div>

                <div class="info-value group-id" id="groupId">----</div>

                <button class="copy-btn" onclick="copyGroupId()">
                    Copy ID
                </button>

            </div>

            <div class="info-box">

                <div class="info-label">CATEGORY</div>

                <div class="info-value" id="category">Loading...</div>

            </div>

            <div class="info-box">

                <div class="info-label">PLAYERS</div>

                <div class="info-value" id="playerCount">0 / 5</div>

            </div>

        </div>

        <button
            class="change-category-btn"
            id="changeCategoryBtn"
            onclick="openCategoryModal()">

            ⚙️ Change Category

        </button>

    </div>

    <!-- PLAYERS -->

    <div class="card player-card">

        <h2 class="section-title">Players in Group</h2>

        <div class="player-list" id="playerList">

            <p class="waiting">Loading players...</p>

        </div>

        <div class="status-message" id="statusMessage">
            Connecting to group...
        </div>

        <div class="host-note" id="hostNote"></div>

    </div>

    <!-- ACTIONS -->

    <div class="card action-card">

        <div class="actions">

            <button
                class="ready-btn"
                id="readyBtn"
                onclick="toggleReady()"
                disabled>

                Ready

            </button>

            <button
                class="start-btn"
                id="startBtn"
                onclick="startGame()"
                style="display:none"
                disabled>

                Start Game

            </button>

            <button
                class="leave-btn"
                id="leaveBtn"
                onclick="leaveGroup()">

                Leave Group

            </button>

        </div>

    </div>

</div>

<script>

// ============================================
// SESSION
// ============================================

const groupId = sessionStorage.getItem("mpGroupId");

const playerToken = sessionStorage.getItem("mpPlayerToken");

const playerName = sessionStorage.getItem("mpPlayerName");

let currentReady = false;

let isHost = false;

let currentRoom = null;

let polling = false;

let gameOpened = false;

let groupClosed = false;

let roomTimer = null;

let multiplayerHeartbeatTimer = null;

let currentCategory = null;

let toastTimer = null;

let toastOutroTimer = null;

let modalCallback = null;

let modalCloseTimer = null;

let connectionFailureCount = 0;
let connectionCheckInProgress = false;
let connectionMonitorTimer = null;
let serverConnectionLost = false;

// ============================================
// CHECK SESSION
// ============================================

if (!groupId || !playerToken || !playerName) {

    sessionStorage.setItem(
        "mpRoomMessage",
        "Your multiplayer session was not found."
    );

    window.location.replace("/multiplayer");

}


// ============================================
// CLEAR SESSION
// ============================================

function clearMultiplayerSession() {

    sessionStorage.removeItem("mpGroupId");
    sessionStorage.removeItem("mpPlayerToken");
    sessionStorage.removeItem("mpPlayerName");
    sessionStorage.removeItem("mpIsHost");
    sessionStorage.removeItem("mpQuestions");
    sessionStorage.removeItem("mpTimeLimit");

}

function showAlert(message) {
    const title = document.getElementById("connectionToastTitle");
    const messageElement =
        document.getElementById("connectionToastMessage");

    title.textContent = "Notice";
    messageElement.textContent = message;

    const alertBox = document.getElementById("connectionToast");

    alertBox.classList.remove("hide");
    alertBox.classList.add("show");
}

// ============================================
// CUSTOM TOAST
// ============================================

function showToast(title, message, type, duration) {

    const toast = document.getElementById("toast");

    document.getElementById("toastTitle").textContent = title;

    document.getElementById("toastMessage").textContent = message;

    clearTimeout(toastTimer);
    clearTimeout(toastOutroTimer);

    toast.classList.remove("show", "hide");

    toast.className = "toast";

    if (type === "success") {
        toast.classList.add("success-toast");
    }

    if (type === "warning") {
        toast.classList.add("warning-toast");
    }

    void toast.offsetWidth;

    toast.classList.add("show");

    toastTimer = setTimeout(function() {

        toast.classList.remove("show");
        toast.classList.add("hide");

        toastOutroTimer = setTimeout(function() {

            toast.classList.remove("hide");

        }, 400);

    }, duration || 3000);

}


 // ============================================
// SERVER CONNECTION ALERT
// ============================================

function showServerDisconnectNotification() {

    const toast = document.getElementById("connectionToast");

    document.getElementById("connectionToastTitle").textContent =
        "Connection Lost";

    document.getElementById("connectionToastMessage").textContent =
        "Unable to connect to the quiz server. Please check your connection.";

    toast.classList.remove("connection-restored");
    toast.classList.add("connection-lost");
    toast.querySelector(".disconnect-toast-icon").textContent = "!";
    toast.classList.remove("hide");

    void toast.offsetWidth;

    toast.classList.add("show");

}

function hideServerDisconnectNotification() {

    const toast = document.getElementById("connectionToast");

    toast.classList.remove("show");

    toast.classList.add("hide");

    setTimeout(function() {

        toast.classList.remove("hide");

    }, 350);

}


// ============================================
// SERVER CONNECTION MONITOR
// ============================================

async function checkServerConnection() {

    if (
        connectionCheckInProgress ||
        groupClosed ||
        gameOpened
    ) {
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
            throw new Error("Server unavailable.");
        }

        // Server connection restored.

        connectionFailureCount = 0;

        if (serverConnectionLost) {

            serverConnectionLost = false;

            hideServerDisconnectNotification();

            // Save the reconnection event for MultiplayerFrame.

            sessionStorage.setItem(
                "mpServerConnectionLost",
                "1"
            );

        }

        // Resume room polling and heartbeat.

        if (roomTimer === null) {

            roomTimer = setInterval(function() {

                if (!gameOpened && !groupClosed) {
                    loadRoom();
                }

            }, 1500);

        }

        if (multiplayerHeartbeatTimer === null) {

            multiplayerHeartbeatTimer = setInterval(
                sendMultiplayerHeartbeat,
                5000
            );

        }

        sendMultiplayerHeartbeat();

        loadRoom();

    } catch (error) {

        connectionFailureCount++;

        console.log(
            "Server connection failed:",
            connectionFailureCount
        );

        // Require two consecutive failures.

        if (
            connectionFailureCount >= 2 &&
            !serverConnectionLost
        ) {

            serverConnectionLost = true;

            showServerDisconnectNotification();

            // Stop room requests while server is offline.

            if (roomTimer !== null) {
                clearInterval(roomTimer);
                roomTimer = null;
            }

            if (multiplayerHeartbeatTimer !== null) {
                clearInterval(multiplayerHeartbeatTimer);
                multiplayerHeartbeatTimer = null;
            }

        }

    } finally {

        if (timeoutId !== null) {
            clearTimeout(timeoutId);
        }

        connectionCheckInProgress = false;

    }

}


// ============================================
// START SERVER CONNECTION MONITOR
// ============================================

function startConnectionMonitor() {

    if (connectionMonitorTimer !== null) {
        clearInterval(connectionMonitorTimer);
    }

    checkServerConnection();

    connectionMonitorTimer = setInterval(
        checkServerConnection,
        3000
    );

}

// ============================================
// CUSTOM MODAL
// ============================================

function showModal(title, message, icon, confirmText, callback) {

    const select =
        document.getElementById("modalCategorySelect");

    select.style.display = "none";

    document.getElementById("modalTitle").textContent = title;

    document.getElementById("modalMessage").textContent = message;

    document.getElementById("modalIcon").textContent =
        icon || "⚠️";

    document.getElementById("modalConfirm").textContent =
        confirmText || "Continue";

    document.getElementById("modalOverlay").classList.remove("closing");

    document.getElementById("modalOverlay").classList.add("show");

    modalCallback = callback || null;

    document.getElementById("modalButtons").style.display = "flex";

    document.getElementById("modalCancel").style.display = "block";

    document.getElementById("modalConfirm").onclick = function() {

        const action = modalCallback;

        closeModal();

        if (action) {
            action();
        }

    };

}


// ============================================
// CLOSE MODAL WITH OUTRO
// ============================================

function closeModal() {

    const overlay = document.getElementById("modalOverlay");

    if (!overlay.classList.contains("show")) return;

    overlay.classList.remove("show");

    overlay.classList.add("closing");

    clearTimeout(modalCloseTimer);

    modalCloseTimer = setTimeout(function() {

        overlay.classList.remove("closing");

        document.getElementById("modalCategorySelect").style.display =
            "none";

    }, 300);

    modalCallback = null;

}


// CLOSE WHEN CLICKING OUTSIDE

document.getElementById("modalOverlay").addEventListener(
    "click",
    function(event) {

        if (event.target === this) {
            closeModal();
        }

    }
);


// ============================================
// HOST LEFT / GROUP CLOSED
// ============================================

function handleGroupClosed() {

    if (groupClosed) return;

    groupClosed = true;

    // Stop room polling.
    if (roomTimer !== null) {
        clearInterval(roomTimer);
        roomTimer = null;
    }

    // Stop multiplayer heartbeat.
    if (multiplayerHeartbeatTimer !== null) {
        clearInterval(multiplayerHeartbeatTimer);
        multiplayerHeartbeatTimer = null;
    }

    // Stop connection monitoring.
    if (connectionMonitorTimer !== null) {
        clearInterval(connectionMonitorTimer);
        connectionMonitorTimer = null;
    }

    // Disable room buttons.
    document.getElementById("readyBtn").disabled = true;
    document.getElementById("startBtn").disabled = true;
    document.getElementById("leaveBtn").disabled = true;

    // Save host disconnection message.
    sessionStorage.setItem(
        "mpHostDisconnected",
        "The host has left the group. The multiplayer room has been closed."
    );

    // Clear multiplayer session.
    clearMultiplayerSession();

    // Redirect to multiplayer page.
    window.location.replace("/multiplayer");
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
// COPY GROUP ID
// ============================================

async function copyGroupId() {

    try {

        await navigator.clipboard.writeText(groupId);

        showToast(
            "Copied!",
            "Group ID " + groupId + " copied successfully.",
            "success",
            3000
        );

    } catch (error) {

        showToast(
            "Copy Failed",
            "Unable to copy Group ID. Please copy it manually.",
            "warning",
            3000
        );

    }

}


// ============================================
// LOAD CATEGORIES
// ============================================

async function loadCategories() {

    const select =
        document.getElementById("modalCategorySelect");

    try {

        const response = await fetch("/api/categories");

        if (!response.ok) {
            throw new Error("Unable to load categories.");
        }

        const categories = await response.json();

        select.innerHTML = "";

        const randomOption = document.createElement("option");

        randomOption.value = "ALL";
        randomOption.textContent = "Random Challenge";

        select.appendChild(randomOption);

        categories.forEach(category => {

            if (!category || category === "ALL") {
                return;
            }

            const option = document.createElement("option");

            option.value = category;
            option.textContent = category;

            select.appendChild(option);

        });

        if (currentCategory) {
            select.value = currentCategory;
        }

    } catch (error) {

        select.innerHTML =
            '<option value="">Unable to load categories</option>';

        console.error(error);

    }

}


// ============================================
// LOAD ROOM
// ============================================

async function loadRoom() {

    if (
        polling ||
        gameOpened ||
        groupClosed ||
        serverConnectionLost
    ) {
        return;
    }

    polling = true;

    try {

        const params = new URLSearchParams({
            groupId: groupId,
            token: playerToken
        });

        const response = await fetch(
            "/api/multiplayer/room?" + params.toString()
        );

        const data = await response.json();

        if (response.status === 404) {
            handleGroupClosed();
            return;
        }

        if (!response.ok) {

            const errorMessage =
                data.error || "Unable to load group.";

            if (
                errorMessage.toLowerCase().includes("group not found") ||
                errorMessage.toLowerCase().includes("room not found") ||
                errorMessage.toLowerCase().includes("group closed")
            ) {
                handleGroupClosed();
                return;
            }

            throw new Error(errorMessage);
        }

        currentRoom = data;

        isHost = data.isHost === true;

        currentReady = data.isReady === true;

        const receivedCategory = data.category || "Unknown";

        if (currentCategory === null) {

            currentCategory = receivedCategory;

        } else if (receivedCategory !== currentCategory) {

            currentCategory = receivedCategory;

            showToast(
                "Category Changed",
                "The host changed the quiz category to " +
                    receivedCategory + ".",
                "success",
                4000
            );
        }

        renderRoom(data);

        if (data.status === "PLAYING") {

            if (
                Array.isArray(data.questions) &&
                data.questions.length > 0
            ) {

                openMultiplayerQuiz(data.questions);

            } else {

                showAlert(
                    "Game started, but questions were not received. " +
                    "Please check the room API in Server.java."
                );
            }
        }

        if (data.status === "FINISHED") {

            document.getElementById("statusMessage").textContent =
                "This group has finished.";
        }

    } catch (error) {

        if (!serverConnectionLost && !groupClosed) {
            console.error("Unable to load room:", error);
            showAlert(error.message);
        }

    } finally {

        polling = false;
    }
}


// ============================================
// RENDER ROOM
// ============================================

function renderRoom(data) {

    document.getElementById("groupId").textContent =
        data.groupId || groupId;

    document.getElementById("category").textContent =
        data.category || "Unknown";

    const players = Array.isArray(data.players)
        ? data.players
        : [];

    document.getElementById("playerCount").textContent =
        players.length + " / " + Number(data.maxPlayers || 5);

    renderPlayers(players);

    const readyBtn = document.getElementById("readyBtn");

    const startBtn = document.getElementById("startBtn");

    const statusMessage =
        document.getElementById("statusMessage");

    const hostNote =
        document.getElementById("hostNote");

    const categoryButton =
        document.getElementById("changeCategoryBtn");

    readyBtn.disabled = false;

    readyBtn.textContent =
        currentReady ? "Not Ready" : "Ready";

    readyBtn.style.display = "block";

    if (isHost) {

        categoryButton.style.display = "block";

        startBtn.style.display = "block";

        const everyoneReady =
            players.length >= 2 &&
            players.every(player => player.ready === true);

        startBtn.disabled = !everyoneReady;

        hostNote.textContent =
            "You are the host. You can change the category before starting.";

    } else {

        categoryButton.style.display = "none";

        startBtn.style.display = "none";

        hostNote.textContent =
            "Waiting for the host to start the game.";

    }

    if (data.status === "PLAYING") {

        readyBtn.style.display = "none";
        startBtn.style.display = "none";
        categoryButton.style.display = "none";

        statusMessage.textContent = "The game is starting...";

    } else if (data.status === "FINISHED") {

        readyBtn.style.display = "none";
        startBtn.style.display = "none";
        categoryButton.style.display = "none";

        statusMessage.textContent = "The game has finished.";

    } else if (players.length < 2) {

        statusMessage.textContent =
            "Waiting for at least one more player to join.";

    } else if (players.every(player => player.ready === true)) {

        statusMessage.textContent =
            "Everyone is ready! The host can start the game.";

    } else {

        statusMessage.textContent =
            "Waiting for all players to become ready.";

    }

}


// ============================================
// RENDER PLAYERS
// ============================================

function renderPlayers(players) {

    const list = document.getElementById("playerList");

    if (players.length === 0) {
        list.innerHTML =
            '<p class="waiting">No players in this group.</p>';
        return;
    }

    list.innerHTML = players.map(function(player, index) {

        const isMe =
            String(player.name).trim().toLowerCase() ===
            String(playerName).trim().toLowerCase();

        const playerClass = isMe ? "player me" : "player";

        const youBadge = isMe
            ? '<span class="you-badge">YOU</span>'
            : "";

        const role = player.host
            ? '<span class="player-role">HOST</span>'
            : "";

        let statusText = "Not Ready";
        let statusClass = "not-ready";

        if (player.finished) {
            statusText = "Finished";
            statusClass = "ready";

        } else if (player.ready) {
            statusText = "Ready";
            statusClass = "ready";
        }

        return `
            <div class="${playerClass}"
                 style="animation-delay:${index * 0.3}s">

                <div class="player-name">
                    ${escapeHtml(player.name)}
                    ${youBadge}
                    ${role}
                </div>

                <div class="player-status ${statusClass}">
                    ${statusText}
                </div>

            </div>
        `;

    }).join("");
}


// ============================================
// OPEN CATEGORY MESSAGE BOX
// ============================================

function openCategoryModal() {

    if (!isHost || groupClosed || gameOpened) return;

    const select =
        document.getElementById("modalCategorySelect");

    if (select.options.length === 0) {

        showToast(
            "Loading Categories",
            "Please wait while categories are loading.",
            "warning",
            3000
        );

        loadCategories();

        return;

    }

    select.value = currentCategory || "ALL";

    document.getElementById("modalTitle").textContent =
        "Change Quiz Category";

    document.getElementById("modalMessage").textContent =
        "Choose a new category for everyone in this group.";

    document.getElementById("modalIcon").textContent = "📚";

    select.style.display = "block";

    document.getElementById("modalButtons").style.display = "flex";

    document.getElementById("modalCancel").style.display = "block";

    const confirmButton =
        document.getElementById("modalConfirm");

    confirmButton.textContent = "Change";

    modalCallback = changeCategory;

    confirmButton.onclick = function() {

        const action = modalCallback;

        if (action) {
            action();
        }

    };

    const overlay = document.getElementById("modalOverlay");

    overlay.classList.remove("closing");

    overlay.classList.add("show");

}


// ============================================
// CHANGE CATEGORY
// ============================================

async function changeCategory() {

    if (!isHost || groupClosed || gameOpened) return;

    const select =
        document.getElementById("modalCategorySelect");

    const button =
        document.getElementById("changeCategoryBtn");

    const selectedCategory = select.value;

    if (!selectedCategory) {

        showToast(
            "Select Category",
            "Please select a quiz category.",
            "warning",
            3000
        );

        return;

    }

    if (selectedCategory === currentCategory) {

        closeModal();

        showToast(
            "No Change",
            "This category is already selected.",
            "warning",
            3000
        );

        return;

    }

    closeModal();

    button.disabled = true;

    button.textContent = "Changing...";

    try {

        const response = await fetch(
            "/api/multiplayer/category",
            {
                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({
                    groupId: groupId,
                    playerToken: playerToken,
                    category: selectedCategory
                })

            }
        );

        const data = await response.json();

        if (response.status === 404) {

            handleGroupClosed();
            return;

        }

        if (!response.ok) {

            throw new Error(
                data.error || "Unable to change category."
            );

        }

        currentCategory = selectedCategory;

        if (currentRoom) {
            currentRoom.category = selectedCategory;
        }

        document.getElementById("category").textContent =
            selectedCategory;

        showToast(
            "Category Updated",
            "The quiz category is now " + selectedCategory + ".",
            "success",
            4000
        );

    } catch (error) {

        showToast(
            "Category Change Failed",
            error.message,
            "warning",
            4000
        );

    } finally {

        button.disabled = false;

        button.textContent = "⚙️ Change Category";

    }

}


// ============================================
// READY / NOT READY
// ============================================

async function toggleReady() {

    if (groupClosed) return;

    const button = document.getElementById("readyBtn");

    button.disabled = true;

    try {

        const response = await fetch(
            "/api/multiplayer/ready",
            {
                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({
                    groupId: groupId,
                    playerToken: playerToken,
                    ready: !currentReady
                })

            }
        );

        const data = await response.json();

        if (response.status === 404) {

            handleGroupClosed();
            return;

        }

        if (!response.ok) {

            throw new Error(
                data.error || "Unable to update ready status."
            );

        }

        currentReady = !currentReady;

        await loadRoom();

    } catch (error) {

        showAlert(error.message);

    } finally {

        if (!groupClosed) {
            button.disabled = false;
        }

    }

}


// ============================================
// START GAME
// ============================================

async function startGame() {

    if (!isHost || groupClosed) return;

    if (!currentRoom || !Array.isArray(currentRoom.players)) {

        showAlert("Unable to check player status.");

        return;

    }

    const everyoneReady =
        currentRoom.players.length >= 2 &&
        currentRoom.players.every(player => player.ready === true);

    if (!everyoneReady) {

        showAlert("Everyone must be ready before starting.");

        return;

    }

    const button = document.getElementById("startBtn");

    button.disabled = true;

    button.textContent = "Starting Game...";

    try {

        const response = await fetch(
            "/api/multiplayer/start",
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

        if (response.status === 404) {

            handleGroupClosed();
            return;

        }

        if (!response.ok) {

            throw new Error(
                data.error || "Unable to start game."
            );

        }

        await loadRoom();

    } catch (error) {

        showAlert(error.message);

        button.textContent = "Start Game";

        button.disabled = false;

    }

}


// ============================================
// OPEN MULTIPLAYER QUIZ
// ============================================

function openMultiplayerQuiz(questions) {

    if (gameOpened || groupClosed) return;

    gameOpened = true;

    if (roomTimer !== null) {
        clearInterval(roomTimer);
        roomTimer = null;
    }

    if (multiplayerHeartbeatTimer !== null) {
        clearInterval(multiplayerHeartbeatTimer);
        multiplayerHeartbeatTimer = null;
    }

    if (connectionMonitorTimer !== null) {
        clearInterval(connectionMonitorTimer);
        connectionMonitorTimer = null;
    }

    sessionStorage.setItem(
        "mpQuestions",
        JSON.stringify(questions)
    );

    sessionStorage.setItem("mpTimeLimit", "10");

    window.location.href = "/multiplayer-quiz";
}


// ============================================
// LEAVE GROUP
// ============================================

function leaveGroup() {

    if (groupClosed) return;

    showModal(
        "Leave Group?",
        "Are you sure you want to leave this multiplayer group?",
        "🚪",
        "Leave Group",
        confirmLeaveGroup
    );

}


async function confirmLeaveGroup() {

    const button = document.getElementById("leaveBtn");

    button.disabled = true;

    button.textContent = "Leaving...";

    try {

        const response = await fetch(
            "/api/multiplayer/leave",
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

        if (!response.ok) {

            throw new Error(
                data.error || "Unable to leave group."
            );

        }

        if (roomTimer !== null) {
            clearInterval(roomTimer);
        }

        if (multiplayerHeartbeatTimer !== null) {
            clearInterval(multiplayerHeartbeatTimer);
        }

        clearMultiplayerSession();

        window.location.replace("/multiplayer");

    } catch (error) {

        showAlert(error.message);

        button.disabled = false;

        button.textContent = "Leave Group";

    }

}


// ============================================
// MULTIPLAYER HEARTBEAT
// ============================================

async function sendMultiplayerHeartbeat() {

    if (groupClosed || gameOpened) return;

    if (!groupId || !playerToken) return;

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

        if (response.status === 404 || response.status === 403) {
            handleGroupClosed();
        }

    } catch (error) {

        console.log(
            "Heartbeat connection temporarily unavailable."
        );

    }

}


// ============================================
// INITIALIZE
// ============================================

if (groupId && playerToken && playerName) {

    loadCategories();

    loadRoom();

    roomTimer = setInterval(function() {

        if (!gameOpened && !groupClosed) {
            loadRoom();
        }

    }, 1500);

    multiplayerHeartbeatTimer = setInterval(
        sendMultiplayerHeartbeat,
        5000
    );

    sendMultiplayerHeartbeat();

    // Start server connection monitoring
    startConnectionMonitor();

}
</script>

</body>
</html>

""".replace("<!-- DISCONNECT_TOAST_STYLES -->",
            DisconnectToastStyle.getCss());

    }

}
