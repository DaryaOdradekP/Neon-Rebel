package cz.cvut.fel.pjv.ConsoleModel;

import cz.cvut.fel.pjv.GraphicsModel.Level;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.LevelObject.Room;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

import java.util.Random;

public class Package {
    private final GameUnit[] enemies;
    private final GameUnit[] players;
    private final Interactable[] interactable;
    private final Level currentLevel;
    private final Room currentRoom;

    public Package(GameUnit[] enemies, GameUnit[] players, Interactable[] interactable, Level currentLevel, Room currentRoom) {
        this.enemies = enemies;
        this.players = players;
        this.interactable = interactable;
        this.currentLevel = currentLevel;
        this.currentRoom = currentRoom;
    }

    public char[] putToBin() {
        return "FileName".toCharArray();
    };
}
