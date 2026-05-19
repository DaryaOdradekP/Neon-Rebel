package cz.cvut.fel.pjv.impl.LevelObject;

import cz.cvut.fel.pjv.GraphicsModel.Graphics.ImgId;
import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.Interactables.IntractableGameItem;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

/**
 * Represents one room inside a level.
 * <p>
 * A room stores its background image, name, enemies, interactable objects,
 * doors, size and clearing state. It also keeps the last used unit id for
 * enemies created dynamically inside this room.
 */
public class Room {
    private final ImgId bgr;
    private final char name;
    private final GameUnit[] enemies;
    private final IntractableGameItem[] interactables;
    private final Door[] doors;
    private final double width;
    private final double height;

    private boolean cleared = false;
    private int lastId = 0;

    /**
     * Creates a room with all objects that belong to it.
     *
     * @param bgr background image id
     * @param name room name
     * @param enemies enemies initially placed in the room
     * @param interactables interactable objects in the room
     * @param doors doors leading to other rooms
     * @param width room width
     * @param height room height
     */
    public Room(ImgId bgr,
                char name,
                GameUnit[] enemies,
                IntractableGameItem[] interactables,
                Door[] doors,
                double width,
                double height) {
        this.bgr = bgr;
        this.name = name;
        this.enemies = enemies;
        this.interactables = interactables;
        this.doors = doors;
        this.width = width;
        this.height = height;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public char getName() {
        return name;
    }

    public ImgId getBgr() {
        return bgr;
    }

    /**
     * Returns whether the room has already been cleared.
     *
     * @return {@code true} if all required enemies in this room were defeated
     */
    public boolean isCleared() {
        return cleared;
    }

    /**
     * Sets the clearing state of this room.
     *
     * @param cleared new clearing state
     */
    public void setCleared(boolean cleared) {
        this.cleared = cleared;
    }

    /**
     * Returns interactable objects placed in the room.
     *
     * @return interactable objects
     */
    public IntractableGameItem[] getInteractables() {
        return interactables;
    }

    /**
     * Returns enemies initially assigned to this room.
     *
     * @return enemies in the room
     */
    public GameUnit[] getEnemies() {
        return enemies;
    }

    /**
     * Handles room clearing effects.
     * <p>
     * Currently this method is reserved for future room-clear rewards,
     * such as showing chests.
     */
    public void onClear() {
        // show chests
    }

    /**
     * Returns doors placed in the room.
     *
     * @return room doors
     */
    public Door[] getDoors() {
        return doors;
    }

    /**
     * Returns the last used unit id in this room.
     *
     * @return last used unit id
     */
    public int getLastId() {
        return lastId;
    }

    /**
     * Sets the last used unit id in this room.
     *
     * @param lastId last used unit id
     */
    public void setLastId(int lastId) {
        this.lastId = lastId;
    }

    /**
     * Finds a door by target room name.
     *
     * @param name target room name connected with the door
     * @return matching door, or {@code null} if no matching door exists
     */
    public Door getDoor(char name) {
        for (Door door : doors) {
            if (door.getName() == name) {
                return door;
            }
        }

        return null;
    }
}
