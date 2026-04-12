package cz.cvut.fel.pjv.save;

import java.util.List;

public class GameData {

    private List<PlayerData> players;

    public GameData() {
    }

    public List<PlayerData> getPlayers() {
        return players;
    }

    public void setPlayers(List<PlayerData> players) {
        this.players = players;
    }
}
