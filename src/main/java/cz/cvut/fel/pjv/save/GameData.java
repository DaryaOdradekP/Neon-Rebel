package cz.cvut.fel.pjv.save;

import java.util.List;

/**
 * Data transfer object representing the saved game state.
 * <p>
 * This class is serialized to and deserialized from JSON. It stores saved
 * player data together with the current level id and current room name.
 */
public class GameData {

    private List<PlayerData> players;
    private int currentLevelId;
    private char currentRoomName;

    /**
     * Creates an empty game data object.
     * <p>
     * Required by Jackson for JSON deserialization.
     */
    public GameData() {
    }

    public List<PlayerData> getPlayers() {
        return players;
    }

    public void setPlayers(List<PlayerData> players) {
        this.players = players;
    }

    public int getCurrentLevelId() {
        return currentLevelId;
    }

    public void setCurrentLevelId(int currentLevelId) {
        this.currentLevelId = currentLevelId;
    }

    public char getCurrentRoomName() {
        return currentRoomName;
    }

    public void setCurrentRoomName(char currentRoomName) {
        this.currentRoomName = currentRoomName;
    }
}
