package quiz;

public class CustomAIQuizFrame {

    public static String getHtml() {

        return """
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>IQNOVA | Custom AI Quiz</title>

<style>

* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

body {
    min-height: 100vh;
    font-family: Arial, sans-serif;
    background: #0b1120;
    color: #f8fafc;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 20px;
}

.container {
    width: 100%;
    max-width: 750px;
    background: #151f33;
    border: 1px solid #293750;
    border-radius: 18px;
    padding: 30px;
    box-shadow: 0 20px 60px rgba(0,0,0,.3);
}

.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 25px;
    gap: 15px;
}

.header h1 {
    font-size: 24px;
}

.timer {
    background: #25334c;
    color: #60a5fa;
    padding: 12px 18px;
    border-radius: 10px;
    font-weight: bold;
}

.progress-info {
    display: flex;
    justify-content: space-between;
    color: #94a3b8;
    margin-bottom: 10px;
    font-size: 14px;
}

.progress-bar {
    height: 8px;
    background: #293750;
    border-radius: 20px;
    overflow: hidden;
    margin-bottom: 30px;
}

.progress {
    height: 100%;
    width: 0%;
    background: #3b82f6;
    transition: width .3s;
}

.question {
    font-size: 22px;
    line-height: 1.5;
    margin-bottom: 25px;
}

.options {
    display: grid;
    gap: 13px;
}

.option {
    width: 100%;
    padding: 17px;
    border: 1px solid #35445e;
    background: #1d2a40;
    color: white;
    border-radius: 12px;
    text-align: left;
    font-size: 16px;
    cursor: pointer;
    transition: .2s;
}

.option:hover:not(:disabled) {
    border-color: #60a5fa;
    background: #253b5d;
}

.option:disabled {
    cursor: default;
    opacity: .85;
}

.option.correct {
    border-color: #22c55e;
    background: #14532d;
}

.option.wrong {
    border-color: #ef4444;
    background: #7f1d1d;
}

.feedback {
    display: none;
    margin-top: 22px;
    padding: 18px;
    border-radius: 12px;
    background: #24334b;
    line-height: 1.6;
}

.feedback h3 {
    margin-bottom: 8px;
}

.next-btn {
    display: none;
    width: 100%;
    margin-top: 20px;
    padding: 16px;
    border: none;
    border-radius: 10px;
    background: #2563eb;
    color: white;
    font-size: 16px;
    font-weight: bold;
    cursor: pointer;
}

.next-btn:hover {
    background: #1d4ed8;
}

.message {
    text-align: center;
    color: #94a3b8;
    padding: 40px 10px;
}

@media(max-width: 500px) {
    .container {
        padding: 20px;
    }

    .question {
        font-size: 19px;
    }

    .header h1 {
        font-size: 20px;
    }
}

</style>
</head>

<body>

<div class="container">

    <div class="header">
        <h1>Custom AI Quiz</h1>
        <div class="timer">
            Time: <span id="timer">10</span>s
        </div>
    </div>

    <div class="progress-info">
        <span id="questionNumber">Question 1</span>
        <span id="score">Score: 0</span>
    </div>

    <div class="progress-bar">
        <div class="progress" id="progress"></div>
    </div>

    <div id="quizContent">

        <h2 class="question" id="question">
            Loading question...
        </h2>

        <div class="options" id="options"></div>

        <div class="feedback" id="feedback"></div>

        <button class="next-btn" id="nextBtn"
                onclick="nextQuestion()">
            Next Question
        </button>

    </div>

</div>

<script>

const sessionId =
    sessionStorage.getItem("customAISessionId");

let currentQuestion = 1;
let totalQuestions = 0;
let score = 0;

let timerInterval = null;
let remainingSeconds = 10;
let answered = false;

function showError(message) {
    clearInterval(timerInterval);

    document.getElementById("quizContent").innerHTML =
        '<div class="message">' +
        '<h2>Unable to load quiz</h2>' +
        '<p>' + escapeHtml(message) + '</p>' +
        '<br><a href="/" style="color:#60a5fa;">Back to Home</a>' +
        '</div>';
}

function escapeHtml(value) {
    return String(value).replace(/[&<>"']/g, function(c) {
        return {
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            '"': '&quot;',
            "'": '&#39;'
        }[c];
    });
}

async function loadQuestion() {

    if (!sessionId) {
        showError("Quiz session was not found. Please generate a quiz again.");
        return;
    }

    try {

        const response = await fetch(
            "/api/custom-ai/question?sessionId=" +
            encodeURIComponent(sessionId)
        );

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.error || "Failed to load question.");
        }

        currentQuestion = data.questionNumber;
        totalQuestions = data.totalQuestions;

        answered = false;

        document.getElementById("question").textContent =
            data.question;

        document.getElementById("questionNumber").textContent =
            "Question " + currentQuestion + " / " + totalQuestions;

        document.getElementById("score").textContent =
            "Score: " + score;

        document.getElementById("progress").style.width =
            ((currentQuestion - 1) / totalQuestions * 100) + "%";

        const optionsContainer =
            document.getElementById("options");

        optionsContainer.innerHTML = "";

        const letters = ["A", "B", "C", "D"];

        data.options.forEach(function(option, index) {

            const button = document.createElement("button");

            button.className = "option";

            button.textContent =
                letters[index] + ". " + option;

            button.onclick = function() {
                submitAnswer(index);
            };

            optionsContainer.appendChild(button);
        });

        document.getElementById("feedback").style.display =
            "none";

        document.getElementById("nextBtn").style.display =
            "none";

        remainingSeconds = Math.max(
            0,
            Math.ceil(data.remainingTimeMs / 1000)
        );

        updateTimer();

        clearInterval(timerInterval);

        if (remainingSeconds > 0) {
            timerInterval = setInterval(function() {

                remainingSeconds--;

                updateTimer();

                if (remainingSeconds <= 0) {
                    clearInterval(timerInterval);
                    submitAnswer(-1);
                }

            }, 1000);
        } else {
            submitAnswer(-1);
        }

    } catch (error) {
        showError(error.message);
    }
}

function updateTimer() {

    document.getElementById("timer").textContent =
        remainingSeconds;
}

async function submitAnswer(answer) {

    if (answered) return;

    answered = true;

    clearInterval(timerInterval);

    const buttons =
        document.querySelectorAll(".option");

    buttons.forEach(function(button) {
        button.disabled = true;
    });

    try {

        const response = await fetch(
            "/api/custom-ai/answer",
            {
                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({
                    sessionId: sessionId,
                    answer: answer
                })
            }
        );

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.error || "Failed to submit answer.");
        }

        score = data.score;

        document.getElementById("score").textContent =
            "Score: " + score;

        if (data.correct) {

            buttons[answer].classList.add("correct");

        } else if (!data.timedOut) {

            buttons[answer].classList.add("wrong");
        }

        const feedback =
            document.getElementById("feedback");

        feedback.style.display = "block";

        if (data.correct) {

            feedback.innerHTML =
                "<h3 style='color:#4ade80;'>Correct!</h3>";

        } else if (data.timedOut) {

            feedback.innerHTML =
                "<h3 style='color:#fbbf24;'>Time's up!</h3>";

        } else {

            feedback.innerHTML =
                "<h3 style='color:#f87171;'>Incorrect!</h3>";
        }

        feedback.innerHTML +=
            "<p><strong>Correct answer:</strong> " +
            escapeHtml(data.correctAnswer) + "</p>";

        if (data.explanation) {
            feedback.innerHTML +=
                "<p><strong>Explanation:</strong> " +
                escapeHtml(data.explanation) + "</p>";
        }

        document.getElementById("nextBtn").style.display =
            "block";

        document.getElementById("nextBtn").textContent =
            currentQuestion === totalQuestions
                ? "View Results"
                : "Next Question";

    } catch (error) {
        answered = false;
        showError(error.message);
    }
}


async function nextQuestion() {

    const button = document.getElementById("nextBtn");

    // Prevent multiple clicks.
    if (button.disabled) {
        return;
    }

    button.disabled = true;

    try {

        const response = await fetch(
            "/api/custom-ai/next",
            {
                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({
                    sessionId: sessionId
                })
            }
        );

        const data = await response.json();

        if (!response.ok) {
            throw new Error(
                data.error || "Unable to load the next question."
            );
        }

        // Quiz completed.
        if (data.completed === true) {

            sessionStorage.setItem(
                "customAIResult",
                JSON.stringify(data)
            );

            window.location.href = "/custom-ai-result";

            return;
        }

        // Load the next question.
        if (data.questionNumber) {

            await loadQuestion();

            button.disabled = false;

        } else {

            throw new Error(
                "Invalid response from the server."
            );
        }

    } catch (error) {

        console.error("Next question error:", error);

        button.disabled = false;

        showError(error.message);
    }
}


loadQuestion();

</script>

</body>
</html>
""";
    }
}