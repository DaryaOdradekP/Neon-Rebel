package cz.cvut.fel.pjv.impl.LevelObject;

import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import cz.cvut.fel.pjv.impl.utils.Constants;

public class Level {
    private final Room[] rooms;
    private int LastRoomClearedId;
    private Room currentRoom;
    private final GameUnit[] players;
    private Room secret;
    private Room start;
    private Room end;

    public static char nextLevelCode = 0;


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

    public Room[] getRooms() {
        return rooms;
    }

    public void setCurrentRoom(Room currentRoom) {
        this.currentRoom = currentRoom;
    }

    public void setCurrentRoom(char name) {
        if (name == 'S' && secret != null) this.currentRoom = secret;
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
        if (secret != null && name == secret.getName()) return true;
        for (Room room : rooms) {
            if (room.getName() == name) return true;
        }
        return false;
    }

    public Room getRoomByName(char name) {
        if (secret != null && name == secret.getName()) return secret;
        for (Room room : rooms) {
            if (room.getName() == name) return room;
        }
        return start;
    }

    public Room initRoom(char name, char prev_room_name) {
        Room room = getRoomByName(name);
        // room is in this level
        setCurrentRoom(name);
        Constants.setRoomHeight(currentRoom.getHeight());
        Constants.setRoomWidth(currentRoom.getWidth());
        Door door = room.getDoor(prev_room_name);
        if (door == null) {
            for (int i = 0; i < players.length; i++) {
                players[i].setPosX(Constants.getRoomXmin() + players[i].getHitBox().getRadius());
                players[i].setPosY(Constants.getRoomYmin() + players[i].getHitBox().getRadius() * (2 * i + 1));
            }
        } else {
            for (int i = 0; i < players.length; i++) {
                players[i].setPosX(door.posX);
                players[i].setPosY(door.posY + players[i].getHitBox().getRadius() * (2 * i + 1));
            }
        }



        return room;
    }

    public Room getStart() {
        return start;
    }

    public Room getEnd() {
        return end;
    }
}
