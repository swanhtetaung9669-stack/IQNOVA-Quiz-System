package quiz;

public class CustomAIResultFrame {

    public static String getHtml() {

        return """
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>IQNOVA | Custom AI Quiz Result</title>

<style>

* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

body {
    min-height: 100vh;
    background: #0b1120;
    color: #f8fafc;
    font-family: Arial, sans-serif;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 20px;
}

.container {
    width: 100%;
    max-width: 520px;
    background: #151f33;
    border: 1px solid #293750;
    border-radius: 20px;
    padding: 35px;
    text-align: center;
}

.icon {
    font-size: 65px;
    margin-bottom: 15px;
}

h1 {
    font-size: 28px;
    margin-bottom: 10px;
}

.subtitle {
    color: #94a3b8;
    margin-bottom: 30px;
}

.score-circle {
    width: 165px;
    height: 165px;
    border: 8px solid #3b82f6;
    border-radius: 50%;
    margin: 0 auto 30px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
}

.score {
    font-size: 38px;
    font-weight: bold;
}

.percentage {
    color: #94a3b8;
    font-size: 14px;
    margin-top: 5px;
}

.stats {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 15px;
    margin-bottom: 30px;
}

.stat {
    background: #1d2a40;
    border: 1px solid #35445e;
    border-radius: 12px;
    padding: 18px 10px;
}

.stat-value {
    font-size: 23px;
    font-weight: bold;
    margin-bottom: 7px;
}

.stat-label {
    color: #94a3b8;
    font-size: 13px;
}

.buttons {
    display: grid;
    gap: 12px;
}

button {
    padding: 15px;
    border: none;
    border-radius: 10px;
    font-size: 16px;
    font-weight: bold;
    cursor: pointer;
}

.primary {
    background: #2563eb;
    color: white;
}

.primary:hover {
    background: #1d4ed8;
}

.secondary {
    background: #293750;
    color: white;
}

.secondary:hover {
    background: #35445e;
}

.error {
    color: #f87171;
    margin-top: 15px;
}

</style>
</head>

<body>

<div class="container">

    <div class="icon" id="resultIcon">🏆</div>

    <h1>Quiz Completed!</h1>

    <p class="subtitle" id="message">
        Here is your Custom AI Quiz result.
    </p>

    <div class="score-circle">
        <div class="score" id="score">0/0</div>
        <div class="percentage" id="percentage">0%</div>
    </div>

    <div class="stats">

        <div class="stat">
            <div class="stat-value" id="correct">0</div>
            <div class="stat-label">Correct Answers</div>
        </div>

        <div class="stat">
            <div class="stat-value" id="incorrect">0</div>
            <div class="stat-label">Incorrect Answers</div>
        </div>

        <div class="stat">
            <div class="stat-value" id="time">00:00</div>
            <div class="stat-label">Completion Time</div>
        </div>

        <div class="stat">
            <div class="stat-value" id="accuracy">0%</div>
            <div class="stat-label">Accuracy</div>
        </div>

    </div>

    <div class="buttons">

        <button class="primary" onclick="playAgain()">
            Create Another AI Quiz
        </button>

        <button class="secondary" onclick="goHome()">
            Back to Home
        </button>

    </div>

    <p class="error" id="error"></p>

</div>

<script>

function formatTime(milliseconds) {

    const seconds = Math.floor(milliseconds / 1000);

    const minutes = Math.floor(seconds / 60);

    const remainingSeconds = seconds % 60;

    return String(minutes).padStart(2, "0") + ":" +
           String(remainingSeconds).padStart(2, "0");
}

function loadResult() {

    const saved = sessionStorage.getItem("customAIResult");

    if (!saved) {
        document.getElementById("error").textContent =
            "Result not found. Please complete a quiz first.";
        return;
    }

    try {

        const result = JSON.parse(saved);

        const score = Number(result.score);
        const total = Number(result.totalQuestions);
        const totalTime = Number(result.totalTimeMs);

        if (
            !Number.isInteger(score) ||
            !Number.isInteger(total) ||
            !Number.isFinite(totalTime) ||
            total <= 0 ||
            score < 0 ||
            score > total ||
            totalTime < 0
        ) {
            throw new Error("Invalid result data.");
        }

        const percentage = Math.round(score / total * 100);

        const incorrect = total - score;

        document.getElementById("score").textContent =
            score + "/" + total;

        document.getElementById("percentage").textContent =
            percentage + "%";

        document.getElementById("correct").textContent =
            score;

        document.getElementById("incorrect").textContent =
            incorrect;

        document.getElementById("time").textContent =
            formatTime(totalTime);

        document.getElementById("accuracy").textContent =
            percentage + "%";

        if (percentage >= 80) {

            document.getElementById("resultIcon").textContent = "🏆";

            document.getElementById("message").textContent =
                "Excellent work! You did a great job.";

        } else if (percentage >= 50) {

            document.getElementById("resultIcon").textContent = "⭐";

            document.getElementById("message").textContent =
                "Good effort! Keep learning and improving.";

        } else {

            document.getElementById("resultIcon").textContent = "📚";

            document.getElementById("message").textContent =
                "Keep practicing. Every quiz is a learning opportunity.";
        }

    } catch (error) {

        document.getElementById("error").textContent =
            "Unable to display the quiz result.";
    }
}

function playAgain() {

    sessionStorage.removeItem("customAISessionId");
    sessionStorage.removeItem("customAIQuestionCount");
    sessionStorage.removeItem("customAIResult");

    window.location.href = "/custom-ai";
}

function goHome() {

    sessionStorage.removeItem("customAISessionId");
    sessionStorage.removeItem("customAIQuestionCount");
    sessionStorage.removeItem("customAIResult");

    window.location.href = "/";
}

loadResult();

</script>

</body>
</html>
""";
    }
}