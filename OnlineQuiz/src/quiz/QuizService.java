
package quiz;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface QuizService extends Remote {

    // Check whether the server is running
    boolean ping() throws RemoteException;

    // Get 10 progressive questions from all categories
    List<Question> getQuizQuestions() throws RemoteException;

    // Get 10 progressive questions from a selected category
    List<Question> getQuizQuestions(String category)
            throws RemoteException;

    // Get questions by category and difficulty
    List<Question> getQuizQuestions(
            String category,
            String difficulty
    ) throws RemoteException;

    // Get available categories
    List<String> getCategories() throws RemoteException;

    // Check submitted answers
    int checkAnswers(
            List<Question> questions,
            List<Integer> answers
    ) throws RemoteException;

    // Save complete quiz information including total finish time
    void saveScore(
            String name,
            int score,
            int totalQuestions,
            String category,
            int timeLimit,
            long totalTimeMs
    ) throws RemoteException;

    // Get leaderboard information
    List<Player> getLeaderboard() throws RemoteException;
    

    // =====================================================
    // QUESTION MANAGEMENT
    // =====================================================

    // Get all questions for server management
    List<QuestionRecord> getAllQuestions()
            throws RemoteException;

    // Add a new question
    boolean addQuestion(
            String question,
            String optionA,
            String optionB,
            String optionC,
            String optionD,
            int correctAnswer,
            String category,
            String difficulty
    ) throws RemoteException;

    // Update an existing question
    boolean updateQuestion(
            int qid,
            String question,
            String optionA,
            String optionB,
            String optionC,
            String optionD,
            int correctAnswer,
            String category,
            String difficulty
    ) throws RemoteException;

    // Delete a question
    boolean deleteQuestion(int qid)
            throws RemoteException;

}
