package cz.cvut.fel.pjv.impl.unit.utils;

import cz.cvut.fel.pjv.impl.unit.GameUnit;

import java.util.LinkedList;
import java.util.List;

public class LevelUnitPositions {
    private static final List<GameUnit> units = new LinkedList<>();

    public static void addUnit(GameUnit unit) {
        units.add(unit);
    }
    
    public static boolean removeUnit(int idx) {
        if (units.size() <= idx) return false;
        units.remove(idx);
        return true;
    }

    public static GameUnit[] idxOnAttackLine(GameUnit gameUnit) {
        List<GameUnit> retVal = new LinkedList<>();

        for (int i = 0; i < units.size(); i++) {
            GameUnit target = units.get(i);
            if (calculateInteraction(target, gameUnit)) {
                // HIT
                retVal.add(target);
            }
        }
        return retVal.toArray(new GameUnit[0]);
    }

    // я накидал, но хз или будет работать.
    private static boolean calculateInteraction(GameUnit target, GameUnit gameUnit) {
        int hitBoxDist = Math.abs(target.posY + target.getHitBox().getRadius()
                - calculateLine(gameUnit,target.posX + target.getHitBox().getRadius()));
        return hitBoxDist <= target.getHitBox().getRadius();
    }

    private static int calculateLine(GameUnit gameUnit, int xProj) {
        return gameUnit.posY - (int) Math.tan(xProj - gameUnit.posX);
    }
}
