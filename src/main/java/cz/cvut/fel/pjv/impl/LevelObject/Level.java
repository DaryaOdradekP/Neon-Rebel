package cz.cvut.fel.pjv.impl.LevelObject;

import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class Level {
    private final Room[] rooms;
    private int LastRoomClearedId;
    private Room currentRoom;
    private final GameUnit[] players;
    private int lastId = 0;
    private Room secret;
    private Room start;
    private Room end;


    public Level(Room[] rooms, GameUnit[] players) {
        this.rooms = rooms;
        this.players = players;
        this.start = rooms[0];
        this.end = rooms[rooms.length - 1];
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

    public void setCurrentRoom(char name) {
        if (name == secret.getName()) this.currentRoom = secret;
        for (Room room : rooms) {
            if (room.getName() == name) this.currentRoom = room;
        }
    }


    public Room getSecret() {
        return secret;
    }

    public void setSecret(Room secret) {
        this.secret = secret;
    }

    public boolean hasRoomName(char name) {
        if (name == secret.getName()) return true;
        for (Room room : rooms) {
            if (room.getName() == name) return true;
        }
        return false;
    }

    public Room getRoomByName(char name) {
        if (name == secret.getName()) return secret;
        for (Room room : rooms) {
            if (room.getName() == name) return room;
        }
        return start;
    }

    public Room initRoom(char name) {
        Room room = getRoomByName(name);
        setCurrentRoom(name);
        LevelUnitPositions.reset();
        LevelUnitPositions.set(players);
        LevelUnitPositions.set(room.getEnemies());
        return room;
    }

    public Room getStart() {
        return start;
    }

    public Room getEnd() {
        return end;
    }
}
