
package quiz;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MultiplayerRoom {

    // Room information

    private final String groupId;

    private final String hostToken;

    private String category;

    private final int maxPlayers;

    // Players in this room

    private final List<MultiplayerPlayer> players =
            new ArrayList<>();

    // Game state

    private boolean started = false;

    private boolean finished = false;

    // Questions shared by every player

    private List<Question> questions =
            new ArrayList<>();

    public MultiplayerRoom(
            String groupId,
            String hostToken,
            String category,
            int maxPlayers
    ) {

        this.groupId = groupId;

        this.hostToken = hostToken;

        this.category = category;

        // Maximum room capacity is 5 players.
        this.maxPlayers = Math.min(5, Math.max(2, maxPlayers));

    }

    // =========================================
    // ROOM INFORMATION
    // =========================================

    public String getGroupId() {

        return groupId;

    }

    public String getHostToken() {

        return hostToken;

    }

    public synchronized String getCategory() {

        return category;

    }

    // =========================================
    // CHANGE CATEGORY
    // =========================================

    public synchronized boolean setCategory(String category) {

        // Category can only change before the game starts.

        if (started || finished) {

            return false;

        }

        if (category == null || category.trim().isEmpty()) {

            return false;

        }

        this.category = category.trim();

        System.out.println(
                "[MULTIPLAYER] Group " + groupId
                + " category changed to " + this.category
        );

        return true;

    }

    public int getMaxPlayers() {

        return maxPlayers;

    }

    public synchronized int getPlayerCount() {

        return players.size();

    }

    public synchronized boolean isStarted() {

        return started;

    }

    public synchronized boolean isFinished() {

        return finished;

    }

    // =========================================
    // PLAYER MANAGEMENT
    // =========================================

    public synchronized boolean addPlayer(
            MultiplayerPlayer player
    ) {

        if (started || finished) {

            return false;

        }

        if (players.size() >= maxPlayers) {

            return false;

        }

        players.add(player);

        return true;

    }



public synchronized boolean removePlayer(String playerToken) {

    MultiplayerPlayer player = getPlayer(playerToken);

    if (player == null) {
        return false;
    }

    // Preserve every player's record once a game has started.
    if (started) {

        // Mark the player as disconnected.
        player.setConnected(false);

        // If the game is still running and this player
        // has not finished, calculate their remaining result.
        if (!finished && !player.isFinished()) {
            player.finishQuizForDisconnect(questions);
        }

        return true;
    }

    // Before the game starts, remove the player normally.
    return players.remove(player);
}



    public synchronized List<MultiplayerPlayer> getPlayers() {

        return Collections.unmodifiableList(
                new ArrayList<>(players)
        );

    }

    public synchronized MultiplayerPlayer getPlayer(
            String playerToken
    ) {

        for (MultiplayerPlayer player : players) {

            if (player.getToken().equals(playerToken)) {

                return player;

            }

        }

        return null;

    }

    public synchronized boolean isHost(
            String playerToken
    ) {

        return hostToken.equals(playerToken);

    }

    // =========================================
    // READY SYSTEM
    // =========================================

    public synchronized boolean allPlayersReady() {

        if (players.isEmpty()) {

            return false;

        }

        for (MultiplayerPlayer player : players) {

            if (!player.isReady()) {

                return false;

            }

        }

        return true;

    }

    // =========================================
    // GAME MANAGEMENT
    // =========================================

    public synchronized boolean startGame(
            List<Question> quizQuestions
    ) {

        if (started || finished) {

            return false;

        }

        if (players.size() < 2) {

            return false;

        }

        if (!allPlayersReady()) {

            return false;

        }

        if (quizQuestions == null || quizQuestions.isEmpty()) {

            return false;

        }

        questions = new ArrayList<>(quizQuestions);

        started = true;

        return true;

    }

    public synchronized List<Question> getQuestions() {

        return Collections.unmodifiableList(
                new ArrayList<>(questions)
        );

    }

    public synchronized void finishGame() {

        if (started) {

            finished = true;

        }

    }

    // =========================================
    // PLAYER FINISH CHECK
    // =========================================

    public synchronized boolean allPlayersFinished() {

        if (players.isEmpty()) {

            return false;

        }

        for (MultiplayerPlayer player : players) {

            if (!player.isFinished()) {

                return false;

            }

        }

        return true;

    }

    // =========================================
    // ROOM STATUS
    // =========================================

    public synchronized String getStatus() {

        if (finished) {

            return "FINISHED";

        }

        if (started) {

            return "PLAYING";

        }

        return "WAITING";

    }

    // =========================================
    // RESET FOR NEW GAME
    // =========================================


public synchronized boolean resetForNewGame() {

    // Only reset after the previous game has finished.
    if (!finished) {
        return false;
    }

    // The original host must still be connected.
    MultiplayerPlayer host = getPlayer(hostToken);

    if (host == null || !host.isConnected()) {

        System.out.println(
                "[MULTIPLAYER] Host is disconnected. Rematch unavailable."
        );

        return false;
    }

    // Count connected players.
    long connectedCount = players.stream()
            .filter(MultiplayerPlayer::isConnected)
            .count();

    if (connectedCount < 1) {
        return false;
    }

    // Remove disconnected players.
    players.removeIf(player -> !player.isConnected());

    // Reset connected players.
    for (MultiplayerPlayer player : players) {
        player.resetForNewGame();
    }

    questions.clear();
    started = false;
    finished = false;

    System.out.println(
            "[MULTIPLAYER] Group " + groupId
            + " is ready for a new game."
    );

    return true;
}


}
