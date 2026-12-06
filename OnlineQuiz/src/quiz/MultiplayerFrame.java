
package quiz;

public class MultiplayerFrame {

    public static String getHtml() {

        return """

<!DOCTYPE html>
<html lang="en">

<head>

<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>Multiplayer Quiz</title>

<style>

* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

:root {
    --bg: #080d1b;
    --card: rgba(23, 33, 58, 0.88);
    --border: rgba(148, 163, 184, 0.16);
    --text: #f8fafc;
    --muted: #94a3b8;
    --purple: #8b5cf6;
    --blue: #3b82f6;
}

body {
    min-height: 100vh;
    font-family: Arial, sans-serif;
    background:
        radial-gradient(circle at 15% 15%, rgba(124,58,237,0.16), transparent 35%),
        radial-gradient(circle at 85% 80%, rgba(37,99,235,0.15), transparent 35%),
        var(--bg);
    color: var(--text);
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 30px 20px;
    overflow-x: hidden;
}

/* BACKGROUND GLOW */

.background-glow {
    position: fixed;
    width: 350px;
    height: 350px;
    border-radius: 50%;
    filter: blur(100px);
    opacity: 0.18;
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
    bottom: -150px;
    right: -100px;
    animation-delay: 2s;
}

@keyframes glowFloat {
    from {
        transform: translate(0, 0);
    }
    to {
        transform: translate(35px, 40px);
    }
}

/* MAIN CONTAINER */

.container {
    width: 100%;
    max-width: 950px;
    position: relative;
    z-index: 1;
}

/* HEADER */

.header {
    text-align: center;
    margin-bottom: 42px;
    animation: headerEnter 0.8s ease both;
}

.header .top-label {
    display: inline-block;
    color: #c4b5fd;
    background: rgba(139,92,246,0.12);
    border: 1px solid rgba(139,92,246,0.25);
    border-radius: 30px;
    padding: 8px 16px;
    font-size: 12px;
    font-weight: bold;
    letter-spacing: 2px;
    margin-bottom: 18px;
}

.header h1 {
    font-size: clamp(30px, 5vw, 43px);
    font-weight: 800;
    letter-spacing: -1px;
    margin-bottom: 12px;
    background: linear-gradient(110deg, #ffffff, #c4b5fd, #93c5fd);
    background-clip: text;
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
}

.header p {
    color: var(--muted);
    font-size: 15px;
    line-height: 1.6;
}

/* CARDS */

.cards {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 24px;
}

.card {
    position: relative;
    overflow: hidden;
    background: var(--card);
    border: 1px solid var(--border);
    border-radius: 22px;
    padding: 32px;
    box-shadow: 0 18px 50px rgba(0,0,0,0.25);
    backdrop-filter: blur(14px);
    opacity: 0;
    animation: cardEnter 0.75s ease forwards;
    transition:
        transform 0.3s ease,
        border-color 0.3s ease,
        box-shadow 0.3s ease;
}

.card:nth-child(1) {
    animation-delay: 0.15s;
}

.card:nth-child(2) {
    animation-delay: 0.3s;
}

.card::before {
    content: "";
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 3px;
    background: linear-gradient(90deg, #8b5cf6, #3b82f6);
}

.card:hover {
    transform: translateY(-6px);
    border-color: rgba(139,92,246,0.5);
    box-shadow: 0 25px 55px rgba(0,0,0,0.35);
}

.card h2 {
    font-size: 23px;
    margin-bottom: 10px;
}

.card p.description {
    color: var(--muted);
    font-size: 14px;
    line-height: 1.7;
    margin-bottom: 28px;
    min-height: 48px;
}

/* FORM */

.form-group {
    margin-bottom: 20px;
}

label {
    display: block;
    margin-bottom: 9px;
    color: #cbd5e1;
    font-size: 13px;
    font-weight: bold;
}

input,
select {
    width: 100%;
    padding: 14px 15px;
    border-radius: 11px;
    border: 1px solid #334155;
    background: #0c1427;
    color: white;
    outline: none;
    font-size: 14px;
    transition: 0.25s ease;
}

input::placeholder {
    color: #64748b;
}

input:focus,
select:focus {
    border-color: #8b5cf6;
    box-shadow: 0 0 0 3px rgba(139,92,246,0.14);
}

select option {
    background: #0c1427;
    color: white;
}

/* BUTTONS */

button {
    width: 100%;
    padding: 15px;
    border: none;
    border-radius: 11px;
    font-size: 14px;
    font-weight: bold;
    cursor: pointer;
    transition:
        transform 0.2s ease,
        filter 0.2s ease,
        box-shadow 0.2s ease;
}

button:disabled {
    opacity: 0.55;
    cursor: not-allowed;
    transform: none;
}

.create-btn {
    color: white;
    background: linear-gradient(110deg, #7c3aed, #9333ea);
    box-shadow: 0 8px 22px rgba(124,58,237,0.22);
}

.create-btn:hover:not(:disabled) {
    transform: translateY(-2px);
    filter: brightness(1.12);
    box-shadow: 0 12px 25px rgba(124,58,237,0.35);
}

.join-btn {
    color: white;
    background: linear-gradient(110deg, #2563eb, #3b82f6);
    box-shadow: 0 8px 22px rgba(37,99,235,0.22);
}

.join-btn:hover:not(:disabled) {
    transform: translateY(-2px);
    filter: brightness(1.12);
    box-shadow: 0 12px 25px rgba(37,99,235,0.35);
}

/* INLINE FORM MESSAGES */

.message {
    display: none;
    padding: 13px 15px;
    margin-top: 16px;
    border-radius: 10px;
    font-size: 13px;
    line-height: 1.5;
}

.error {
    display: block;
    background: rgba(127,29,29,0.35);
    border: 1px solid rgba(239,68,68,0.35);
    color: #fecaca;
    animation: messageEnter 0.3s ease both;
}

.success {
    display: block;
    background: rgba(20,83,45,0.35);
    border: 1px solid rgba(34,197,94,0.3);
    color: #bbf7d0;
    animation: messageEnter 0.3s ease both;
}

/* BACK BUTTON */

.back-btn {
    display: block;
    width: auto;
    min-width: 180px;
    margin: 30px auto 0;
    padding: 13px 22px;
    background: rgba(51,65,85,0.55);
    border: 1px solid rgba(148,163,184,0.2);
    color: #cbd5e1;
    animation: fadeUp 0.7s ease 0.5s both;
}

.back-btn:hover {
    background: rgba(71,85,105,0.7);
    color: white;
    transform: translateY(-2px);
}

/* FOOTER */

.footer {
    text-align: center;
    margin-top: 30px;
    color: #64748b;
    font-size: 12px;
    letter-spacing: 0.5px;
    animation: fadeUp 0.7s ease 0.6s both;
}

/* HOST DISCONNECTED ALERT */

.disconnect-toast {
    position: fixed;
    top: 20px;
    left: 50%;
    width: calc(100% - 30px);
    max-width: 460px;
    background: rgba(30,41,59,0.97);
    border: 1px solid rgba(239,68,68,0.45);
    border-left: 5px solid #ef4444;
    border-radius: 14px;
    padding: 17px 20px;
    box-shadow: 0 15px 45px rgba(0,0,0,0.45);
    backdrop-filter: blur(15px);
    z-index: 99999;
    opacity: 0;
    visibility: hidden;
    pointer-events: none;
}

.disconnect-toast.show {
    visibility: visible;
    pointer-events: auto;
    animation: toastEnter 0.45s cubic-bezier(0.2, 0.8, 0.2, 1) forwards;
}

.disconnect-toast.hide {
    visibility: visible;
    animation: toastOutro 0.4s ease forwards;
}

.disconnect-toast h3 {
    color: #f87171;
    font-size: 16px;
    margin-bottom: 7px;
    display: flex;
    align-items: center;
    gap: 9px;
}

.disconnect-toast h3::before {
    content: "!";
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 23px;
    height: 23px;
    border-radius: 50%;
    background: rgba(239,68,68,0.18);
    border: 1px solid rgba(239,68,68,0.4);
    font-size: 14px;
}

.disconnect-toast p {
    color: #e2e8f0;
    font-size: 13px;
    line-height: 1.6;
}

.host-disconnect-toast {
    top: 20px;
    transition: top 0.3s ease;
}

.host-disconnect-toast.below-connection {
    top: 120px;
}

/* =====================================
   CONNECTION RESTORED - GREEN
===================================== */

.disconnect-toast.connection-restored {
    border-color: rgba(34,197,94,0.55);
    border-left-color: #22c55e;
}

.disconnect-toast.connection-restored h3 {
    color: #4ade80;
}

.disconnect-toast.connection-restored h3::before {
    content: "✓";
    background: rgba(34,197,94,0.18);
    border-color: rgba(34,197,94,0.4);
}

@keyframes toastEnter {
    0% {
        opacity: 0;
        transform: translate(-50%, -35px) scale(0.96);
    }
    70% {
        opacity: 1;
        transform: translate(-50%, 5px) scale(1.01);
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

/* PAGE ANIMATIONS */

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
        transform: translateY(35px) scale(0.97);
    }
    to {
        opacity: 1;
        transform: translateY(0) scale(1);
    }
}

@keyframes fadeUp {
    from {
        opacity: 0;
        transform: translateY(18px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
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

/* MOBILE */

@media(max-width: 700px) {

    body {
        padding: 25px 15px;
        align-items: flex-start;
    }

    .container {
        margin-top: 15px;
    }

    .header {
        margin-bottom: 30px;
    }

    .cards {
        grid-template-columns: 1fr;
        gap: 20px;
    }

    .card {
        padding: 25px 22px;
    }

    .card p.description {
        min-height: auto;
    }

    .disconnect-toast {
        top: 12px;
    }

    .back-btn {
        margin-top: 25px;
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

<!-- HOST DISCONNECTED NOTIFICATION -->

<div id="disconnectToast" class="disconnect-toast connection-lost">
    <div class="disconnect-toast-icon" id="disconnectIcon">!</div>
    <div>
        <div class="disconnect-toast-title" id="disconnectTitle">
            Host Disconnected
        </div>
        <div class="disconnect-toast-message" id="disconnectMessage"></div>
    </div>

</div>

<div id="hostDisconnectToast"
     class="disconnect-toast connection-lost host-disconnect-toast">
    <div class="disconnect-toast-icon" id="hostDisconnectIcon">!</div>
    <div>
        <div class="disconnect-toast-title" id="hostDisconnectTitle">
            Host Disconnected
        </div>
        <div class="disconnect-toast-message" id="hostDisconnectMessage"></div>
    </div>
</div>

<div class="container">

    <div class="header">

        <div class="top-label">MULTIPLAYER MODE</div>

        <h1>Multiplayer Quiz</h1>

        <p>
            Challenge your friends, test your knowledge,
            and compete together!
        </p>

    </div>

    <div class="cards">

        <!-- CREATE GROUP -->

        <div class="card">

            <h2>🎮 Create Group</h2>

            <p class="description">
                Start a new quiz room and invite your friends
                using your four-digit Group ID.
            </p>

            <form id="createForm">

                <div class="form-group">

                    <label for="createName">
                        Your Name
                    </label>

                    <input
                        type="text"
                        id="createName"
                        placeholder="Enter your name"
                        maxlength="100"
                        required
                    >

                </div>

                <div class="form-group">

                    <label for="createCategory">
                        Quiz Category
                    </label>

                    <select id="createCategory" required>

                        <option value="">
                            Loading categories...
                        </option>

                    </select>

                </div>

                <button
                    type="submit"
                    class="create-btn"
                    id="createBtn"
                >
                    Create Group
                </button>

                <div id="createMessage" class="message"></div>

            </form>

        </div>

        <!-- JOIN GROUP -->

        <div class="card">

            <h2>👥 Join Group</h2>

            <p class="description">
                Already have a Group ID?
                Enter it below to join your friends.
            </p>

            <form id="joinForm">

                <div class="form-group">

                    <label for="joinName">
                        Your Name
                    </label>

                    <input
                        type="text"
                        id="joinName"
                        placeholder="Enter your name"
                        maxlength="100"
                        required
                    >

                </div>

                <div class="form-group">

                    <label for="groupId">
                        Group ID
                    </label>

                    <input
                        type="text"
                        id="groupId"
                        placeholder="Example: 1234"
                        maxlength="4"
                        inputmode="numeric"
                        pattern="[0-9]{4}"
                        required
                    >

                </div>

                <button
                    type="submit"
                    class="join-btn"
                    id="joinBtn"
                >
                    Join Group
                </button>

                <div id="joinMessage" class="message"></div>

            </form>

        </div>

    </div>

    <button class="back-btn" onclick="goHome()">
        Back to Home
    </button>

    <div class="footer">
        Online Quiz System | Multiplayer Mode
    </div>

</div>

<script>

// ============================================
// LOAD CATEGORIES
// ============================================

async function loadCategories() {

    const select = document.getElementById("createCategory");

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

    } catch (error) {

        select.innerHTML =
            '<option value="">Unable to load categories</option>';

        console.error(error);

    }

}


// ============================================
// DISPLAY FORM MESSAGE
// ============================================

function showMessage(elementId, message, type) {

    const element = document.getElementById(elementId);

    element.textContent = message;

    element.className = "message " + type;

}


// ============================================
// NOTIFICATION SYSTEM
// ============================================

let disconnectToastTimer = null;
let disconnectOutroTimer = null;

let hostDisconnectToastTimer = null;
let hostDisconnectOutroTimer = null;
const disconnectToast =
    document.getElementById("disconnectToast");


// ============================================
// SHOW TOP NOTIFICATION
// ============================================

function showTopNotification(
    title,
    message,
    type = "error",
    persistent = false
) {

    clearTimeout(disconnectToastTimer);
    clearTimeout(disconnectOutroTimer);

    document.getElementById("disconnectTitle").textContent = title;
    document.getElementById("disconnectMessage").textContent = message;

    disconnectToast.classList.remove(
        "connection-lost",
        "connection-restored"
    );

    if (type === "success") {
        disconnectToast.classList.add("connection-restored");
        document.getElementById("disconnectIcon").textContent = "✓";
    } else {
        disconnectToast.classList.add("connection-lost");
        document.getElementById("disconnectIcon").textContent = "!";
    }

    // Restart entrance animation.
    disconnectToast.classList.remove("show", "hide");

    void disconnectToast.offsetWidth;

    disconnectToast.classList.add("show");

    // Move host notification below connection notification.
    updateHostNotificationPosition();

    // Persistent notification.
    if (persistent) {
        return;
    }

    // Automatically hide after 5 seconds.
    disconnectToastTimer = setTimeout(function() {

        disconnectToast.classList.remove("show");
        disconnectToast.classList.add("hide");

        disconnectOutroTimer = setTimeout(function() {

            disconnectToast.classList.remove("hide");

            // Move host notification back if connection toast disappears.
            updateHostNotificationPosition();

        }, 450);

    }, 5000);

}


// ============================================
// HOST DISCONNECTED NOTIFICATION
// ============================================

function showHostDisconnectedNotification(message) {

    const toast = document.getElementById("hostDisconnectToast");

    document.getElementById("hostDisconnectTitle").textContent =
        "Host Disconnected";

    document.getElementById("hostDisconnectMessage").textContent =
        message;
    document.getElementById("hostDisconnectIcon").textContent = "!";

    clearTimeout(hostDisconnectToastTimer);
    clearTimeout(hostDisconnectOutroTimer);

    toast.classList.remove("show", "hide");

    void toast.offsetWidth;

    toast.classList.add("show");

    // Adjust position immediately.
    updateHostNotificationPosition();

    hostDisconnectToastTimer = setTimeout(function() {

        toast.classList.remove("show");
        toast.classList.add("hide");

        hostDisconnectOutroTimer = setTimeout(function() {

            toast.classList.remove("hide");

            // Move back to the top if no connection notification exists.
            updateHostNotificationPosition();

        }, 450);

    }, 5000);

}

function updateHostNotificationPosition() {

    const connectionToast =
        document.getElementById("disconnectToast");

    const hostToast =
        document.getElementById("hostDisconnectToast");

    const connectionVisible =
        connectionToast.classList.contains("show");

    if (connectionVisible) {

        hostToast.classList.add("below-connection");

    } else {

        hostToast.classList.remove("below-connection");

    }

}
// ============================================
// SERVER CONNECTION MONITOR
// ============================================

let connectionFailureCount = 0;

let connectionMonitorInterval = null;

let serverConnectionLost = false;

let connectionCheckInProgress = false;


// ============================================
// CHECK SERVER CONNECTION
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

        // Detect connection recovery, including recovery
// after navigating to another page.

const connectionWasLost =
    serverConnectionLost ||
    sessionStorage.getItem("mpConnectionWasLost") === "1";

if (connectionWasLost) {

    serverConnectionLost = false;

    sessionStorage.removeItem("mpConnectionWasLost");

    sessionStorage.removeItem("mpServerConnectionLost");

    showTopNotification(

        "Connection Restored",

        "You are connected to the quiz server again.",

        "success",

        false

    );

}

    } catch (error) {

        connectionFailureCount++;

        if (
            connectionFailureCount >= 2 &&
            !serverConnectionLost
        ) {

            serverConnectionLost = true;

            showTopNotification(
                "Connection Lost",
                "Unable to connect to the quiz server. Please check your connection.",
                "error",
                true
            );

        }

    } finally {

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
// CHECK PENDING HOST NOTIFICATION
// ============================================

function checkHostDisconnectedNotification() {

    const message = sessionStorage.getItem("mpHostDisconnected");

    if (!message) return;

    sessionStorage.removeItem("mpHostDisconnected");

    showHostDisconnectedNotification(message);
}

// ============================================
// CHECK PENDING CONNECTION RESTORED NOTIFICATION
// ============================================

function checkConnectionRestoredNotification() {

    const connectionLost =
        sessionStorage.getItem("mpServerConnectionLost");

    if (!connectionLost) return;

    sessionStorage.removeItem("mpServerConnectionLost");

    showTopNotification(
        "Connection Restored",
        "You are connected to the quiz server again.",
        "success",
        false
    );
}

// ============================================
// SAVE GROUP SESSION
// ============================================

function saveGroupSession(data, isHost) {

    sessionStorage.setItem("mpGroupId", data.groupId);

    sessionStorage.setItem("mpPlayerToken", data.playerToken);

    sessionStorage.setItem("mpPlayerName", data.playerName);

    sessionStorage.setItem("mpIsHost", String(isHost));

}


// ============================================
// CREATE GROUP
// ============================================

document.getElementById("createForm").addEventListener(
    "submit",
    async function(event) {

        event.preventDefault();

        const name =
            document.getElementById("createName").value.trim();

        const category =
            document.getElementById("createCategory").value;

        const button =
            document.getElementById("createBtn");

        if (!name) {

            showMessage(
                "createMessage",
                "Please enter your name.",
                "error"
            );

            return;

        }

        if (!category) {

            showMessage(
                "createMessage",
                "Please select a category.",
                "error"
            );

            return;

        }

        button.disabled = true;
        button.textContent = "Creating Group...";

        try {

            const response = await fetch("/api/multiplayer/create", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({

                    playerName: name,
                    maxPlayers: 5,
                    category: category

                })

            });

            const data = await response.json();

            if (!response.ok) {

                throw new Error(
                    data.error || "Unable to create group."
                );

            }

            saveGroupSession(data, true);

            showMessage(
                "createMessage",
                "Group created successfully! Opening waiting room...",
                "success"
            );

            window.location.href = "/multiplayer-room";

        } catch (error) {

            showMessage(
                "createMessage",
                error.message,
                "error"
            );

            button.disabled = false;
            button.textContent = "Create Group";

        }

    }
);


// ============================================
// JOIN GROUP
// ============================================

document.getElementById("joinForm").addEventListener(
    "submit",
    async function(event) {

        event.preventDefault();

        const name =
            document.getElementById("joinName").value.trim();

        const groupId =
            document.getElementById("groupId").value.trim();

        const button =
            document.getElementById("joinBtn");

        if (!name) {

            showMessage(
                "joinMessage",
                "Please enter your name.",
                "error"
            );

            return;

        }

        if (!/^[0-9]{4}$/.test(groupId)) {

            showMessage(
                "joinMessage",
                "Group ID must contain exactly four digits.",
                "error"
            );

            return;

        }

        button.disabled = true;
        button.textContent = "Joining Group...";

        try {

            const response = await fetch("/api/multiplayer/join", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({

                    playerName: name,
                    groupId: groupId

                })

            });

            const data = await response.json();

            if (!response.ok) {

                throw new Error(
                    data.error || "Unable to join group."
                );

            }

            saveGroupSession(data, false);

            showMessage(
                "joinMessage",
                "Joined successfully! Opening waiting room...",
                "success"
            );

            window.location.href = "/multiplayer-room";

        } catch (error) {

            showMessage(
                "joinMessage",
                error.message,
                "error"
            );

            button.disabled = false;
            button.textContent = "Join Group";

        }

    }
);


// ============================================
// BACK TO HOME
// ============================================

function goHome() {

    window.location.href = "/";

}


// ============================================
// INITIALIZE
// ============================================

loadCategories();

// Check both notifications independently.
checkHostDisconnectedNotification();
checkConnectionRestoredNotification();

// Monitor server connection.
startConnectionMonitor();

</script>

</body>
</html>

""".replace("<!-- DISCONNECT_TOAST_STYLES -->",
            DisconnectToastStyle.getCss());

    }

}
