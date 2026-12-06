
package quiz;

import java.security.SecureRandom;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MultiplayerManager {

    // =========================================
    // ACTIVE ROOMS
    // =========================================

    private static final ConcurrentHashMap<String, MultiplayerRoom> rooms =
            new ConcurrentHashMap<>();

    private static final SecureRandom random =
            new SecureRandom();

    // =========================================
    // CREATE GROUP
    // =========================================

    public static synchronized MultiplayerRoom createRoom(
            String playerName,
            int maxPlayers,
            String category
    ) {

        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException(
                    "Player name is required."
            );
        }

        if (maxPlayers < 2 || maxPlayers > 5) {
            throw new IllegalArgumentException(
                    "Player limit must be between 2 and 5."
            );
        }

        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException(
                    "Please select a category."
            );
        }

        // Generate a unique four-digit Group ID.
        String groupId;

        do {
            groupId = String.format(
                    "%04d",
                    random.nextInt(10000)
            );
        } while (rooms.containsKey(groupId));

        // Generate host token.
        String hostToken = UUID.randomUUID().toString();

        // Create room.
        MultiplayerRoom room = new MultiplayerRoom(
                groupId,
                hostToken,
                category,
                maxPlayers
        );

        // Register host.
        MultiplayerPlayer host = new MultiplayerPlayer(
                hostToken,
                playerName.trim(),
                true
        );

        if (!room.addPlayer(host)) {
            throw new IllegalStateException(
                    "Unable to register host."
            );
        }

        // Store room.
        rooms.put(groupId, room);

        System.out.println(
                "[MULTIPLAYER] Group created: " + groupId
        );

        System.out.println(
                "[MULTIPLAYER] Host: " + playerName
        );

        return room;
    }

    // =========================================
    // JOIN GROUP
    // =========================================

    public static MultiplayerPlayer joinRoom(
            String groupId,
            String playerName
    ) {

        if (groupId == null ||
                !groupId.matches("\\d{4}")) {

            throw new IllegalArgumentException(
                    "Group ID must contain exactly four digits."
            );
        }

        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException(
                    "Player name is required."
            );
        }

        MultiplayerRoom room = rooms.get(groupId);

        if (room == null) {
            throw new IllegalArgumentException(
                    "Group not found."
            );
        }

        synchronized (room) {

            if (room.isStarted()) {
                throw new IllegalStateException(
                        "This game has already started."
                );
            }

            if (room.isFinished()) {
                throw new IllegalStateException(
                        "This group has already finished."
                );
            }

            if (room.getPlayerCount() >= room.getMaxPlayers()) {
                throw new IllegalStateException(
                        "This group is full."
                );
            }

            // Prevent duplicate player names in the same group.
            String normalizedName = playerName.trim();

            for (MultiplayerPlayer existingPlayer : room.getPlayers()) {

                if (existingPlayer.getName()
                        .equalsIgnoreCase(normalizedName)) {

                    throw new IllegalStateException(
                            "This name is already taken in this group."
                    );
                }
            }

            String token = UUID.randomUUID().toString();

            MultiplayerPlayer player = new MultiplayerPlayer(
                    token,
                    playerName.trim(),
                    false
            );

            if (!room.addPlayer(player)) {
                throw new IllegalStateException(
                        "Unable to join this group."
                );
            }

            System.out.println(
                    "[MULTIPLAYER] " + playerName
                    + " joined group " + groupId
            );

            return player;
        }
    }

    // =========================================
    // GET GROUP
    // =========================================

    public static MultiplayerRoom getRoom(String groupId) {

        if (groupId == null) {
            return null;
        }

        return rooms.get(groupId);
    }

    // =========================================
    // REMOVE PLAYER
    // =========================================


public static boolean removePlayer(
        String groupId,
        String playerToken
) {
    MultiplayerRoom room = rooms.get(groupId);

    if (room == null) {
        return false;
    }

    synchronized (room) {

        MultiplayerPlayer player = room.getPlayer(playerToken);

        if (player == null) {
            return false;
        }

        // HOST LEAVES BEFORE THE GAME STARTS:
        // Close the room and kick everyone out.
        if (room.isHost(playerToken) && !room.isStarted()) {

            rooms.remove(groupId, room);

            System.out.println(
                    "[MULTIPLAYER] Host left group "
                    + groupId + ". Group closed."
            );

            return true;
        }

        // Once the game has started, preserve every player's
        // record, including the host's result.
        boolean processed = room.removePlayer(playerToken);

        // Check whether everyone has finished.
        if (processed && room.isStarted() && !room.isFinished()) {

            if (room.allPlayersFinished()) {

                room.finishGame();

                System.out.println(
                        "[MULTIPLAYER] Group "
                        + groupId + " finished."
                );
            }
        }

        if (processed) {

            System.out.println(
                    "[MULTIPLAYER] Player "
                    + player.getName()
                    + " left group " + groupId + "."
            );
        }

        // Remove the room only when no players remain
        // and the game has not started.
        if (room.getPlayerCount() == 0 && !room.isStarted()) {
            rooms.remove(groupId, room);
        }

        return processed;
    }
}


    // =========================================
    // REMOVE GROUP
    // =========================================

    public static boolean removeRoom(String groupId) {

        if (groupId == null) {
            return false;
        }

        MultiplayerRoom removed = rooms.remove(groupId);

        if (removed != null) {

            System.out.println(
                    "[MULTIPLAYER] Group removed: " + groupId
            );

            return true;
        }

        return false;
    }

    // =========================================
    // ROOM COUNT
    // =========================================

    public static int getActiveRoomCount() {
        return rooms.size();
    }

    public static List<String> getActiveGroupIds() {

        return new java.util.ArrayList<>(rooms.keySet());
    }

    // =========================================
    // CLEANUP DISCONNECTED PLAYERS
    // =========================================

    public static void cleanupDisconnectedPlayers(long timeoutMs) {

        for (MultiplayerRoom room : rooms.values()) {

            List<MultiplayerPlayer> players = room.getPlayers();

            for (MultiplayerPlayer player : players) {

                if (player.isDisconnected(timeoutMs)) {

                    System.out.println(
                            "[MULTIPLAYER] Player disconnected: "
                            + player.getName()
                            + " from group "
                            + room.getGroupId()
                    );

                    removePlayer(
                            room.getGroupId(),
                            player.getToken()
                    );
                }
            }
        }
    }
}
