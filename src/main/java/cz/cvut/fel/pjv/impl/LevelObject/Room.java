package cz.cvut.fel.pjv.impl.LevelObject;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.GraphicsModel.Level;
import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class Room {
    private final ImgId bgr;
    private final char name;
    private final GameUnit[] enemies;
    private final Interactable[] interactables;
    private final Door[] doors;
    private boolean cleared = false;

    public Room(ImgId bgr, char name, GameUnit[] enemies, Interactable[] interactables, Door[] doors) {
        this.bgr = bgr;
        this.name = name;
        this.enemies = enemies;
        this.interactables = interactables;
        this.doors = doors;
    }

    public void init(GameUnit[] players) {
        // set LevelUnitPositions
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

    public void removeUnitById(int id) {
        LevelUnitPositions.removeUnit(id);
    }

    public Interactable[] getInteractables() {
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
}
