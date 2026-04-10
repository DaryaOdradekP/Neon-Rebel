package cz.cvut.fel.pjv.impl.LevelObject;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.GraphicsModel.Level;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class Room {
    private final ImgId bgr;
    private final GameUnit[] enemies;
    private final Interactable[] interactables;
    private boolean cleared = false;

    public Room(ImgId bgr, GameUnit[] enemies, Interactable[] interactables) {
        this.bgr = bgr;
        this.enemies = enemies;
        this.interactables = interactables;
    }

    public void init(GameUnit[] players) {
        // set LevelUnitPositions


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

    public void onClear() {
        // show chests
    };
}
