package cz.cvut.fel.pjv.impl.LevelObject;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.Interactables.IntractableGameItem;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class Room {
    private final ImgId bgr;
    private final char name;
    private final GameUnit[] enemies;
    private final IntractableGameItem[] interactables;
    private final Door[] doors;
    private boolean cleared = false;
    private final double width, height;
    private int lastId = 0;

    public Room(ImgId bgr, char name, GameUnit[] enemies, IntractableGameItem[] interactables, Door[] doors, double width, double heigth) {
        this.bgr = bgr;
        this.name = name;
        this.enemies = enemies;
        this.interactables = interactables;
        this.doors = doors;
        this.width = width;
        this.height = heigth;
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

    public boolean isCleared() {
        return cleared;
    }

    public void setCleared(boolean cleared) {
        this.cleared = cleared;
    }

    public IntractableGameItem[] getInteractables() {
        return interactables;
    }

    public GameUnit[] getEnemies() {
        return enemies;
    }

    public void onClear() {
        // show chests
    }

    public Door[] getDoors() {
        return doors;
    }

    public int getLastId() {
        return lastId;
    }

    public void setLastId(int lastId) {
        this.lastId = lastId;
    }

    public Door getDoor(char name) {
        for (Door door : doors) {
            if (door.getName() == name) return door;
        }
        return null;
    }
}
