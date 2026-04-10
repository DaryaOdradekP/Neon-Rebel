package cz.cvut.fel.pjv.impl.LevelObject;

import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class Level {
    private final char name;
    private final Room[] rooms;
    private int LastRoomClearedId;
    private Room currentRoom;
    private final GameUnit[] players;

    public Level(char name, Room[] rooms, GameUnit[] players) {
        this.name = name;
        this.rooms = rooms;
        this.players = players;
    }

    public int getLastRoomClearedId() {
        return LastRoomClearedId;
    }

    public void setLastRoomClearedId(int lastRoomClearedId) {
        LastRoomClearedId = lastRoomClearedId;
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }

    public void setCurrentRoom(Room currentRoom) {
        this.currentRoom = currentRoom;
    }

    public void NextRoom() {
    }

    public void init() {

    }
}
