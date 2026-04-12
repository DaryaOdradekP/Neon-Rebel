package cz.cvut.fel.pjv.ConsoleModel;

import cz.cvut.fel.pjv.GraphicsModel.Level;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.LevelObject.Room;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class Multiplayer {
    private final GameUnit main;
    private final GameUnit second;
    private final String serverIp;

    public Multiplayer(GameUnit main, GameUnit second, String serverIp) {
        this.main = main;
        this.second = second;
        this.serverIp = serverIp;
    }

    public void sendInitFileData(String initFile) {}

    public void sendData(GameUnit[] enemies, GameUnit[] players, Interactable[] interactables, Level currentLevel, Room currentRoom) {
        Package toSend = new Package(enemies, players, interactables, currentLevel, currentRoom);
        char[] toSendData = toSend.putToBin();

        // send data
    }



}
