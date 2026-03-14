package cz.cvut.fel.pjv.impl.LevelObject;

import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class Level {
    private final Wall[] walls;
    private final Interactable[] interactables;
    private final boolean secret;
    private final int unitCount;
    private final GameUnit[] gameUnits;
    private final String floorImg;

    public Level(Wall[] walls, Interactable[] interactables, boolean secret,
                 int unitCount, GameUnit[] gameUnits, String floorImg) {
        this.walls = walls;
        this.interactables = interactables;
        this.secret = secret;
        this.unitCount = unitCount;
        this.gameUnits = gameUnits;
        this.floorImg = floorImg;
        LevelUnitPositions.reset();
        LevelUnitPositions.set(gameUnits);
    }

    public boolean moveDirectionBlocked(GameUnit gameUnit, char dirSpeed) {
//        for (int i = 0; i < walls.length; i++) {
//            Wall current = walls[i];
//            // Horizontal
//            if (current.isOrientation()) {
//
//            }
//        }
        return false;
    }
}
