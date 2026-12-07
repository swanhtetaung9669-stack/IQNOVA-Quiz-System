
package quiz;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

import java.sql.Connection;

import java.net.InetSocketAddress;
import java.net.URLDecoder;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import java.nio.charset.StandardCharsets;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Base64;
import java.util.HashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

public class Server {

    // =====================================================
    // SERVER SETTINGS
    // =====================================================

    private static final int RMI_PORT = 1099;
    private static final int HTTP_PORT = 8080;
    private static final int TIME_LIMIT = 30;

    private static Registry registry;
    private static QuizServiceImpl service;
    private static HttpServer webServer;

    private static volatile boolean running = false;
    private static long startTime = 0;

    private static ScheduledExecutorService disconnectMonitor;
    
    // =====================================================
    // SINGLE PLAYER SESSIONS
    // =====================================================

    private static final Map<String, QuizSession> sessions =
            new ConcurrentHashMap<>();

 // =====================================================
 // CUSTOM AI QUIZ SESSIONS
 // =====================================================

 private static final Map<String, JSONArray> customAISessions =
         new ConcurrentHashMap<>();
 
 private static final Map<String, CustomAIQuizSession>
 customAIProgressSessions = new ConcurrentHashMap<>();
 
 private static final int MAX_CUSTOM_AI_FILE_SIZE =
	        5 * 1024 * 1024; // 5 MB
 
private static class QuizSession {

    private final String sessionId;
    private final String playerName;
    private final String category;
    private final List<Question> questions;

    private final List<Integer> answers = new ArrayList<>();
    private final List<Long> questionTimesMs = new ArrayList<>();

    private int currentQuestion = 0;
    private int score = 0;

    private long questionStartTime;
    private long questionDeadline;

    private boolean submitted = false;
    private boolean waitingForNext = false;
    private boolean lastCorrect = false;
    private boolean lastTimedOut = false;
    
    private String lastCorrectAnswer = "";
    private String completedResultJson = null;
    
    public QuizSession(
            String sessionId,
            String playerName,
            String category,
            List<Question> questions
    ) {
        this.sessionId = sessionId;
        this.playerName = playerName;
        this.category = category;
        this.questions = new ArrayList<>(questions);

        startQuestionTimer();
    }

    private void startQuestionTimer() {
        questionStartTime = System.currentTimeMillis();

        questionDeadline =
                questionStartTime + (TIME_LIMIT * 1000L);
    }

    private long getRemainingTimeMs() {
        return Math.max(
                0,
                questionDeadline - System.currentTimeMillis()
        );
    }
}

//=====================================================
//CUSTOM AI QUIZ SESSION
//=====================================================

private static class CustomAIQuizSession {

 private final String sessionId;
 private final JSONArray questions;

 private final List<Integer> answers = new ArrayList<>();
 private final List<Long> questionTimesMs = new ArrayList<>();

 private int currentQuestion = 0;
 private int score = 0;

 private long questionStartTime;
 private long questionDeadline;

 private boolean waitingForNext = false;
 private boolean submitted = false;

 private boolean lastCorrect = false;
 private boolean lastTimedOut = false;

 private String lastCorrectAnswer = "";

 private long totalTimeMs = 0;

 public CustomAIQuizSession(
         String sessionId,
         JSONArray questions) {

     this.sessionId = sessionId;
     this.questions = questions;

     startQuestionTimer();
 }

 private void startQuestionTimer() {

     questionStartTime = System.currentTimeMillis();

     questionDeadline =
             questionStartTime + (TIME_LIMIT * 1000L);
 }

 private long getRemainingTimeMs() {

     return Math.max(
             0,
             questionDeadline - System.currentTimeMillis()
     );
 }
}
    // =====================================================
    // START SERVER
    // =====================================================

    public static synchronized void startServer() {

        if (running) {
            System.out.println("[SERVER] Already running.");
            return;
        }

        try {

            System.out.println("[SERVER] Starting...");

            // Check MySQL connection
            try (Connection connection =
                    DatabaseConnection.getConnection()) {

                if (connection == null) {
                    throw new IOException("Database connection failed.");
                }

                System.out.println("[DATABASE] Connected successfully.");
            }

            // Start RMI registry
            try {
                registry = LocateRegistry.createRegistry(RMI_PORT);
            } catch (Exception e) {
                registry = LocateRegistry.getRegistry(RMI_PORT);
            }

            // Create RMI service
            service = new QuizServiceImpl();

            registry.rebind("QuizService", service);

            System.out.println("[RMI] Server running on port " + RMI_PORT);

            // Start HTTP server
            webServer = HttpServer.create(
                    new InetSocketAddress("0.0.0.0", HTTP_PORT),
                    0
            );

            registerRoutes();

            webServer.start();

            disconnectMonitor =
                    Executors.newSingleThreadScheduledExecutor();

            disconnectMonitor.scheduleAtFixedRate(() -> {

                try {

                    System.out.println("[HEARTBEAT] Checking disconnected players...");

                    MultiplayerManager.cleanupDisconnectedPlayers(15000);

                } catch (Exception e) {

                    System.err.println("[HEARTBEAT] Cleanup error:");
                    e.printStackTrace();
                }

            }, 5, 5, TimeUnit.SECONDS);
            
            running = true;
            startTime = System.currentTimeMillis();

            System.out.println("[WEB] Server running on port " + HTTP_PORT);
            System.out.println("[WEB] Local: http://localhost:" + HTTP_PORT);
            System.out.println("[WEB] LAN: http://YOUR-IP:" + HTTP_PORT);

            logActivity("Server started successfully.");

        } catch (Exception e) {

            System.err.println("[SERVER] Startup failed.");
            e.printStackTrace();

            stopServer();
        }
    }

 // =====================================================
 // GET QUIZ SERVICE FOR SERVER MANAGEMENT
 // =====================================================

 public static QuizService getQuizService() {

     if (!running || service == null) {
         throw new IllegalStateException(
                 "Please start the server first.");
     }

     return service;
 }
    
    // =====================================================
    // REGISTER HTTP ROUTES
    // =====================================================

    private static void registerRoutes() {

        // -------------------------------------------------
        // WEB PAGES
        // -------------------------------------------------

        webServer.createContext("/", exchange -> {

            String path = exchange.getRequestURI().getPath();

            switch (path) {

                case "/":
                case "/home":
                    sendHtml(exchange, OnlineQuiz.getHtml());
                    break;

                case "/name":
                    sendHtml(exchange, NameFrame.getHtml());
                    break;

                case "/quiz":
                    sendHtml(exchange, QuizFrame.getHtml());
                    break;

                case "/result":
                    sendHtml(exchange, ResultFrame.getHtml());
                    break;

                case "/leaderboard":
                    sendHtml(exchange, LeaderboardFrame.getHtml());
                    break;

                case "/multiplayer":
                    sendHtml(exchange, MultiplayerFrame.getHtml());
                    break;

                case "/multiplayer-room":
                    sendHtml(exchange, MultiplayerRoomFrame.getHtml());
                    break;

                case "/multiplayer-quiz":
                    sendHtml(exchange, MultiplayerQuizFrame.getHtml());
                    break;

                case "/multiplayer-result":
                    sendHtml(exchange, MultiplayerResultFrame.getHtml());
                    break;
                    
                case "/custom-ai":
                    sendHtml(exchange, CustomAISetupFrame.getHtml());
                    break;
                
                case "/custom-ai-quiz":
                    sendHtml(exchange, CustomAIQuizFrame.getHtml());
                    break;    
                
                case "/custom-ai-result":
                    sendHtml(exchange, CustomAIResultFrame.getHtml());
                    break;    

                case "/assets/images/iqnova-logo.jpg":
                    sendImage(
                            exchange,
                            "/assets/images/iqnova-logo.jpg",
                            "image/jpeg");
                    break;
                
                default:
                    sendJson(exchange, 404,
                            "{\"error\":\"Page not found.\"}");
                    break;
            }
        });

        webServer.createContext("/api/health", 
        		Server::handleHealth);
        
        // -------------------------------------------------
        // SINGLE PLAYER API
        // -------------------------------------------------

        webServer.createContext("/api/categories",
                Server::handleCategories);

        webServer.createContext("/api/start",
                Server::handleStartQuiz);

        webServer.createContext("/api/submit",
                Server::handleSubmitQuiz);

        webServer.createContext("/api/leaderboard",
                Server::handleLeaderboard);

        webServer.createContext("/api/answer",
        	    Server::handleAnswer);
        
        webServer.createContext("/api/progress",
        	    Server::handleQuizProgress);
        
        webServer.createContext("/api/next",
        	    Server::handleNextQuestion);
        
        // -------------------------------------------------
        // CUSTOM AI API
        // -------------------------------------------------

        webServer.createContext("/api/custom-ai/generate",
                Server::handleCustomAIGenerate);
        
        webServer.createContext("/api/custom-ai/question",
                Server::handleCustomAIQuestion);
        
        webServer.createContext("/api/custom-ai/answer",
                Server::handleCustomAIAnswer);
        
        webServer.createContext("/api/custom-ai/next",
                Server::handleCustomAINext);
        
        // -------------------------------------------------
        // MULTIPLAYER API
        // -------------------------------------------------

        webServer.createContext("/api/multiplayer/create",
                Server::handleMultiplayerCreate);

        webServer.createContext("/api/multiplayer/join",
                Server::handleMultiplayerJoin);

        webServer.createContext("/api/multiplayer/room",
                Server::handleMultiplayerRoom);

        webServer.createContext("/api/multiplayer/ready",
                Server::handleMultiplayerReady);

        webServer.createContext("/api/multiplayer/start",
                Server::handleMultiplayerStart);

        webServer.createContext("/api/multiplayer/answer",
                Server::handleMultiplayerAnswer);

        webServer.createContext("/api/multiplayer/start-question",
                Server::handleMultiplayerStartQuestion);
        
        webServer.createContext("/api/multiplayer/results",
                Server::handleMultiplayerResults);

        webServer.createContext("/api/multiplayer/leave",
                Server::handleMultiplayerLeave);
        
        webServer.createContext("/api/multiplayer/heartbeat",
                Server::handleMultiplayerHeartbeat);
        
        webServer.createContext("/api/multiplayer/rematch",
        	    Server::handleMultiplayerRematch);
        
        webServer.createContext("/api/multiplayer/category",
                Server::handleMultiplayerCategory);
        
     
    }

    // =====================================================
    // API: GET CATEGORIES
    // =====================================================

    private static void handleCategories(HttpExchange exchange)
            throws IOException {

        if (!isMethod(exchange, "GET")) {
            sendJson(exchange, 405,
                    "{\"error\":\"GET required.\"}");
            return;
        }

        try {

            List<String> categories = service.getCategories();

            StringBuilder json = new StringBuilder("[");
            
            for (int i = 0; i < categories.size(); i++) {

                if (i > 0) {
                    json.append(",");
                }

                json.append("\"")
                    .append(jsonEscape(categories.get(i)))
                    .append("\"");
            }

            json.append("]");

            sendJson(exchange, 200, json.toString());

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(exchange, 500,
                    "{\"error\":\"Unable to load categories.\"}");
        }
    }

    // =====================================================
    // API: START SINGLE PLAYER QUIZ
    // =====================================================

    private static void handleStartQuiz(HttpExchange exchange)
            throws IOException {

        if (!isMethod(exchange, "POST")) {
            sendJson(exchange, 405,
                    "{\"error\":\"POST required.\"}");
            return;
        }

        try {

            String body = readBody(exchange);

            String playerName =
                    getJsonString(body, "playerName");

            String category =
                    getJsonString(body, "category");

            if (playerName == null || playerName.isBlank()) {
                sendJson(exchange, 400,
                        "{\"error\":\"Player name is required.\"}");
                return;
            }

            if (category == null || category.isBlank()) {
                category = "ALL";
            }

            playerName = playerName.trim();

            if (playerName.length() > 100) {
                sendJson(exchange, 400,
                        "{\"error\":\"Player name is too long.\"}");
                return;
            }

            List<Question> questions =
                    service.getQuizQuestions(category);

            if (questions == null || questions.isEmpty()) {
                sendJson(exchange, 404,
                        "{\"error\":\"No questions available.\"}");
                return;
            }

            String sessionId = UUID.randomUUID().toString();

            QuizSession session = new QuizSession(
                    sessionId,
                    playerName,
                    category,
                    questions
            );

            sessions.put(sessionId, session);

            StringBuilder json = new StringBuilder();

            json.append("{");
            json.append("\"sessionId\":\"")
                .append(sessionId)
                .append("\",");
            json.append("\"playerName\":\"")
                .append(jsonEscape(playerName))
                .append("\",");
            json.append("\"category\":\"")
                .append(jsonEscape(category))
                .append("\",");
            json.append("\"timeLimit\":")
                .append(TIME_LIMIT)
                .append(",");
            json.append("\"questions\":");

            appendQuestions(json, questions);

            json.append("}");

            sendJson(exchange, 200, json.toString());

            logActivity(playerName + " started a web quiz.");

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(exchange, 500,
                    "{\"error\":\"Unable to start quiz.\"}");
        }
    }

    // =====================================================
    // API: SUBMIT SINGLE PLAYER QUIZ
    // =====================================================


private static void handleSubmitQuiz(HttpExchange exchange)
        throws IOException {

    if (!isMethod(exchange, "POST")) {
        sendJson(exchange, 405,
                "{\"error\":\"POST required.\"}");
        return;
    }

    try {
        String body = readBody(exchange);
        String sessionId = getJsonString(body, "sessionId");

        QuizSession session = sessions.get(sessionId);

        if (session == null) {
            sendJson(exchange, 404,
                    "{\"error\":\"Quiz session not found.\"}");
            return;
        }

        synchronized (session) {

            // Return the previously saved result.
            if (session.submitted) {
                sendJson(exchange, 200,
                        session.completedResultJson);
                return;
            }

            // Every question must have an answer.
            if (session.answers.size()
                    != session.questions.size()) {

                sendJson(exchange, 400,
                        "{\"error\":\"Quiz is not finished yet.\"}");
                return;
            }

            // Calculate total time.
            long totalTimeMs = 0;

            for (long time : session.questionTimesMs) {
                totalTimeMs += time;
            }

            // Calculate score on the server.
            int score = service.checkAnswers(
                    session.questions,
                    session.answers
            );

            // Save the completed quiz once.
            service.saveScore(
                    session.playerName,
                    score,
                    session.questions.size(),
                    session.category,
                    TIME_LIMIT,
                    totalTimeMs
            );

            String json =
                    "{"
                    + "\"success\":true,"
                    + "\"playerName\":\""
                    + jsonEscape(session.playerName) + "\","
                    + "\"category\":\""
                    + jsonEscape(session.category) + "\","
                    + "\"score\":" + score + ","
                    + "\"totalQuestions\":"
                    + session.questions.size() + ","
                    + "\"totalTimeMs\":" + totalTimeMs
                    + "}";

            // Keep the result for refresh recovery.
            session.completedResultJson = json;
            session.submitted = true;

            sendJson(exchange, 200, json);

            logActivity(
                    session.playerName
                    + " completed a web quiz. Score: "
                    + score + "/" + session.questions.size()
            );
        }

    } catch (Exception e) {
        e.printStackTrace();

        sendJson(exchange, 500,
                "{\"error\":\"Unable to submit quiz.\"}");
    }
}



//api: handleAnswer
private static void handleAnswer(HttpExchange exchange)
        throws IOException {

    if (!isMethod(exchange, "POST")) {
        sendJson(exchange, 405,
                "{\"error\":\"POST required.\"}");
        return;
    }

    try {
        String body = readBody(exchange);

        String sessionId =
                getJsonString(body, "sessionId");

        int questionIndex =
                getJsonInteger(body, "questionIndex");

        int selectedAnswer =
                getJsonInteger(body, "answer");

        QuizSession session = sessions.get(sessionId);

        if (session == null) {
            sendJson(exchange, 404,
                    "{\"error\":\"Quiz session not found.\"}");
            return;
        }

        synchronized (session) {

            if (session.submitted) {
                sendJson(exchange, 409,
                        "{\"error\":\"Quiz already completed.\"}");
                return;
            }

            if (questionIndex != session.currentQuestion) {
                sendJson(exchange, 409,
                        "{\"error\":\"Question already answered or invalid.\"}");
                return;
            }

            if (session.waitingForNext) {
                sendJson(exchange, 409,
                        "{\"error\":\"Please advance to the next question first.\"}");
                return;
            }
            
            if (selectedAnswer < -1 || selectedAnswer > 3) {
                sendJson(exchange, 400,
                        "{\"error\":\"Invalid answer.\"}");
                return;
            }

            if (questionIndex >= session.questions.size()) {
                sendJson(exchange, 400,
                        "{\"error\":\"Invalid question index.\"}");
                return;
            }

            Question question =
                    session.questions.get(questionIndex);

            long now = System.currentTimeMillis();

            boolean timedOut =
                    now >= session.questionDeadline;

            // A timeout is recorded as -1.
            int finalAnswer = timedOut ? -1 : selectedAnswer;

            long elapsedMs = Math.min(
                    TIME_LIMIT * 1000L,
                    Math.max(0, now - session.questionStartTime)
            );

            boolean correct =
                    !timedOut
                    && finalAnswer == question.getAnswer();

            String correctAnswerText =
                    question.getOptions()[question.getAnswer()];            
            
            if (correct) {
                session.score++;
            }

            session.answers.add(finalAnswer);
            session.questionTimesMs.add(elapsedMs);

            session.currentQuestion++;

            boolean quizFinished =
                    session.currentQuestion >= session.questions.size();

            session.lastCorrect = correct;
            session.lastTimedOut = timedOut;
            session.lastCorrectAnswer = correctAnswerText;

            session.waitingForNext = !quizFinished;         

            StringBuilder json = new StringBuilder();

            json.append("{");

            json.append("\"success\":true,");
            json.append("\"correct\":").append(correct).append(",");
            json.append("\"timedOut\":").append(timedOut).append(",");

            json.append("\"correctAnswer\":\"")
                .append(jsonEscape(correctAnswerText))
                .append("\",");

            json.append("\"score\":")
                .append(session.score)
                .append(",");

            json.append("\"currentQuestion\":")
                .append(session.currentQuestion)
                .append(",");

            json.append("\"totalQuestions\":")
                .append(session.questions.size())
                .append(",");

            json.append("\"quizFinished\":")
                .append(quizFinished)
                .append(",");

            json.append("\"remainingTimeMs\":")
                .append(quizFinished ? 0 : session.getRemainingTimeMs());

            json.append("}");

            sendJson(exchange, 200, json.toString());

            logActivity(
                session.playerName
                + " answered question "
                + questionIndex + "."
            );
        }

    } catch (Exception e) {
        e.printStackTrace();

        sendJson(exchange, 500,
                "{\"error\":\"Unable to check answer.\"}");
    }
}

//api: handleQuizProgress
private static void handleQuizProgress(HttpExchange exchange)
        throws IOException {

    if (!isMethod(exchange, "GET")) {
        sendJson(exchange, 405,
                "{\"error\":\"GET required.\"}");
        return;
    }

    try {
        Map<String, String> params =
                getQueryParameters(exchange);

        String sessionId = params.get("sessionId");

        QuizSession session = sessions.get(sessionId);

        if (session == null) {
            sendJson(exchange, 404,
                    "{\"error\":\"Quiz session not found.\"}");
            return;
        }

        synchronized (session) {

        	if (session.submitted) {
        	    sendJson(exchange, 200,
        	            session.completedResultJson);
        	    return;
        	}

            boolean quizFinished =
                    session.currentQuestion >= session.questions.size();

            String json = "{"
                    + "\"success\":true,"
                    + "\"currentQuestion\":"
                    + session.currentQuestion + ","
                    + "\"answeredCount\":"
                    + session.answers.size() + ","
                    + "\"score\":"
                    + session.score + ","
                    + "\"totalQuestions\":"
                    + session.questions.size() + ","
                    + "\"remainingTimeMs\":"
                    + (quizFinished || session.waitingForNext
                        ? 0 : session.getRemainingTimeMs()) + ","
                    + "\"quizFinished\":"
                    + quizFinished + ","
                    + "\"waitingForNext\":"
                    + session.waitingForNext + ","
                    + "\"lastCorrect\":"
                    + session.lastCorrect + ","
                    + "\"lastTimedOut\":"
                    + session.lastTimedOut + ","
                    + "\"lastCorrectAnswer\":\""
                    + jsonEscape(session.lastCorrectAnswer)
                    + "\"}";

            sendJson(exchange, 200, json);
        }

    } catch (Exception e) {
        e.printStackTrace();

        sendJson(exchange, 500,
                "{\"error\":\"Unable to get quiz progress.\"}");
    }
}


    // =====================================================
    // API: LEADERBOARD
    // =====================================================

    private static void handleLeaderboard(HttpExchange exchange)
            throws IOException {

        if (!isMethod(exchange, "GET")) {
            sendJson(exchange, 405,
                    "{\"error\":\"GET required.\"}");
            return;
        }

        try {

            List<Player> players = service.getLeaderboard();

            StringBuilder json = new StringBuilder("[");

            for (int i = 0; i < players.size(); i++) {

                Player player = players.get(i);

                if (i > 0) {
                    json.append(",");
                }

                json.append("{");

                json.append("\"name\":\"")
                    .append(jsonEscape(player.getName()))
                    .append("\",");

                json.append("\"score\":")
                    .append(player.getScore())
                    .append(",");

                json.append("\"totalQuestions\":")
                    .append(player.getTotalQuestions())
                    .append(",");

                json.append("\"category\":\"")
                    .append(jsonEscape(player.getCategory()))
                    .append("\",");

                json.append("\"timeLimit\":")
                    .append(player.getTimeLimit())
                    .append(",");

                json.append("\"totalTimeMs\":")
                    .append(player.getTotalTimeMs());

                json.append("}");
            }

            json.append("]");

            sendJson(exchange, 200, json.toString());

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(exchange, 500,
                    "{\"error\":\"Unable to load leaderboard.\"}");
        }
    }

//api: handleNextQuestion
private static void handleNextQuestion(HttpExchange exchange)
        throws IOException {

    if (!isMethod(exchange, "POST")) {
        sendJson(exchange, 405,
                "{\"error\":\"POST required.\"}");
        return;
    }

    try {
        String body = readBody(exchange);

        String sessionId =
                getJsonString(body, "sessionId");

        QuizSession session = sessions.get(sessionId);

        if (session == null) {
            sendJson(exchange, 404,
                    "{\"error\":\"Quiz session not found.\"}");
            return;
        }

        synchronized (session) {

            if (session.submitted) {
                sendJson(exchange, 409,
                        "{\"error\":\"Quiz already submitted.\"}");
                return;
            }

            if (session.currentQuestion >= session.questions.size()) {
                sendJson(exchange, 409,
                        "{\"error\":\"Quiz is finished.\"}");
                return;
            }

            if (!session.waitingForNext) {
                sendJson(exchange, 409,
                        "{\"error\":\"Current question is not ready to advance.\"}");
                return;
            }

            session.waitingForNext = false;
            session.startQuestionTimer();

            String json = "{"
                    + "\"success\":true,"
                    + "\"currentQuestion\":"
                    + session.currentQuestion + ","
                    + "\"remainingTimeMs\":"
                    + session.getRemainingTimeMs()
                    + "}";

            sendJson(exchange, 200, json);
        }

    } catch (Exception e) {
        e.printStackTrace();

        sendJson(exchange, 500,
                "{\"error\":\"Unable to load next question.\"}");
    }
}

    // =====================================================
    // MULTIPLAYER: CREATE GROUP
    // =====================================================

    private static void handleMultiplayerCreate(HttpExchange exchange)
            throws IOException {

        if (!isMethod(exchange, "POST")) {
            sendJson(exchange, 405,
                    "{\"error\":\"POST required.\"}");
            return;
        }

        try {

            String body = readBody(exchange);

            String playerName =
                    getJsonString(body, "playerName");

            String category =
                    getJsonString(body, "category");

            int maxPlayers =
                    getJsonInteger(body, "maxPlayers");

            if (playerName == null || playerName.isBlank()) {
                sendJson(exchange, 400,
                        "{\"error\":\"Player name is required.\"}");
                return;
            }

            if (playerName.length() > 100) {
                sendJson(exchange, 400,
                        "{\"error\":\"Player name is too long.\"}");
                return;
            }

            MultiplayerRoom room =
                    MultiplayerManager.createRoom(
                            playerName.trim(),
                            maxPlayers,
                            category
                    );

            String json =
                    "{"
                    + "\"groupId\":\"" + room.getGroupId() + "\","
                    + "\"playerToken\":\"" + room.getHostToken() + "\","
                    + "\"playerName\":\""
                    + jsonEscape(playerName.trim()) + "\","
                    + "\"category\":\""
                    + jsonEscape(room.getCategory()) + "\","
                    + "\"maxPlayers\":" + room.getMaxPlayers()
                    + "}";

            sendJson(exchange, 200, json);

            logActivity(playerName + " created multiplayer group "
                    + room.getGroupId());

        } catch (IllegalArgumentException | IllegalStateException e) {

            sendJson(exchange, 400,
                    "{\"error\":\"" + jsonEscape(e.getMessage()) + "\"}");

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(exchange, 500,
                    "{\"error\":\"Unable to create group.\"}");
        }
    }

    // =====================================================
    // MULTIPLAYER: JOIN GROUP
    // =====================================================

    private static void handleMultiplayerJoin(HttpExchange exchange)
            throws IOException {

        if (!isMethod(exchange, "POST")) {
            sendJson(exchange, 405,
                    "{\"error\":\"POST required.\"}");
            return;
        }

        try {

            String body = readBody(exchange);

            String groupId =
                    getJsonString(body, "groupId");

            String playerName =
                    getJsonString(body, "playerName");

            MultiplayerPlayer player =
                    MultiplayerManager.joinRoom(groupId, playerName);

            String json =
                    "{"
                    + "\"groupId\":\"" + groupId + "\","
                    + "\"playerToken\":\"" + player.getToken() + "\","
                    + "\"playerName\":\""
                    + jsonEscape(player.getName()) + "\""
                    + "}";

            sendJson(exchange, 200, json);

            logActivity(player.getName()
                    + " joined multiplayer group " + groupId);

        } catch (IllegalArgumentException | IllegalStateException e) {

            sendJson(exchange, 400,
                    "{\"error\":\"" + jsonEscape(e.getMessage()) + "\"}");

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(exchange, 500,
                    "{\"error\":\"Unable to join group.\"}");
        }
    }

    // =====================================================
    // MULTIPLAYER: GET ROOM INFORMATION
    // =====================================================

    private static void handleMultiplayerRoom(HttpExchange exchange)
            throws IOException {

        if (!isMethod(exchange, "GET")) {
            sendJson(exchange, 405,
                    "{\"error\":\"GET required.\"}");
            return;
        }

        try {

            Map<String, String> params =
                    getQueryParameters(exchange);

            String groupId = params.get("groupId");
            String token = params.get("token");

            MultiplayerRoom room =
                    MultiplayerManager.getRoom(groupId);

            if (room == null) {
                sendJson(exchange, 404,
                        "{\"error\":\"Group not found. The host may have left.\"}");
                return;
            }

            synchronized (room) {

                MultiplayerPlayer me = room.getPlayer(token);

                if (me == null) {
                    sendJson(exchange, 403,
                            "{\"error\":\"Invalid player session.\"}");
                    return;
                }

                List<MultiplayerPlayer> players =
                        room.getPlayers();

                StringBuilder json = new StringBuilder();

                json.append("{");

                json.append("\"groupId\":\"")
                    .append(room.getGroupId())
                    .append("\",");

                json.append("\"category\":\"")
                    .append(jsonEscape(room.getCategory()))
                    .append("\",");

                json.append("\"maxPlayers\":")
                    .append(room.getMaxPlayers())
                    .append(",");

                json.append("\"playerCount\":")
                    .append(players.size())
                    .append(",");

                json.append("\"status\":\"")
                    .append(room.getStatus())
                    .append("\",");

                json.append("\"isHost\":")
                    .append(room.isHost(token))
                    .append(",");

                json.append("\"allPlayersReady\":")
                    .append(room.allPlayersReady())
                    .append(",");

                json.append("\"isReady\":")
                    .append(me.isReady())
                    .append(",");

                json.append("\"myAnsweredCount\":")
                .append(me.getAnsweredCount())
                .append(",");

            json.append("\"myFinished\":")
                .append(me.isFinished())
                .append(",");

            long remainingTimeMs = me.isFinished()
                    ? 0
                    : me.getRemainingTimeMs();

            json.append("\"remainingTimeMs\":")
                .append(remainingTimeMs)
                .append(",");

            json.append("\"players\":[");

                for (int i = 0; i < players.size(); i++) {

                    MultiplayerPlayer player = players.get(i);

                    if (i > 0) {
                        json.append(",");
                    }

                    json.append("{");

                    json.append("\"name\":\"")
                        .append(jsonEscape(player.getName()))
                        .append("\",");

                    json.append("\"host\":")
                        .append(player.isHost())
                        .append(",");

                    json.append("\"ready\":")
                        .append(player.isReady())
                        .append(",");

                    json.append("\"finished\":")
                        .append(player.isFinished());

                    json.append("}");
                }

                json.append("]");

                // Send the shared questions after the host starts.
                // Correct answer indices are NOT sent to browsers.
                if (room.isStarted()) {

                    json.append(",\"questions\":");

                    appendQuestions(json, room.getQuestions());
                }

                json.append("}");

                sendJson(exchange, 200, json.toString());
            }

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(exchange, 500,
                    "{\"error\":\"Unable to retrieve group information.\"}");
        }
    }

    // =====================================================
    // MULTIPLAYER: handleMultiplayerCategory
    // =====================================================
    
    private static void handleMultiplayerCategory(HttpExchange exchange)
            throws IOException {

        if (!isMethod(exchange, "POST")) {
            sendJson(exchange, 405,
                    "{\"error\":\"POST required.\"}");
            return;
        }

        try {
            String body = readBody(exchange);

            String groupId = getJsonString(body, "groupId");
            String token = getJsonString(body, "playerToken");
            String category = getJsonString(body, "category");

            if (groupId == null || groupId.isBlank()
                    || token == null || token.isBlank()
                    || category == null || category.isBlank()) {

                sendJson(exchange, 400,
                        "{\"error\":\"Missing required information.\"}");
                return;
            }

            final String selectedCategory = category.trim();

            // Check whether the selected category exists.
            boolean validCategory = "ALL".equals(category);

            if (!validCategory) {
                List<String> categories = service.getCategories();

                validCategory = categories.stream()
                        .anyMatch(c -> c.equals(category));
            }

            if (!validCategory) {
                sendJson(exchange, 400,
                        "{\"error\":\"Invalid category.\"}");
                return;
            }

            MultiplayerRoom room =
                    MultiplayerManager.getRoom(groupId);

            if (room == null) {
                sendJson(exchange, 404,
                        "{\"error\":\"Group not found.\"}");
                return;
            }

            synchronized (room) {

                // Only the host can change the category.
                if (!room.isHost(token)) {
                    sendJson(exchange, 403,
                            "{\"error\":\"Only the host can change the category.\"}");
                    return;
                }

                if (room.isStarted() || room.isFinished()) {
                    sendJson(exchange, 409,
                            "{\"error\":\"Category cannot be changed after the quiz starts.\"}");
                    return;
                }

                boolean changed = room.setCategory(selectedCategory);

                if (!changed) {
                    sendJson(exchange, 409,
                            "{\"error\":\"Unable to change category. The game may have started.\"}");
                    return;
                }

                String json =
                        "{"
                        + "\"success\":true,"
                        + "\"category\":\""
                        + jsonEscape(room.getCategory())
                        + "\""
                        + "}";

                sendJson(exchange, 200, json);

                logActivity("Multiplayer group " + groupId
                        + " changed category to " + selectedCategory);
            }

        } catch (IllegalArgumentException | IllegalStateException e) {
            sendJson(exchange, 400,
                    "{\"error\":\""
                    + jsonEscape(e.getMessage())
                    + "\"}");

        } catch (Exception e) {
            e.printStackTrace();

            sendJson(exchange, 500,
                    "{\"error\":\"Unable to change category.\"}");
        }
    }
    
    // =====================================================
    // MULTIPLAYER: READY / NOT READY
    // =====================================================

    private static void handleMultiplayerReady(HttpExchange exchange)
            throws IOException {

        if (!isMethod(exchange, "POST")) {
            sendJson(exchange, 405,
                    "{\"error\":\"POST required.\"}");
            return;
        }

        try {

            String body = readBody(exchange);

            String groupId =
                    getJsonString(body, "groupId");

            String token =
                    getJsonString(body, "playerToken");

            boolean ready =
                    getJsonBoolean(body, "ready");

            MultiplayerRoom room =
                    MultiplayerManager.getRoom(groupId);

            if (room == null) {
                sendJson(exchange, 404,
                        "{\"error\":\"Group not found.\"}");
                return;
            }

            synchronized (room) {

                MultiplayerPlayer player =
                        room.getPlayer(token);

                if (player == null) {
                    sendJson(exchange, 403,
                            "{\"error\":\"Invalid player session.\"}");
                    return;
                }

                if (room.isStarted()) {
                    sendJson(exchange, 409,
                            "{\"error\":\"The game has already started.\"}");
                    return;
                }

                player.setReady(ready);

                sendJson(exchange, 200,
                        "{\"success\":true,\"ready\":"
                        + player.isReady() + "}");
            }

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(exchange, 500,
                    "{\"error\":\"Unable to update ready status.\"}");
        }
    }

    // =====================================================
    // MULTIPLAYER: HOST STARTS GAME
    // =====================================================

    private static void handleMultiplayerStart(HttpExchange exchange)
            throws IOException {

        if (!isMethod(exchange, "POST")) {
            sendJson(exchange, 405,
                    "{\"error\":\"POST required.\"}");
            return;
        }

        try {

            String body = readBody(exchange);

            String groupId =
                    getJsonString(body, "groupId");

            String token =
                    getJsonString(body, "playerToken");

            MultiplayerRoom room =
                    MultiplayerManager.getRoom(groupId);

            if (room == null) {
                sendJson(exchange, 404,
                        "{\"error\":\"Group not found.\"}");
                return;
            }

            synchronized (room) {

                if (!room.isHost(token)) {
                    sendJson(exchange, 403,
                            "{\"error\":\"Only the host can start the game.\"}");
                    return;
                }

                if (room.getPlayerCount() < 2) {
                    sendJson(exchange, 400,
                            "{\"error\":\"At least two players are required.\"}");
                    return;
                }

                if (!room.allPlayersReady()) {
                    sendJson(exchange, 409,
                            "{\"error\":\"Not all players are ready.\"}");
                    return;
                }

                if (room.isStarted() || room.isFinished()) {
                    sendJson(exchange, 409,
                            "{\"error\":\"Game already started or finished. Use rematch.\"}");
                    return;
                }

                // Load questions ONCE.
                // Every player receives the same question set.
                List<Question> questions =
                        service.getQuizQuestions(room.getCategory());

                if (questions == null || questions.isEmpty()) {
                    sendJson(exchange, 500,
                            "{\"error\":\"Unable to load quiz questions.\"}");
                    return;
                }

                boolean started = room.startGame(questions);

                if (!started) {
                    sendJson(exchange, 409,
                            "{\"error\":\"Unable to start game.\"}");
                    return;
                }

             // Each player's first question timer will start
             // when their quiz page requests the question.
                
                sendJson(exchange, 200,
                        "{\"success\":true,\"status\":\"PLAYING\"}");

                logActivity("Multiplayer group "
                        + groupId + " started.");
            }

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(exchange, 500,
                    "{\"error\":\"Unable to start multiplayer game.\"}");
        }
    }

    // =====================================================
    // MULTIPLAYER: SUBMIT ANSWER
    // =====================================================

    private static void handleMultiplayerAnswer(HttpExchange exchange)
            throws IOException {

        if (!isMethod(exchange, "POST")) {
            sendJson(exchange, 405,
                    "{\"error\":\"POST required.\"}");
            return;
        }

        try {

            String body = readBody(exchange);

            String groupId =
                    getJsonString(body, "groupId");

            String token =
                    getJsonString(body, "playerToken");

            int questionIndex =
                    getJsonInteger(body, "questionIndex");

            int answer =
                    getJsonInteger(body, "answer");

            int timeMs =
                    getJsonInteger(body, "timeMs");

            MultiplayerRoom room =
                    MultiplayerManager.getRoom(groupId);

            if (room == null) {
                sendJson(exchange, 404,
                        "{\"error\":\"Group not found. The host may have left.\"}");
                return;
            }

            synchronized (room) {

                MultiplayerPlayer player =
                        room.getPlayer(token);

                if (player == null) {
                    sendJson(exchange, 403,
                            "{\"error\":\"Invalid player session.\"}");
                    return;
                }

                if (!room.isStarted() || room.isFinished()) {
                    sendJson(exchange, 409,
                            "{\"error\":\"The quiz is not accepting answers.\"}");
                    return;
                }

                if (player.isFinished()) {
                    sendJson(exchange, 409,
                            "{\"error\":\"You have already finished.\"}");
                    return;
                }

                List<Question> questions =
                        room.getQuestions();

                // Enforce the expected question sequence.
                if (questionIndex != player.getAnsweredCount()) {
                    sendJson(exchange, 409,
                            "{\"error\":\"Invalid question sequence.\"}");
                    return;
                }

                if (questionIndex < 0
                        || questionIndex >= questions.size()) {

                    sendJson(exchange, 400,
                            "{\"error\":\"Invalid question number.\"}");
                    return;
                }

                if (answer < -1 || answer > 3) {
                    sendJson(exchange, 400,
                            "{\"error\":\"Invalid answer.\"}");
                    return;
                }

                // Calculate answer time using the server clock.
                long serverElapsed = player.getElapsedTimeMs();

                // Check whether the question timer has expired.
                boolean timedOut = player.isQuestionTimeExpired();

                // If time expired, record -1 (unanswered).
                int finalAnswer = timedOut ? -1 : answer;

                // Get the current question and its correct answer.
                Question currentQuestion = questions.get(questionIndex);

                boolean isCorrect = !timedOut
                        && finalAnswer == currentQuestion.getAnswer();

                System.out.println(
                        "[ANSWER DEBUG] Player: " + player.getName()
                        + " | Question: " + questionIndex
                        + " | Received answer index: " + finalAnswer
                        + " | Selected option: "
                        + (finalAnswer >= 0
                                ? currentQuestion.getOptions()[finalAnswer]
                                : "TIMEOUT")
                        + " | Correct answer index: "
                        + currentQuestion.getAnswer()
                        + " | Correct answer: "
                        + currentQuestion.getOptions()[currentQuestion.getAnswer()]
                        + " | isCorrect: " + isCorrect
                );
                
                String correctAnswer = currentQuestion.getOptions()[
                        currentQuestion.getAnswer()
                ];
                
                long finalTimeMs = timedOut
                        ? TIME_LIMIT * 1000L
                        : serverElapsed;

                if (!player.submitAnswer(finalAnswer, finalTimeMs)) {
                    sendJson(exchange, 409,
                            "{\"error\":\"Answer could not be submitted.\"}");
                    return;
                }

             // Clear the completed question timer.
             // The next timer starts when the next question is displayed.
             player.resetQuestionTimer();
             // The next question timer will start when the player
             // requests the next question after clicking Continue.
                
                boolean finished =
                        player.getAnsweredCount() == questions.size();

                if (finished) {

                    int score = 0;

                    List<Integer> answers =
                            player.getAnswers();

                    // Correct answers stay on the server.
                    for (int i = 0; i < questions.size(); i++) {

                        if (answers.get(i)
                                == questions.get(i).getAnswer()) {

                            score++;
                        }
                    }

                    player.finishQuiz(score);

                    // Check whether everyone has finished.
                    boolean everyoneFinished = true;

                    for (MultiplayerPlayer p : room.getPlayers()) {

                        if (!p.isFinished()) {
                            everyoneFinished = false;
                            break;
                        }
                    }

                    if (everyoneFinished) {
                        room.finishGame();

                        logActivity("Multiplayer group "
                                + groupId + " finished.");
                    }
                }

                long remainingTimeMs = finished
                        ? 0
                        : player.getRemainingTimeMs();

                String response = "{"
                        + "\"success\":true,"
                        + "\"finished\":" + finished + ","
                        + "\"isCorrect\":" + isCorrect + ","
                        + "\"correctAnswer\":\"" + jsonEscape(correctAnswer) + "\","
                        + "\"score\":" + player.getScore() + ","
                        + "\"totalTimeMs\":" + player.getTotalTimeMs() + ","
                        + "\"answeredCount\":" + player.getAnsweredCount() + ","
                        + "\"remainingTimeMs\":" + remainingTimeMs
                        + "}";

                sendJson(exchange, 200, response);
            }

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(exchange, 500,
                    "{\"error\":\"Server error while submitting answer.\"}");
        }
    }
 // ============================================
 // MULTIPLAYER: START QUESTION TIMER
 // ============================================

 private static void handleMultiplayerStartQuestion(
         HttpExchange exchange) throws IOException {

     if (!isMethod(exchange, "POST")) {
         sendJson(exchange, 405,
                 "{\"error\":\"POST required.\"}");
         return;
     }

     try {
         String body = readBody(exchange);

         String groupId = getJsonString(body, "groupId");
         String token = getJsonString(body, "playerToken");

         int questionIndex =
                 getJsonInteger(body, "questionIndex");

         MultiplayerRoom room =
                 MultiplayerManager.getRoom(groupId);

         if (room == null) {
             sendJson(exchange, 404,
                     "{\"error\":\"Group not found.\"}");
             return;
         }

         synchronized (room) {

             MultiplayerPlayer player =
                     room.getPlayer(token);

             if (player == null) {
                 sendJson(exchange, 403,
                         "{\"error\":\"Invalid player session.\"}");
                 return;
             }

             if (!room.isStarted() || room.isFinished()) {
                 sendJson(exchange, 409,
                         "{\"error\":\"The quiz is not active.\"}");
                 return;
             }

             if (player.isFinished()) {
                 sendJson(exchange, 409,
                         "{\"error\":\"You have already finished.\"}");
                 return;
             }

             int expectedQuestion = player.getAnsweredCount();

             if (questionIndex != expectedQuestion) {
                 sendJson(exchange, 409,
                         "{\"error\":\"Invalid question sequence.\"}");
                 return;
             }

             List<Question> questions = room.getQuestions();

             if (questions == null
                     || questionIndex < 0
                     || questionIndex >= questions.size()) {

                 sendJson(exchange, 400,
                         "{\"error\":\"Invalid question number.\"}");
                 return;
             }

             // Starts only if this question's timer
             // has not already been started.
             player.startQuestionTimer();

             long remainingTimeMs =
                     player.getRemainingTimeMs();

             String response = "{"
                     + "\"success\":true,"
                     + "\"questionIndex\":" + questionIndex + ","
                     + "\"remainingTimeMs\":" + remainingTimeMs
                     + "}";

             sendJson(exchange, 200, response);
         }

     } catch (Exception e) {
         e.printStackTrace();

         sendJson(exchange, 500,
                 "{\"error\":\"Unable to start question timer.\"}");
     }
 }
    
    // =====================================================
    // MULTIPLAYER: GET RESULTS AND RANKINGS
    // =====================================================


private static void handleMultiplayerResults(HttpExchange exchange)
        throws IOException {

    if (!isMethod(exchange, "POST")) {
        sendJson(exchange, 405,
                "{\"error\":\"POST required.\"}");
        return;
    }

    try {
        String body = readBody(exchange);

        String groupId =
                getJsonString(body, "groupId");

        String token =
                getJsonString(body, "playerToken");

        MultiplayerRoom room =
                MultiplayerManager.getRoom(groupId);

        if (room == null) {
            sendJson(exchange, 404,
                    "{\"error\":\"Group not found. The host may have left.\"}");
            return;
        }

        synchronized (room) {

            MultiplayerPlayer me =
                    room.getPlayer(token);

            if (me == null || !me.isConnected()) {
                sendJson(exchange, 403,
                        "{\"error\":\"Invalid or disconnected player session.\"}");
                return;
            }

            List<MultiplayerPlayer> players =
                    room.getPlayers();

            int finishedPlayers = 0;

            for (MultiplayerPlayer player : players) {
                if (player.isFinished()) {
                    finishedPlayers++;
                }
            }


StringBuilder json = new StringBuilder();
json.append("{");

json.append("\"status\":\"")
    .append(room.getStatus())
    .append("\",");

// Include original host connection status.
MultiplayerPlayer host =
        room.getPlayer(room.getHostToken());

boolean hostConnected =
        host != null && host.isConnected();

json.append("\"hostConnected\":")
    .append(hostConnected)
    .append(",");


            json.append("\"myFinished\":")
                .append(me.isFinished())
                .append(",");

            json.append("\"myScore\":")
                .append(me.getScore())
                .append(",");

            json.append("\"myTotalTimeMs\":")
                .append(me.getTotalTimeMs())
                .append(",");

            json.append("\"finishedPlayers\":")
                .append(finishedPlayers)
                .append(",");

            json.append("\"totalPlayers\":")
                .append(players.size())
                .append(",");

            // List disconnected players for notifications.
            json.append("\"disconnectedPlayers\":[");

            boolean firstDisconnected = true;

            for (MultiplayerPlayer player : players) {

                if (!player.isConnected()) {

                    if (!firstDisconnected) {
                        json.append(",");
                    }

                    json.append("\"")
                        .append(jsonEscape(player.getName()))
                        .append("\"");

                    firstDisconnected = false;
                }
            }

            json.append("],");

            json.append("\"rankings\":[");

            if (room.isFinished()) {

                List<MultiplayerPlayer> ranked =
                        new ArrayList<>(players);

                // Highest score first.
                // Lowest total time wins a tie.
                ranked.sort((a, b) -> {

                    int scoreCompare = Integer.compare(
                            b.getScore(),
                            a.getScore()
                    );

                    if (scoreCompare != 0) {
                        return scoreCompare;
                    }

                    return Long.compare(
                            a.getTotalTimeMs(),
                            b.getTotalTimeMs()
                    );
                });

                for (int i = 0; i < ranked.size(); i++) {

                    MultiplayerPlayer player = ranked.get(i);

                    if (i > 0) {
                        json.append(",");
                    }

                    json.append("{");

                    json.append("\"name\":\"")
                        .append(jsonEscape(player.getName()))
                        .append("\",");

                    json.append("\"score\":")
                        .append(player.getScore())
                        .append(",");

                    json.append("\"totalTimeMs\":")
                        .append(player.getTotalTimeMs())
                        .append(",");

                    // Connection status for the ranking.
                    json.append("\"connected\":")
                        .append(player.isConnected());

                    json.append("}");
                }
            }

            json.append("]}");

            sendJson(exchange, 200, json.toString());
        }

    } catch (Exception e) {

        e.printStackTrace();

        sendJson(exchange, 500,
                "{\"error\":\"Unable to retrieve multiplayer results.\"}");
    }
}

    
    // =====================================================
    // MULTIPLAYER: handleMultiplayerRematch
    // =====================================================
  
    private static void handleMultiplayerRematch(
            HttpExchange exchange) throws IOException {

        if (!isMethod(exchange, "POST")) {
            sendJson(exchange, 405,
                    "{\"success\":false,\"message\":\"Method not allowed\"}");
            return;
        }

        String body = readBody(exchange);

        String groupId = getJsonString(body, "groupId");
        String playerToken = getJsonString(body, "playerToken");

        MultiplayerRoom room = MultiplayerManager.getRoom(groupId);

        if (room == null) {
            sendJson(exchange, 404,
                    "{\"success\":false,\"message\":\"Group not found\"}");
            return;
        }

        synchronized (room) {

            MultiplayerPlayer player = room.getPlayer(playerToken);

            if (player == null) {
                sendJson(exchange, 403,
                        "{\"success\":false,\"message\":\"Player not found\"}");
                return;
            }

            if (!room.isHost(playerToken)) {
                sendJson(exchange, 403,
                        "{\"success\":false,\"message\":\"Only the host can start a rematch\"}");
                return;
            }

            boolean reset = room.resetForNewGame();

            if (!reset) {
                sendJson(exchange, 400,
                        "{\"success\":false,\"message\":\"Cannot restart this game yet\"}");
                return;
            }
        }

        sendJson(exchange, 200,
                "{\"success\":true,\"status\":\"WAITING\"}");
    }
    
    // =====================================================
    // MULTIPLAYER: LEAVE GROUP
    // =====================================================

    private static void handleMultiplayerLeave(HttpExchange exchange)
            throws IOException {

        if (!isMethod(exchange, "POST")) {
            sendJson(exchange, 405,
                    "{\"error\":\"POST required.\"}");
            return;
        }

        try {

            String body = readBody(exchange);

            String groupId =
                    getJsonString(body, "groupId");

            String token =
                    getJsonString(body, "playerToken");

            boolean removed =
                    MultiplayerManager.removePlayer(groupId, token);

            if (!removed) {
                sendJson(exchange, 404,
                        "{\"error\":\"Player or group not found.\"}");
                return;
            }

            sendJson(exchange, 200,
                    "{\"success\":true,\"message\":\"Left group.\"}");

            logActivity("Player left multiplayer group " + groupId);

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(exchange, 500,
                    "{\"error\":\"Unable to leave group.\"}");
        }
    }

    // =====================================================
    // MULTIPLAYER: handleMultiplayerHeartbeat
    // =====================================================
    
    private static void handleMultiplayerHeartbeat(
            HttpExchange exchange
    ) throws IOException {

        if (!isMethod(exchange, "POST")) {
            sendJson(exchange, 405,
                    "{\"error\":\"POST required.\"}");
            return;
        }

        try {

            String body = readBody(exchange);

            String groupId = getJsonString(body, "groupId");
            String token = getJsonString(body, "playerToken");

            MultiplayerRoom room =
                    MultiplayerManager.getRoom(groupId);

            if (room == null) {
                sendJson(exchange, 404,
                        "{\"error\":\"Group not found.\"}");
                return;
            }

            synchronized (room) {

                MultiplayerPlayer player = room.getPlayer(token);

                if (player == null || !player.isConnected()) {
                    sendJson(exchange, 403,
                            "{\"error\":\"Invalid or disconnected player session.\"}");
                    return;
                }

                player.heartbeat();

                sendJson(exchange, 200,
                        "{\"success\":true}");
            }

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(exchange, 500,
                    "{\"error\":\"Heartbeat failed.\"}");
        }
    }

 // =====================================================
 // CUSTOM AI - GENERATE QUIZ
 // =====================================================

 private static void handleCustomAIGenerate(HttpExchange exchange)
         throws IOException {

     if (!isMethod(exchange, "POST")) {
         sendJson(exchange, 405,
                 "{\"error\":\"POST required.\"}");
         return;
     }

     // Limit the request body to approximately 7 MB.
     // This allows a 5 MB file encoded as Base64.
     byte[] requestBytes = exchange.getRequestBody()
             .readNBytes(7 * 1024 * 1024 + 1);

     if (requestBytes.length > 7 * 1024 * 1024) {
         sendJson(exchange, 413,
                 "{\"error\":\"Request is too large. Maximum file size is 5 MB.\"}");
         return;
     }

     try {
         String requestBody = new String(
                 requestBytes, StandardCharsets.UTF_8);

         JSONObject request = new JSONObject(requestBody);

         String sourceType = request.optString("sourceType", "");
         String source = request.optString("source", "");
         int numberOfQuestions =
                 request.optInt("numberOfQuestions", -1);
         String difficulty = request.optString("difficulty", "");

         if (source.isEmpty()) {
             sendJson(exchange, 400,
                     "{\"error\":\"Please provide a quiz source.\"}");
             return;
         }

         AIQuestionGenerator generator = new AIQuestionGenerator();

         boolean useSampleGenerator = !GeminiConfig.isConfigured();
         
         JSONArray questions;

         switch (sourceType.toLowerCase()) {

             case "topic":
            	 if (useSampleGenerator) {
            		    questions = generator.generateSampleQuestions(
            		            generator.prepareTopic(source),
            		            numberOfQuestions,
            		            difficulty
            		    );
            		} else {
            		    questions = generator.generateFromTopic(
            		            source,
            		            numberOfQuestions,
            		            difficulty
            		    );
            		}
                 break;

             case "pdf":
             case "txt":

                 byte[] fileBytes;

                 try {
                     fileBytes = Base64.getDecoder().decode(source);
                 } catch (IllegalArgumentException e) {
                     sendJson(exchange, 400,
                             "{\"error\":\"Invalid Base64 file data.\"}");
                     return;
                 }

                 if (fileBytes.length == 0
                         || fileBytes.length > MAX_CUSTOM_AI_FILE_SIZE) {

                     sendJson(exchange, 400,
                             "{\"error\":\"File must be between 1 byte and 5 MB.\"}");
                     return;
                 }

                 if ("pdf".equalsIgnoreCase(sourceType)) {
                	 if (useSampleGenerator) {
                		    String extractedText =
                		            generator.extractTextFromPdf(fileBytes);
 
                		    questions = generator.generateSampleQuestions(
                		            extractedText,
                		            numberOfQuestions,
                		            difficulty
                		    );
                		} else {
                		    questions = generator.generateFromPdf(
                		            fileBytes,
                		            numberOfQuestions,
                		            difficulty
                		    );
                		}
                 } else {
                	 if (useSampleGenerator) {
                		    String extractedText =
                		            generator.extractTextFromTxt(fileBytes);
 
                		    questions = generator.generateSampleQuestions(
                		            extractedText,
                		            numberOfQuestions,
                		            difficulty
                		    );
                		} else {
                		    questions = generator.generateFromTxt(
                		            fileBytes,
                		            numberOfQuestions,
                		            difficulty
                		    );
                		}
                 }

                 break;

             default:
                 sendJson(exchange, 400,
                         "{\"error\":\"Invalid source type.\"}");
                 return;
         }

         // Store complete questions privately on the server.
         // Correct answers and explanations are NOT sent to the browser.
         String sessionId = UUID.randomUUID().toString();

         CustomAIQuizSession quizSession =
                 new CustomAIQuizSession(sessionId, questions);

         customAIProgressSessions.put(sessionId, quizSession);

         JSONObject response = new JSONObject();

         response.put("sessionId", sessionId);

         response.put("questionCount", questions.length());

         sendJson(exchange, 200, response.toString());

     } catch (org.json.JSONException e) {

         sendJson(exchange, 400,
                 "{\"error\":\"Invalid request data.\"}");

     } catch (IOException e) {

    	    System.err.println("CUSTOM AI GENERATION ERROR:");
    	    e.printStackTrace();

    	    String message = e.getMessage();

    	    if (message == null || message.isBlank()) {
    	        message = e.getClass().getName();
    	    }

    	    try {
    	        sendJson(exchange, 502,
    	                new JSONObject()
    	                        .put("error", message)
    	                        .toString());
    	    } catch (IOException sendError) {
    	        sendError.printStackTrace();
    	    }
    	}
 }
    
//=====================================================
//CUSTOM AI - GET CURRENT QUESTION
//=====================================================

private static void handleCustomAIQuestion(HttpExchange exchange)
      throws IOException {

  if (!isMethod(exchange, "GET")) {
      sendJson(exchange, 405,
              "{\"error\":\"GET required.\"}");
      return;
  }

  Map<String, String> params =
          parseQuery(exchange.getRequestURI().getRawQuery());

  String sessionId = params.get("sessionId");

  if (sessionId == null || sessionId.isBlank()) {
      sendJson(exchange, 400,
              "{\"error\":\"Missing session ID.\"}");
      return;
  }

  CustomAIQuizSession session =
          customAIProgressSessions.get(sessionId);

  if (session == null) {
      sendJson(exchange, 404,
              "{\"error\":\"Quiz session not found.\"}");
      return;
  }

  synchronized (session) {

      if (session.submitted
              || session.currentQuestion >= session.questions.length()) {

          sendJson(exchange, 400,
                  "{\"error\":\"Quiz has already finished.\"}");
          return;
      }

      JSONObject question =
              session.questions.getJSONObject(session.currentQuestion);

      JSONObject response = new JSONObject();

      response.put("questionNumber", session.currentQuestion + 1);

      response.put("totalQuestions", session.questions.length());

      response.put("question",
              question.getString("question"));

      response.put("options",
              question.getJSONArray("options"));

      response.put("remainingTimeMs",
              session.getRemainingTimeMs());

      response.put("waitingForNext", session.waitingForNext);

      sendJson(exchange, 200, response.toString());
  }
}
 

private static void handleCustomAIAnswer(HttpExchange exchange)
        throws IOException {

    if (!isMethod(exchange, "POST")) {
        sendJson(exchange, 405,
                "{\"error\":\"POST required.\"}");
        return;
    }

    try {

        byte[] bodyBytes = exchange.getRequestBody()
                .readNBytes(64 * 1024 + 1);

        if (bodyBytes.length > 64 * 1024) {
            sendJson(exchange, 413,
                    "{\"error\":\"Request is too large.\"}");
            return;
        }

        JSONObject request = new JSONObject(
                new String(bodyBytes, StandardCharsets.UTF_8));

        String sessionId = request.optString("sessionId", "");
        int selectedAnswer = request.optInt("answer", -1);

        if (sessionId.isBlank()) {
            sendJson(exchange, 400,
                    "{\"error\":\"Missing session ID.\"}");
            return;
        }

        // -1 means timeout. Values 0-3 are normal answers.
        if (selectedAnswer < -1 || selectedAnswer > 3) {
            sendJson(exchange, 400,
                    "{\"error\":\"Invalid answer.\"}");
            return;
        }

        CustomAIQuizSession session =
                customAIProgressSessions.get(sessionId);

        if (session == null) {
            sendJson(exchange, 404,
                    "{\"error\":\"Quiz session not found.\"}");
            return;
        }

        synchronized (session) {

            if (session.submitted
                    || session.currentQuestion >= session.questions.length()) {

                sendJson(exchange, 400,
                        "{\"error\":\"Quiz has already finished.\"}");
                return;
            }

            if (session.waitingForNext) {
                sendJson(exchange, 409,
                        "{\"error\":\"This question has already been answered.\"}");
                return;
            }

            JSONObject question = session.questions
                    .getJSONObject(session.currentQuestion);

            int correctAnswer = question.getInt("answer");

            // Check the actual server-side deadline.
            boolean timedOut = session.getRemainingTimeMs() <= 0;

            // Do not allow clients to submit -1 before timeout.
            if (selectedAnswer == -1 && !timedOut) {
                sendJson(exchange, 400,
                        "{\"error\":\"The timer has not expired yet.\"}");
                return;
            }

            long elapsedTime = System.currentTimeMillis()
                    - session.questionStartTime;

            elapsedTime = Math.min(
                    TIME_LIMIT * 1000L,
                    Math.max(0, elapsedTime));

            boolean correct = !timedOut
                    && selectedAnswer == correctAnswer;

            if (correct) {
                session.score++;
            }

            // Record -1 for unanswered timed-out questions.
            session.answers.add(
                    timedOut ? -1 : selectedAnswer);

            session.questionTimesMs.add(elapsedTime);

            session.totalTimeMs += elapsedTime;

            session.lastCorrect = correct;
            session.lastTimedOut = timedOut;

            session.lastCorrectAnswer =
                    question.getJSONArray("options")
                            .getString(correctAnswer);

            // Enable the Next button.
            session.waitingForNext = true;

            JSONObject response = new JSONObject();

            response.put("correct", correct);
            response.put("timedOut", timedOut);

            response.put("correctAnswer",
                    session.lastCorrectAnswer);

            response.put("explanation",
                    question.optString("explanation", ""));

            response.put("score", session.score);

            response.put("questionNumber",
                    session.currentQuestion + 1);

            sendJson(exchange, 200, response.toString());
        }

    } catch (org.json.JSONException e) {

        sendJson(exchange, 400,
                "{\"error\":\"Invalid answer request.\"}");
    }
}


private static void handleCustomAINext(HttpExchange exchange)
        throws IOException {

    if (!isMethod(exchange, "POST")) {
        sendJson(exchange, 405,
                "{\"error\":\"POST required.\"}");
        return;
    }

    try {
        byte[] bodyBytes = exchange.getRequestBody()
                .readNBytes(64 * 1024 + 1);

        if (bodyBytes.length > 64 * 1024) {
            sendJson(exchange, 413,
                    "{\"error\":\"Request is too large.\"}");
            return;
        }

        JSONObject request = new JSONObject(
                new String(bodyBytes, StandardCharsets.UTF_8));

        String sessionId = request.optString("sessionId", "");

        if (sessionId.isBlank()) {
            sendJson(exchange, 400,
                    "{\"error\":\"Missing session ID.\"}");
            return;
        }

        CustomAIQuizSession session =
                customAIProgressSessions.get(sessionId);

        if (session == null) {
            sendJson(exchange, 404,
                    "{\"error\":\"Quiz session not found.\"}");
            return;
        }

        synchronized (session) {

            if (session.submitted) {
                sendJson(exchange, 400,
                        "{\"error\":\"Quiz has already finished.\"}");
                return;
            }

            if (!session.waitingForNext) {
                sendJson(exchange, 409,
                        "{\"error\":\"Please answer the current question first.\"}");
                return;
            }

            if (session.currentQuestion
                    >= session.questions.length() - 1) {

                session.submitted = true;

                JSONObject result = new JSONObject();

                result.put("completed", true);
                result.put("score", session.score);
                result.put("totalQuestions",
                        session.questions.length());
                result.put("totalTimeMs", session.totalTimeMs);

                sendJson(exchange, 200, result.toString());
                return;
            }

            session.currentQuestion++;

            session.waitingForNext = false;

            session.lastCorrect = false;
            session.lastTimedOut = false;
            session.lastCorrectAnswer = "";

            session.startQuestionTimer();

            JSONObject response = new JSONObject();

            response.put("completed", false);
            response.put("questionNumber",
                    session.currentQuestion + 1);
            response.put("totalQuestions",
                    session.questions.length());

            sendJson(exchange, 200, response.toString());
        }

    } catch (org.json.JSONException e) {

        sendJson(exchange, 400,
                "{\"error\":\"Invalid next-question request.\"}");
    }
}

    // =====================================================
    // SERIALIZE QUESTIONS
    // =====================================================

    private static void appendQuestions(
            StringBuilder json,
            List<Question> questions
    ) {

        json.append("[");

        for (int i = 0; i < questions.size(); i++) {

            Question question = questions.get(i);

            if (i > 0) {
                json.append(",");
            }

            json.append("{");

            json.append("\"question\":\"")
                .append(jsonEscape(question.getQuestion()))
                .append("\",");

            json.append("\"options\":[");

            String[] options = question.getOptions();

            for (int j = 0; j < options.length; j++) {

                if (j > 0) {
                    json.append(",");
                }

                json.append("\"")
                    .append(jsonEscape(options[j]))
                    .append("\"");
            }

            json.append("]}");
        }

        json.append("]");
    }

    // =====================================================
    // READ REQUEST BODY
    // =====================================================

    private static String readBody(HttpExchange exchange)
            throws IOException {

        try (InputStream input = exchange.getRequestBody()) {

            return new String(
                    input.readAllBytes(),
                    StandardCharsets.UTF_8
            );
        }
    }

    // =====================================================
    // HTTP METHOD CHECK
    // =====================================================

    private static boolean isMethod(
            HttpExchange exchange,
            String method
    ) {

        return method.equalsIgnoreCase(
                exchange.getRequestMethod()
        );
    }

    // =====================================================
    // JSON STRING PARSER
    // =====================================================

    private static String getJsonString(
            String json,
            String key
    ) {

        if (json == null || key == null) {
            return null;
        }

        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(key)
                + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\""
        );

        Matcher matcher = pattern.matcher(json);

        if (matcher.find()) {
            return jsonUnescape(matcher.group(1));
        }

        return null;
    }

    // =====================================================
    // JSON INTEGER PARSER
    // =====================================================

    private static int getJsonInteger(
            String json,
            String key
    ) {

        if (json == null || key == null) {
            return 0;
        }

        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(key)
                + "\"\\s*:\\s*(-?\\d+)"
        );

        Matcher matcher = pattern.matcher(json);

        if (matcher.find()) {

            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException e) {
                return 0;
            }
        }

        return 0;
    }

    // =====================================================
    // JSON LONG PARSER
    // =====================================================

    private static long getJsonLong(
            String json,
            String key
    ) {

        if (json == null || key == null) {
            return 0;
        }

        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(key)
                + "\"\\s*:\\s*(-?\\d+)"
        );

        Matcher matcher = pattern.matcher(json);

        if (matcher.find()) {

            try {
                return Long.parseLong(matcher.group(1));
            } catch (NumberFormatException e) {
                return 0;
            }
        }

        return 0;
    }

    // =====================================================
    // JSON BOOLEAN PARSER
    // =====================================================

    private static boolean getJsonBoolean(
            String json,
            String key
    ) {

        if (json == null || key == null) {
            return false;
        }

        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(key)
                + "\"\\s*:\\s*(true|false)",
                Pattern.CASE_INSENSITIVE
        );

        Matcher matcher = pattern.matcher(json);

        return matcher.find()
                && Boolean.parseBoolean(matcher.group(1));
    }

    // =====================================================
    // JSON INTEGER ARRAY PARSER
    // =====================================================

    private static List<Integer> getJsonIntegerArray(
            String json,
            String key
    ) {

        if (json == null || key == null) {
            return null;
        }

        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(key)
                + "\"\\s*:\\s*\\[([^\\]]*)\\]"
        );

        Matcher matcher = pattern.matcher(json);

        if (!matcher.find()) {
            return null;
        }

        String arrayContent = matcher.group(1);

        List<Integer> result = new ArrayList<>();

        Pattern numberPattern = Pattern.compile("-?\\d+");

        Matcher numberMatcher =
                numberPattern.matcher(arrayContent);

        while (numberMatcher.find()) {

            try {
                result.add(
                        Integer.parseInt(numberMatcher.group())
                );
            } catch (NumberFormatException e) {
                return null;
            }
        }

        return result;
    }

    // =====================================================
    // JSON ESCAPE
    // =====================================================

    private static String jsonEscape(String value) {

        if (value == null) {
            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // =====================================================
    // JSON UNESCAPE
    // =====================================================

    private static String jsonUnescape(String value) {

        if (value == null) {
            return null;
        }

        StringBuilder result = new StringBuilder();

        boolean escaped = false;

        for (int i = 0; i < value.length(); i++) {

            char c = value.charAt(i);

            if (escaped) {

                switch (c) {

                    case 'n':
                        result.append('\n');
                        break;

                    case 'r':
                        result.append('\r');
                        break;

                    case 't':
                        result.append('\t');
                        break;

                    case '"':
                        result.append('"');
                        break;

                    case '\\':
                        result.append('\\');
                        break;

                    case '/':
                        result.append('/');
                        break;

                    default:
                        result.append(c);
                        break;
                }

                escaped = false;

            } else if (c == '\\') {

                escaped = true;

            } else {

                result.append(c);
            }
        }

        if (escaped) {
            result.append('\\');
        }

        return result.toString();
    }

    // =====================================================
    // URL QUERY PARAMETERS
    // =====================================================

    private static Map<String, String> getQueryParameters(
            HttpExchange exchange
    ) throws IOException {

        Map<String, String> params = new ConcurrentHashMap<>();

        String query = exchange.getRequestURI().getRawQuery();

        if (query == null || query.isBlank()) {
            return params;
        }

        for (String pair : query.split("&")) {

            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(
                    parts[0],
                    StandardCharsets.UTF_8
            );

            String value = parts.length > 1
                    ? URLDecoder.decode(
                            parts[1],
                            StandardCharsets.UTF_8
                    )
                    : "";

            params.put(key, value);
        }

        return params;
    }

 // =====================================================
 // PARSE URL QUERY PARAMETERS
 // =====================================================

 private static Map<String, String> parseQuery(String query) {

     Map<String, String> result = new HashMap<>();

     if (query == null || query.isEmpty()) {
         return result;
     }

     for (String pair : query.split("&")) {

         String[] parts = pair.split("=", 2);

         String key = java.net.URLDecoder.decode(
                 parts[0],
                 StandardCharsets.UTF_8
         );

         String value = parts.length > 1
                 ? java.net.URLDecoder.decode(
                         parts[1],
                         StandardCharsets.UTF_8)
                 : "";

         result.put(key, value);
     }

     return result;
 }
    
    // =====================================================
    // SEND HTML RESPONSE
    // =====================================================

    private static void sendHtml(
            HttpExchange exchange,
            String html
    ) throws IOException {

        html = LanguageSupport.injectInto(html);
        byte[] response =
                html.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "text/html; charset=UTF-8"
        );

        exchange.getResponseHeaders().set(
                "Cache-Control",
                "no-cache"
        );

        exchange.sendResponseHeaders(200, response.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(response);
        }
    }

    private static void sendImage(
            HttpExchange exchange,
            String resourcePath,
            String contentType
    ) throws IOException {

        if (!isMethod(exchange, "GET")) {
            sendJson(exchange, 405, "{\"error\":\"GET required.\"}");
            return;
        }

        try (InputStream input =
                     Server.class.getResourceAsStream(resourcePath)) {
            if (input == null) {
                sendJson(exchange, 404, "{\"error\":\"Asset not found.\"}");
                return;
            }

            byte[] response = input.readAllBytes();
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.getResponseHeaders().set(
                    "Cache-Control", "public, max-age=3600");
            exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
            exchange.sendResponseHeaders(200, response.length);

            try (OutputStream output = exchange.getResponseBody()) {
                output.write(response);
            }
        }
    }

    // =====================================================
    // SEND JSON RESPONSE
    // =====================================================

    private static void sendJson(
            HttpExchange exchange,
            int status,
            String json
    ) throws IOException {

        byte[] response =
                json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json; charset=UTF-8"
        );

        exchange.getResponseHeaders().set(
                "Cache-Control",
                "no-cache"
        );

        exchange.sendResponseHeaders(status, response.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(response);
        }
    }

    // =====================================================
    // ACTIVITY LOG
    // =====================================================

    private static void logActivity(String message) {

        System.out.println("[ACTIVITY] " + message);

        try {
            ServerDashboard.logActivity(message);
        } catch (Exception e) {
            // Keep the server running even if dashboard logging fails.
        }
    }

    // =====================================================
    // STOP SERVER
    // =====================================================

    public static synchronized void stopServer() {

        System.out.println("[SERVER] Stopping...");

        running = false;

        if (disconnectMonitor != null) {

            disconnectMonitor.shutdownNow();
            disconnectMonitor = null;
        }
        
        // Stop HTTP server
        if (webServer != null) {

            try {
                webServer.stop(0);
            } catch (Exception e) {
                e.printStackTrace();
            }

            webServer = null;
        }

        // Clear single-player sessions
        sessions.clear();
        customAIProgressSessions.clear();
        customAISessions.clear();
        
        // Remove multiplayer rooms
        // This clears all active groups when the server stops.
        for (String groupId :
                new ArrayList<>(
                        getActiveMultiplayerGroupIds()
                )) {

            MultiplayerManager.removeRoom(groupId);
        }

        // Unbind RMI service
        if (registry != null) {

            try {
                registry.unbind("QuizService");
            } catch (Exception e) {
                // Binding may already be removed.
            }
        }

        // Unexport RMI service
        if (service != null) {

            try {
                UnicastRemoteObject.unexportObject(service, true);
            } catch (Exception e) {
                // Service may already be unexported.
            }

            service = null;
        }

        // Unexport registry
        if (registry != null) {

            try {
                UnicastRemoteObject.unexportObject(registry, true);
            } catch (Exception e) {
                // Registry may already be unexported.
            }

            registry = null;
        }

        startTime = 0;

        System.out.println("[SERVER] Stopped.");

        logActivity("Server stopped.");
    }

    // =====================================================
    // GET ACTIVE MULTIPLAYER GROUP IDS
    // =====================================================

    private static List<String> getActiveMultiplayerGroupIds() {

        return MultiplayerManager.getActiveGroupIds();
    }

    // =====================================================
    // GET SERVICE
    // =====================================================

    public static QuizServiceImpl getService() {
        return service;
    }

    // =====================================================
    // SERVER STATUS
    // =====================================================

    public static boolean isRunning() {
        return running;
    }

    // =====================================================
    // SERVER UPTIME
    // =====================================================

    public static long getUptime() {

        if (!running || startTime == 0) {
            return 0;
        }

        return System.currentTimeMillis() - startTime;
    }

    private static void handleHealth(HttpExchange exchange)
            throws IOException {

        if (!isMethod(exchange, "GET")) {
            sendJson(exchange, 405,
                    "{\"error\":\"GET required.\"}");
            return;
        }

        sendJson(exchange, 200, "{\"success\":true}");
    }
    
    // =====================================================
    // MAIN
    // =====================================================

    public static void main(String[] args) {

        java.awt.EventQueue.invokeLater(() -> {

            ServerDashboard dashboard =
                    new ServerDashboard();

            dashboard.setVisible(true);
        });
    }    
}
