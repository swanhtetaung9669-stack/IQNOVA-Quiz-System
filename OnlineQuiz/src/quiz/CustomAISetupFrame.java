
package quiz;

public class CustomAISetupFrame {

    public static String getHtml() {

        return """

<!DOCTYPE html>
<html lang="en">

<head>

<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>IQNOVA | Custom Quiz Studio</title>

<style>

* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

:root {
    --bg: #080d1d;
    --card: rgba(23, 32, 59, 0.85);
    --border: rgba(148, 163, 184, 0.15);
    --purple: #8b5cf6;
    --blue: #6366f1;
    --text: #f8fafc;
    --muted: #94a3b8;
}

body {
    min-height: 100vh;
    font-family: Arial, sans-serif;
    color: var(--text);
    background:
        radial-gradient(circle at 10% 10%, rgba(99,102,241,.17), transparent 35%),
        radial-gradient(circle at 90% 80%, rgba(139,92,246,.15), transparent 35%),
        var(--bg);
    padding: 35px 18px 60px;
    overflow-x: hidden;
}

/* Background decoration */

.background-glow {
    position: fixed;
    width: 350px;
    height: 350px;
    border-radius: 50%;
    filter: blur(110px);
    opacity: .15;
    pointer-events: none;
    z-index: -1;
}

.glow-one {
    background: #6366f1;
    top: -100px;
    left: -100px;
}

.glow-two {
    background: #a855f7;
    bottom: -100px;
    right: -100px;
}

/* Main container */

.container {
    max-width: 950px;
    margin: auto;
}

/* Entrance animations */

@keyframes fadeUp {
    from {
        opacity: 0;
        transform: translateY(30px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

@keyframes fadeDown {
    from {
        opacity: 0;
        transform: translateY(-20px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

@keyframes glowPulse {
    0%, 100% {
        box-shadow: 0 0 15px rgba(139,92,246,.15);
    }
    50% {
        box-shadow: 0 0 28px rgba(139,92,246,.35);
    }
}

@keyframes floatIcon {
    0%, 100% {
        transform: translateY(0);
    }
    50% {
        transform: translateY(-7px);
    }
}

.back-btn {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 30px;
    color: #a5b4fc;
    text-decoration: none;
    font-size: 14px;
    transition: .25s;
    animation: fadeDown .6s ease both;
}

.back-btn:hover {
    color: white;
    transform: translateX(-4px);
}

/* Header */

.header {
    text-align: center;
    margin-bottom: 38px;
    animation: fadeUp .7s ease both;
}

.header-icon {
    width: 75px;
    height: 75px;
    display: grid;
    place-items: center;
    margin: 0 auto 20px;
    font-size: 80px;
    animation: floatIcon 3s ease-in-out infinite;
}

.header h1 {
    font-size: clamp(27px, 5vw, 39px);
    margin-bottom: 12px;
    letter-spacing: -.8px;
}

.header h1 span {
    background: linear-gradient(90deg, #a5b4fc, #c084fc);
    -webkit-background-clip: text;
    background-clip: text;
    color: transparent;
}

.header p {
    color: var(--muted);
    font-size: 15px;
    line-height: 1.7;
}

/* Cards */

.card {
    background: var(--card);
    border: 1px solid var(--border);
    border-radius: 20px;
    padding: 30px;
    margin-bottom: 22px;
    backdrop-filter: blur(15px);
    box-shadow: 0 18px 45px rgba(0,0,0,.2);
    animation: fadeUp .7s ease both;
    transition: border-color .3s, transform .3s;
}

.card:nth-of-type(1) {
    animation-delay: .12s;
}

.card:nth-of-type(2) {
    animation-delay: .25s;
}

.card:hover {
    border-color: rgba(129,140,248,.3);
}

.section-heading {
    display: flex;
    align-items: center;
    gap: 14px;
    margin-bottom: 25px;
}

.step-number {
    width: 38px;
    height: 38px;
    display: grid;
    place-items: center;
    flex-shrink: 0;
    border-radius: 11px;
    background: linear-gradient(135deg, #6366f1, #8b5cf6);
    font-weight: bold;
    font-size: 15px;
}

.section-heading h2 {
    font-size: 19px;
}

.section-heading p {
    color: var(--muted);
    font-size: 12px;
    margin-top: 5px;
}

/* Source selection */

.source-options {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 15px;
}

.source-option {
    position: relative;
    padding: 23px 12px;
    border: 1px solid #334155;
    border-radius: 15px;
    background: rgba(15,23,42,.8);
    text-align: center;
    cursor: pointer;
    transition: .3s ease;
    overflow: hidden;
}

.source-option:hover {
    transform: translateY(-5px);
    border-color: #818cf8;
    background: rgba(49,46,129,.25);
}

.source-option.active {
    border: 2px solid #818cf8;
    background: linear-gradient(
        145deg,
        rgba(99,102,241,.22),
        rgba(139,92,246,.12)
    );
    box-shadow: 0 0 25px rgba(99,102,241,.15);
}

.source-option .icon {
    font-size: 32px;
    margin-bottom: 13px;
}

.source-option h3 {
    font-size: 15px;
    margin-bottom: 6px;
}

.source-option p {
    color: var(--muted);
    font-size: 11px;
}

.source-option.active::after {
    content: "✓";
    position: absolute;
    top: 9px;
    right: 12px;
    color: #c4b5fd;
    font-weight: bold;
}

/* Input area */

.input-area {
    margin-top: 25px;
    animation: fadeUp .35s ease both;
}

label {
    display: block;
    margin-bottom: 10px;
    color: #cbd5e1;
    font-size: 14px;
    font-weight: bold;
}

textarea,
input,
select {
    width: 100%;
    padding: 15px;
    background: #0c1428;
    border: 1px solid #334155;
    border-radius: 11px;
    color: white;
    font-family: Arial, sans-serif;
    font-size: 14px;
    outline: none;
    transition: .25s;
}

textarea:focus,
input:focus,
select:focus {
    border-color: #818cf8;
    box-shadow: 0 0 0 3px rgba(99,102,241,.12);
}

textarea {
    min-height: 145px;
    resize: vertical;
    line-height: 1.6;
}

textarea::placeholder {
    color: #64748b;
}

select {
    cursor: pointer;
}

select option {
    background: #0c1428;
    color: white;
}

/* File upload */

.upload-area {
    border: 2px dashed #475569;
    border-radius: 15px;
    padding: 27px 18px;
    background: rgba(15,23,42,.5);
    text-align: center;
    transition: .3s;
}

.upload-area:hover {
    border-color: #818cf8;
    background: rgba(99,102,241,.08);
}

.upload-icon {
    font-size: 35px;
    margin-bottom: 12px;
}

.upload-area p {
    color: var(--muted);
    font-size: 13px;
    margin-bottom: 14px;
}

input[type="file"] {
    border: none;
    padding: 0;
    background: transparent;
    max-width: 100%;
}

input[type="file"]::file-selector-button {
    padding: 10px 15px;
    margin-right: 10px;
    border: none;
    border-radius: 8px;
    background: #4f46e5;
    color: white;
    cursor: pointer;
    transition: .2s;
}

input[type="file"]::file-selector-button:hover {
    background: #6366f1;
}

.file-info {
    color: #a5b4fc;
    font-size: 12px;
    margin-top: 13px;
    overflow-wrap: anywhere;
}

/* Settings */

.settings {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 20px;
}

.setting-box {
    padding: 18px;
    border: 1px solid var(--border);
    border-radius: 13px;
    background: rgba(15,23,42,.55);
}

/* Notice */

.notice {
    margin-top: 22px;
    padding: 15px;
    border: 1px solid rgba(129,140,248,.2);
    border-radius: 12px;
    background: rgba(99,102,241,.08);
    color: #cbd5e1;
    font-size: 13px;
    line-height: 1.7;
}

.notice strong {
    color: #c4b5fd;
}

/* Generate button */

.generate-btn {
    position: relative;
    width: 100%;
    padding: 17px;
    margin-top: 24px;
    border: none;
    border-radius: 12px;
    background: linear-gradient(110deg, #6366f1, #8b5cf6, #a855f7);
    background-size: 200% auto;
    color: white;
    font-size: 16px;
    font-weight: bold;
    cursor: pointer;
    transition: .3s;
    animation: glowPulse 3s infinite;
}

.generate-btn:hover {
    background-position: right center;
    transform: translateY(-3px);
    box-shadow: 0 12px 30px rgba(139,92,246,.3);
}

.generate-btn:active {
    transform: scale(.98);
}

.generate-btn:disabled {
    opacity: .55;
    cursor: not-allowed;
    transform: none;
    animation: none;
}

/* Status */

.status {
    display: none;
    margin-top: 18px;
    padding: 14px;
    border-radius: 10px;
    font-size: 13px;
    line-height: 1.6;
    animation: fadeUp .3s ease both;
    overflow-wrap: anywhere;
}

.status.error {
    display: block;
    background: rgba(127,29,29,.35);
    border: 1px solid rgba(248,113,113,.3);
    color: #fecaca;
}

.status.success {
    display: block;
    background: rgba(20,83,45,.35);
    border: 1px solid rgba(74,222,128,.25);
    color: #bbf7d0;
}

/* Loading spinner */

.spinner {
    display: inline-block;
    width: 15px;
    height: 15px;
    margin-right: 9px;
    border: 2px solid rgba(255,255,255,.3);
    border-top-color: white;
    border-radius: 50%;
    vertical-align: middle;
    animation: spin .7s linear infinite;
}

@keyframes spin {
    to {
        transform: rotate(360deg);
    }
}

/* Footer */

.footer {
    text-align: center;
    color: #64748b;
    font-size: 12px;
    margin-top: 30px;
    animation: fadeUp .8s ease both;
}

/* Responsive */

@media(max-width: 650px) {

    body {
        padding: 22px 13px 40px;
    }

    .card {
        padding: 21px;
        border-radius: 16px;
    }

    .source-options {
        grid-template-columns: 1fr;
        gap: 10px;
    }

    .source-option {
        display: flex;
        align-items: center;
        text-align: left;
        gap: 15px;
        padding: 15px;
    }

    .source-option .icon {
        margin: 0;
        font-size: 27px;
    }

    .source-option h3 {
        margin: 0;
    }

    .source-option p {
        display: none;
    }

    .settings {
        grid-template-columns: 1fr;
        gap: 14px;
    }

    .header {
        margin-bottom: 27px;
    }

    .header-icon {
        width: 65px;
        height: 65px;
        font-size: 30px;
    }

}

@media(prefers-reduced-motion: reduce) {

    *,
    *::before,
    *::after {
        animation-duration: .01ms !important;
        animation-iteration-count: 1 !important;
        scroll-behavior: auto !important;
        transition-duration: .01ms !important;
    }

}

</style>

</head>

<body>

<div class="background-glow glow-one"></div>
<div class="background-glow glow-two"></div>

<div class="container">

<a href="/home" class="back-btn">
    ← Back to Home
</a>

<!-- HEADER -->

<div class="header">

    <div class="header-icon">✨</div>

    <h1>Custom <span>Quiz Studio</span></h1>

    <p>
        Turn your learning materials into an interactive quiz.
        Choose a topic or upload your own document.
    </p>

</div>

<!-- SOURCE CARD -->

<div class="card">

    <div class="section-heading">

        <div class="step-number">01</div>

        <div>
            <h2>Choose Your Source</h2>
            <p>Where should your quiz questions come from?</p>
        </div>

    </div>

    <div class="source-options">

        <div class="source-option active"
             onclick="selectSource('topic', this)">

            <div class="icon">💡</div>

            <div>
                <h3>Topic</h3>
                <p>Enter a learning topic</p>
            </div>

        </div>

        <div class="source-option"
             onclick="selectSource('pdf', this)">

            <div class="icon">📄</div>

            <div>
                <h3>PDF Document</h3>
                <p>Upload a PDF file</p>
            </div>

        </div>

        <div class="source-option"
             onclick="selectSource('txt', this)">

            <div class="icon">📝</div>

            <div>
                <h3>Text File</h3>
                <p>Upload a TXT file</p>
            </div>

        </div>

    </div>

    <!-- TOPIC -->

    <div class="input-area" id="topicArea">

        <label for="topic">Enter Your Topic</label>

        <textarea
            id="topic"
            placeholder="Example: Java Object-Oriented Programming, Database Management, Computer Networks..."></textarea>

    </div>

    <!-- PDF -->

    <div class="input-area" id="pdfArea" style="display:none">

        <label for="pdfFile">Upload PDF Document</label>

        <div class="upload-area">

            <div class="upload-icon">📄</div>

            <p>Select your PDF learning material</p>

            <input
                type="file"
                id="pdfFile"
                accept=".pdf,application/pdf">

            <div class="file-info" id="pdfInfo">
                PDF files only · Maximum 5 MB
            </div>

        </div>

    </div>

    <!-- TXT -->

    <div class="input-area" id="txtArea" style="display:none">

        <label for="txtFile">Upload Text Document</label>

        <div class="upload-area">

            <div class="upload-icon">📝</div>

            <p>Select your TXT learning material</p>

            <input
                type="file"
                id="txtFile"
                accept=".txt,text/plain">

            <div class="file-info" id="txtInfo">
                TXT files only · Maximum 5 MB
            </div>

        </div>

    </div>

</div>

<!-- SETTINGS CARD -->

<div class="card">

    <div class="section-heading">

        <div class="step-number">02</div>

        <div>
            <h2>Quiz Configuration</h2>
            <p>Customize your quiz experience.</p>
        </div>

    </div>

    <div class="settings">

        <div class="setting-box">

            <label for="questionCount">
                🔢 Number of Questions
            </label>

            <select id="questionCount">

                <option value="10">10 Questions</option>
                <option value="20">20 Questions</option>
                <option value="30">30 Questions</option>

            </select>

        </div>

        <div class="setting-box">

            <label for="difficulty">
                🎯 Difficulty Level
            </label>

            <select id="difficulty">

                <option value="Easy">Easy</option>
                <option value="Medium" selected>Medium</option>
                <option value="Hard">Hard</option>

            </select>

        </div>

    </div>

    <div class="notice">

        <strong>✨ How it works</strong><br>

        Your selected topic or document will be used
        to prepare multiple-choice questions with four options.
        You can then answer questions and view your results.

    </div>

    <button
        class="generate-btn"
        id="generateBtn"
        onclick="generateQuiz()">

        ✨ Generate Quiz

    </button>

    <div class="status" id="status"></div>

</div>

<div class="footer">
    Custom Quiz Studio · Learn at your own pace
</div>

</div>

<script>

let selectedSource = "topic";

/* SOURCE SELECTION */

function selectSource(source, element) {

    selectedSource = source;

    document.querySelectorAll(".source-option")
        .forEach(item => item.classList.remove("active"));

    element.classList.add("active");

    document.getElementById("topicArea").style.display =
        source === "topic" ? "block" : "none";

    document.getElementById("pdfArea").style.display =
        source === "pdf" ? "block" : "none";

    document.getElementById("txtArea").style.display =
        source === "txt" ? "block" : "none";

    clearStatus();

}

/* FILE INFORMATION */

document.getElementById("pdfFile").addEventListener(
    "change",
    function() {

        const file = this.files[0];

        document.getElementById("pdfInfo").textContent =
            file
                ? file.name + " (" + formatSize(file.size) + ")"
                : "PDF files only · Maximum 5 MB";

    }
);

document.getElementById("txtFile").addEventListener(
    "change",
    function() {

        const file = this.files[0];

        document.getElementById("txtInfo").textContent =
            file
                ? file.name + " (" + formatSize(file.size) + ")"
                : "TXT files only · Maximum 5 MB";

    }
);

function formatSize(bytes) {

    return (bytes / 1024 / 1024).toFixed(2) + " MB";

}

/* STATUS */

function showStatus(message, type) {

    const status = document.getElementById("status");

    status.textContent = message;

    status.className = "status " + type;

}

function clearStatus() {

    const status = document.getElementById("status");

    status.textContent = "";

    status.className = "status";

}

/* FILE READER */

function readFileAsBase64(file) {

    return new Promise((resolve, reject) => {

        const reader = new FileReader();

        reader.onload = () => {

            const result = reader.result;

            const base64 = result.substring(
                result.indexOf(",") + 1
            );

            resolve(base64);

        };

        reader.onerror = () => {

            reject(
                new Error("Failed to read the selected file.")
            );

        };

        reader.readAsDataURL(file);

    });

}

/* GENERATE QUIZ */

async function generateQuiz() {

    clearStatus();

    const button = document.getElementById("generateBtn");

    const count = Number(
        document.getElementById("questionCount").value
    );

    const difficulty =
        document.getElementById("difficulty").value;

    let source = "";

    /* TOPIC VALIDATION */

    if (selectedSource === "topic") {

        source = document.getElementById("topic").value.trim();

        if (source.length < 3) {

            showStatus(
                "Please enter a topic with at least 3 characters.",
                "error"
            );

            return;

        }

        if (source.length > 500) {

            showStatus(
                "Topic must not exceed 500 characters.",
                "error"
            );

            return;

        }

    } else {

        /* FILE VALIDATION */

        const fileInput = selectedSource === "pdf"
            ? document.getElementById("pdfFile")
            : document.getElementById("txtFile");

        const file = fileInput.files[0];

        if (!file) {

            showStatus(
                "Please select a file first.",
                "error"
            );

            return;

        }

        const extension = selectedSource === "pdf"
            ? ".pdf"
            : ".txt";

        if (!file.name.toLowerCase().endsWith(extension)) {

            showStatus(
                "Please select a valid " + extension + " file.",
                "error"
            );

            return;

        }

        if (file.size === 0 || file.size > 5 * 1024 * 1024) {

            showStatus(
                "File must be between 1 byte and 5 MB.",
                "error"
            );

            return;

        }

        try {

            source = await readFileAsBase64(file);

        } catch (error) {

            showStatus(error.message, "error");

            return;

        }

    }

    /* LOADING STATE */

    button.disabled = true;

    button.innerHTML =
        '<span class="spinner"></span> Preparing Your Quiz...';

    showStatus(
        "Please wait. Your quiz is being prepared...",
        "success"
    );

    try {

        const response = await fetch(
            "/api/custom-ai/generate",
            {
                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({

                    sourceType: selectedSource,

                    source: source,

                    numberOfQuestions: count,

                    difficulty: difficulty

                })

            }
        );

        const data = await response.json();

        if (!response.ok) {

            throw new Error(
                data.error || "Quiz generation failed."
            );

        }

        if (!data.sessionId) {

            throw new Error(
                "Server did not return a quiz session."
            );

        }

        /* STORE QUIZ SESSION */

        sessionStorage.setItem(
            "customAISessionId",
            data.sessionId
        );

        sessionStorage.setItem(
            "customAIQuestionCount",
            String(data.questionCount)
        );

        showStatus(
            "Successfully prepared " +
            data.questionCount +
            " questions! Opening your quiz...",
            "success"
        );

        /* OPEN QUIZ PAGE */

        window.location.href = "/custom-ai-quiz";

    } catch (error) {

        showStatus(
            error.message || "Unable to connect to the server.",
            "error"
        );

        button.disabled = false;

        button.innerHTML = "✨ Generate Quiz";

    }

}

</script>

</body>
</html>

""";

    }

}
