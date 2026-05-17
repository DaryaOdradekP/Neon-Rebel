package cz.cvut.fel.pjv.save;

import java.util.List;

public class GameData {

    private List<PlayerData> players;
    private int currentLevelId;
    private char currentRoomName;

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