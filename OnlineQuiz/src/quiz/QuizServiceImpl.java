package quiz;

import java.rmi.server.UnicastRemoteObject;
import java.rmi.RemoteException;
import java.rmi.server.RemoteServer;
import java.rmi.server.ServerNotActiveException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class QuizServiceImpl extends UnicastRemoteObject
        implements QuizService {

    public QuizServiceImpl() throws RemoteException {
        super();
    }

    // GET CLIENT IP ADDRESS
    private String getClientAddress() {

        try {
            return RemoteServer.getClientHost();

        } catch (ServerNotActiveException e) {
            return "Unknown Client";
        }
    }
    
    // =====================================================
    // SERVER CONNECTION CHECK
    // =====================================================

    @Override
    public boolean ping() throws RemoteException {
        return true;
    }

    // =====================================================
    // GET ALL AVAILABLE CATEGORIES
    // =====================================================

    @Override
    public List<String> getCategories() throws RemoteException {

        List<String> categories = new ArrayList<>();

        String sql =
                "SELECT DISTINCT category " +
                "FROM questions " +
                "WHERE category IS NOT NULL " +
                "AND TRIM(category) <> '' " +
                "ORDER BY category";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categories.add(rs.getString("category"));
            }

        } catch (Exception e) {

            throw new RemoteException(
                    "Could not load quiz categories.", e
            );
        }

        return categories;
    }

    // =====================================================
    // GET 10 PROGRESSIVE QUESTIONS FROM ALL CATEGORIES
    // =====================================================

    @Override
    public List<Question> getQuizQuestions()
            throws RemoteException {

        return getQuizQuestions("ALL");
    }

    // =====================================================
    // GET 10 PROGRESSIVE QUESTIONS BY CATEGORY
    //
    // Question 1-3 :  Easy
    // Question 4-7 :  Medium
    // Question 8-10:  Hard
    // =====================================================

    @Override
    public List<Question> getQuizQuestions(String category)
            throws RemoteException {

        List<Question> questions = new ArrayList<>();

        // 3 Easy questions
        questions.addAll(
                loadQuestions(category, "Easy", 3)
        );

        // 4 Medium questions
        questions.addAll(
                loadQuestions(category, "Medium", 4)
        );

        // 3 Hard questions
        questions.addAll(
                loadQuestions(category, "Hard", 3)
        );

        // Ensure exactly 10 questions are available.
        if (questions.size() != 10) {
            throw new RemoteException(
                    "Not enough questions available. " +
                    "You need at least 3 Easy, 4 Medium " +
                    "and 3 Hard questions in this category."
            );
        }

        String client = getClientAddress();

        System.out.println(
                "IQ Test loaded: " +
                questions.size() + " questions | Category: " +
                category + " | Client: " + client
        );

        ServerDashboard.logActivity(
                "IQ Test loaded | Client: " +
                client +
                " | Category: " + category +
                " | Questions: " + questions.size()
        );

        return questions;
    }

    // =====================================================
    // GET QUESTIONS BY CATEGORY AND DIFFICULTY
    // =====================================================

    @Override
    public List<Question> getQuizQuestions(
            String category,
            String difficulty)
            throws RemoteException {

        return loadQuestions(category, difficulty, 5);
    }

    // =====================================================
    // LOAD RANDOM QUESTIONS FROM DATABASE
    // =====================================================

    private List<Question> loadQuestions(
            String category,
            String difficulty,
            int limit)
            throws RemoteException {

        List<Question> questions = new ArrayList<>();

        boolean allCategories =
                category == null ||
                "ALL".equalsIgnoreCase(category);

        String sql =
                "SELECT qid, question, option_a, option_b, " +
                "option_c, option_d, correct_answer " +
                "FROM questions " +
                "WHERE difficulty = ? ";

        if (!allCategories) {
            sql += "AND category = ? ";
        }

        sql += "ORDER BY RAND() LIMIT ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, difficulty);

            if (!allCategories) {

                ps.setString(2, category);
                ps.setInt(3, limit);

            } else {

                ps.setInt(2, limit);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String questionText =
                            rs.getString("question");

                    String[] options = {
                            rs.getString("option_a"),
                            rs.getString("option_b"),
                            rs.getString("option_c"),
                            rs.getString("option_d")
                    };

                    int correctAnswer =
                            rs.getInt("correct_answer");

                    Question q = new Question(
                            questionText,
                            options,
                            correctAnswer
                    );

                    questions.add(q);
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Could not load " + difficulty +
                    " questions.", e
            );
        }

        return questions;
    }

    // =====================================================
    // CHECK ANSWERS
    // =====================================================

    @Override
    public int checkAnswers(
            List<Question> questions,
            List<Integer> answers) {

        int score = 0;

        if (questions == null || answers == null) {
            return 0;
        }

        int size = Math.min(
                questions.size(),
                answers.size()
        );

        for (int i = 0; i < size; i++) {

            Question q = questions.get(i);
            int userAnswer = answers.get(i);

            if (q.getAnswer() == userAnswer) {
                score++;
            }
        }

        System.out.println(
                "Quiz checked. Score = " +
                score + "/" + questions.size()
        );

        return score;
    }

    // =====================================================
    // SAVE COMPLETE QUIZ RESULT
    // =====================================================

    @Override
    public void saveScore(
            String name,
            int score,
            int totalQuestions,
            String category,
            int timeLimit,
            long totalTimeMs)
            throws RemoteException {

        String sql =
                "INSERT INTO results " +
                "(player_name, score, total_questions, " +
                "category, time_limit, total_time_ms) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setInt(2, score);
            ps.setInt(3, totalQuestions);
            ps.setString(4, category);
            ps.setInt(5, timeLimit);
            ps.setLong(6, totalTimeMs);

            ps.executeUpdate();

            String client = getClientAddress();

            ServerDashboard.logActivity(
                    "QUIZ COMPLETED | Player: " + name +
                    " | Score: " + score + "/" + totalQuestions +
                    " | Category: " + category +
                    " | Finish Time: " +
                    String.format("%.2f", totalTimeMs / 1000.0) +
                    " seconds" +
                    " | Client: " + client
            );
            
            System.out.println(
                    "Result saved: " +
                    name + " - " +
                    score + "/" + totalQuestions +
                    " | Category: " + category +
                    " | Total Time: " +
                    String.format("%.2f", totalTimeMs / 1000.0) +
                    " seconds"
            );

        } catch (Exception e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Could not save result.", e
            );
        }
    }

    // =====================================================
    // GET LEADERBOARD
    // =====================================================

    @Override
    public List<Player> getLeaderboard()
            throws RemoteException {

        List<Player> leaderboard = new ArrayList<>();

        String sql =
        	    "SELECT player_name, score, total_questions, " +
        	    "category, time_limit, total_time_ms " +
        	    "FROM results " +
        	    "ORDER BY " +
        	    "score DESC, " +
        	    "(total_time_ms IS NULL) ASC, " +
        	    "total_time_ms ASC, " +
        	    "rid ASC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String name =
                        rs.getString("player_name");

                int score =
                        rs.getInt("score");

                int totalQuestions =
                        rs.getInt("total_questions");

                String category =
                        rs.getString("category");

                int timeLimit =
                        rs.getInt("time_limit");

                long totalTimeMs =
                        rs.getLong("total_time_ms");

                boolean hasTime =
                        !rs.wasNull();

                if (!hasTime) {
                    totalTimeMs = -1;
                }

                leaderboard.add(
                        new Player(
                                name,
                                score,
                                totalQuestions,
                                category,
                                timeLimit,
                                totalTimeMs
                        )
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            throw new RemoteException(
                    "Could not load leaderboard.", e
            );
        }

        return leaderboard;
    }
    

    // =====================================================
    // VALIDATE QUESTION DATA
    // =====================================================

    private void validateQuestionData(
            String question,
            String optionA,
            String optionB,
            String optionC,
            String optionD,
            int correctAnswer,
            String category,
            String difficulty) throws RemoteException {

        if (question == null || question.trim().isEmpty()
                || optionA == null || optionA.trim().isEmpty()
                || optionB == null || optionB.trim().isEmpty()
                || optionC == null || optionC.trim().isEmpty()
                || optionD == null || optionD.trim().isEmpty()
                || category == null || category.trim().isEmpty()
                || difficulty == null || difficulty.trim().isEmpty()) {

            throw new RemoteException(
                    "All question fields are required.");
        }

        if (optionA.length() > 255
                || optionB.length() > 255
                || optionC.length() > 255
                || optionD.length() > 255) {

            throw new RemoteException(
                    "Each option must not exceed 255 characters.");
        }

        if (category.trim().length() > 100) {
            throw new RemoteException(
                    "Category must not exceed 100 characters.");
        }

        if (difficulty.trim().length() > 20) {
            throw new RemoteException(
                    "Difficulty must not exceed 20 characters.");
        }

        if (correctAnswer < 0 || correctAnswer > 3) {
            throw new RemoteException(
                    "Correct answer must be between 0 and 3.");
        }

        if (!difficulty.equalsIgnoreCase("Easy")
                && !difficulty.equalsIgnoreCase("Medium")
                && !difficulty.equalsIgnoreCase("Hard")) {

            throw new RemoteException(
                    "Difficulty must be Easy, Medium or Hard.");
        }
    }

    // =====================================================
    // GET ALL QUESTIONS
    // =====================================================

    @Override
    public List<QuestionRecord> getAllQuestions()
            throws RemoteException {

        List<QuestionRecord> questions = new ArrayList<>();

        String sql =
                "SELECT qid, question, option_a, option_b, "
                + "option_c, option_d, correct_answer, "
                + "category, difficulty "
                + "FROM questions ORDER BY qid ASC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String[] options = {
                        rs.getString("option_a"),
                        rs.getString("option_b"),
                        rs.getString("option_c"),
                        rs.getString("option_d")
                };

                questions.add(new QuestionRecord(
                        rs.getInt("qid"),
                        rs.getString("question"),
                        options,
                        rs.getInt("correct_answer"),
                        rs.getString("category"),
                        rs.getString("difficulty")
                ));
            }

        } catch (Exception e) {
            throw new RemoteException(
                    "Could not load all questions.", e);
        }

        return questions;
    }

    // =====================================================
    // ADD QUESTION
    // =====================================================

    @Override
    public boolean addQuestion(
            String question, String optionA, String optionB,
            String optionC, String optionD, int correctAnswer,
            String category, String difficulty) throws RemoteException {

        validateQuestionData(
                question, optionA, optionB, optionC, optionD,
                correctAnswer, category, difficulty);

        if (isDuplicateQuestion(question, 0)) {
            throw new RemoteException(
                    "This question already exists!");
        }

        String sql = """
            INSERT INTO questions
            (question, option_a, option_b, option_c, option_d,
             correct_answer, category, difficulty)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, question.trim());
            ps.setString(2, optionA);
            ps.setString(3, optionB);
            ps.setString(4, optionC);
            ps.setString(5, optionD);
            ps.setInt(6, correctAnswer);
            ps.setString(7, category);
            ps.setString(8, difficulty);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                ServerDashboard.logActivity(
                        "QUESTION ADDED: " + question);
                return true;
            }

        } catch (SQLException e) {
            throw new RemoteException(
                    "Failed to add question.", e);
        }

        return false;
    }

    // =====================================================
    // UPDATE QUESTION
    // =====================================================

    @Override
    public boolean updateQuestion(
            int qid, String question, String optionA,
            String optionB, String optionC, String optionD,
            int correctAnswer, String category,
            String difficulty) throws RemoteException {

        validateQuestionData(
                question, optionA, optionB, optionC, optionD,
                correctAnswer, category, difficulty);

        if (isDuplicateQuestion(question, qid)) {
            throw new RemoteException(
                    "Another question with the same text already exists!");
        }

        String sql = """
            UPDATE questions
            SET question = ?, option_a = ?, option_b = ?,
                option_c = ?, option_d = ?, correct_answer = ?,
                category = ?, difficulty = ?
            WHERE qid = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, question.trim());
            ps.setString(2, optionA);
            ps.setString(3, optionB);
            ps.setString(4, optionC);
            ps.setString(5, optionD);
            ps.setInt(6, correctAnswer);
            ps.setString(7, category);
            ps.setString(8, difficulty);
            ps.setInt(9, qid);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                ServerDashboard.logActivity(
                        "QUESTION UPDATED: ID " + qid);
                return true;
            }

        } catch (SQLException e) {
            throw new RemoteException(
                    "Failed to update question.", e);
        }

        return false;
    }

    // =====================================================
    // DELETE QUESTION
    // =====================================================

    @Override
    public boolean deleteQuestion(int qid)
            throws RemoteException {

        if (qid <= 0) {
            throw new RemoteException("Invalid question ID.");
        }

        String sql =
                "DELETE FROM questions WHERE qid = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, qid);

            boolean deleted = ps.executeUpdate() > 0;

            if (deleted) {
                ServerDashboard.logActivity(
                        "QUESTION DELETED | ID: " + qid);
            }

            return deleted;

        } catch (Exception e) {
            throw new RemoteException(
                    "Could not delete question.", e);
        }
    }
    
    private boolean isDuplicateQuestion(
            String question, int excludeQid) throws RemoteException {

        String sql = """
            SELECT COUNT(*)
            FROM questions
            WHERE LOWER(TRIM(question)) = LOWER(TRIM(?))
              AND qid <> ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, question);
            ps.setInt(2, excludeQid);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            throw new RemoteException(
                    "Failed to check duplicate question.", e);
        }

        return false;
    }

}
