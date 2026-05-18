package cz.cvut.fel.pjv.impl.LevelObject;

import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.utils.Constants;

/**
 * Represents one game level composed of rooms.
 * <p>
 * A level stores regular rooms, an optional secret room, current room state
 * and player references. It also initializes rooms and places players near
 * the correct entrance door when they move between rooms.
 */
public class Level {
    private final Room[] rooms;
    private int lastRoomClearedId;
    private Room currentRoom;
    private final GameUnit[] players;
    private Room secret;
    private Room start;
    private Room end;

    public static char nextLevelCode = 0;

    /**
     * Creates a level from an array of rooms.
     *
     * @param rooms rooms belonging to this level
     * @param players players that move through this level
     */
    public Level(Room[] rooms, GameUnit[] players) {
        this.rooms = rooms;
        this.players = players;
        this.start = rooms[0];
        this.end = rooms[rooms.length - 1];
    }

    public int getLastRoomClearedId() {
        return lastRoomClearedId;
    }

    public void setLastRoomClearedId(int lastRoomClearedId) {
        this.lastRoomClearedId = lastRoomClearedId;
    }

    /**
     * Returns the currently active room.
     *
     * @return current room
     */
    public Room getCurrentRoom() {
        return currentRoom;
    }

    /**
     * Returns all regular rooms in this level.
     *
     * @return room array
     */
    public Room[] getRooms() {
        return rooms;
    }

    /**
     * Sets the current room directly.
     *
     * @param currentRoom room to set as current
     */
    public void setCurrentRoom(Room currentRoom) {
        this.currentRoom = currentRoom;
    }

    /**
     * Sets the current room by room name.
     * <p>
     * If the requested name is the secret room name and the secret room exists,
     * the secret room is selected.
     *
     * @param name room name
     */
    public void setCurrentRoom(char name) {
        if (name == 'S' && secret != null) {
            this.currentRoom = secret;
            return;
        }

        for (Room room : rooms) {
            if (room.getName() == name) {
                this.currentRoom = room;
                return;
            }
        }
    }

    /**
     * Returns the secret room.
     *
     * @return secret room, or {@code null} if this level has no secret room
     */
    public Room getSecret() {
        return secret;
    }

    /**
     * Sets the secret room.
     *
     * @param secret secret room
     */
    public void setSecret(Room secret) {
        this.secret = secret;
    }

    /**
     * Checks whether this level contains a room with the given name.
     *
     * @param name room name
     * @return {@code true} if the room exists
     */
    public boolean hasRoomName(char name) {
        if (secret != null && name == secret.getName()) {
            return true;
        }

        for (Room room : rooms) {
            if (room.getName() == name) {
                return true;
            }
        }

        return false;
    }

    /**
     * Finds a room by its name.
     *
     * @param name room name
     * @return matching room, or start room if no matching room exists
     */
    public Room getRoomByName(char name) {
        if (secret != null && name == secret.getName()) {
            return secret;
        }

        for (Room room : rooms) {
            if (room.getName() == name) {
                return room;
            }
        }

        return start;
    }

    /**
     * Initializes a room and places players inside it.
     * <p>
     * If there is a door leading from the previous room, players are placed near
     * that door. Otherwise they are placed near the room start area.
     *
     * @param name room name to initialize
     * @param prevRoomName previous room name, or {@code 0} if there is no previous room
     * @return initialized room
     */
    public Room initRoom(char name, char prevRoomName) {
        Room room = getRoomByName(name);
        setCurrentRoom(name);

        Constants.setRoomHeight(currentRoom.getHeight());
        Constants.setRoomWidth(currentRoom.getWidth());

        Door door = room.getDoor(prevRoomName);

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

    /**
     * Returns the first room of the level.
     *
     * @return start room
     */
    public Room getStart() {
        return start;
    }

    /**
     * Returns the last room of the level.
     *
     * @return end room
     */
    public Room getEnd() {
        return end;
    }
}
