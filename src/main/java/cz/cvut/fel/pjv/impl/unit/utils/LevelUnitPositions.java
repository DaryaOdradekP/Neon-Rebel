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

    public static void reset() {
        units.clear();
    }

    public static void set(GameUnit[] units) {
        for (GameUnit unit : units) addUnit(unit);
    }

    public static GameUnit[] unitsOnAttackLine(GameUnit gameUnit) {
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
        double hitBoxDist = Math.abs(target.posY + target.getHitBox().getRadius()
                - calculateLine(gameUnit,target.posX + target.getHitBox().getRadius())) * Math.sin(gameUnit.direction);

        return hitBoxDist + gameUnit.getAttack().getWidth() <= target.getHitBox().getRadius();
    }

    private static int calculateLine(GameUnit gameUnit, int xProj) {
        return gameUnit.posY - (int) Math.tan(gameUnit.direction) * (xProj - gameUnit.posX);
    }

    public static void updateUnitStatus() {
        units.removeIf(unit -> unit.getHealth() <= 0);
    }

    public static GameUnit findClosestTo(GameUnit gameUnit) {
        GameUnit closest = units.getFirst();
        GameUnit current;

        double closestDist = unitDistance(gameUnit, closest);
        for (int i = 0; i < units.size(); i++) {
            current = units.get(i);
            if (unitDistance(current, gameUnit) < closestDist && current != gameUnit) {
                closestDist = unitDistance(current, gameUnit);
                closest = current;
            }
        }
        return closest;
    }

    public static double unitDistance(GameUnit unit1, GameUnit unit2) {
        return Math.sqrt(Math.pow(unit1.posX - unit2.posX, 2)
                + Math.pow(unit1.posY - unit2.posY, 2));
    }

    public static GameUnit closestToCursor() {
        GameUnit closest = units.getFirst();
        GameUnit current;

        double closestDist = toCursorDistance(closest);
        for (int i = 0; i < units.size(); i++) {
            current = units.get(i);
            if (toCursorDistance(current) < closestDist) {
                closestDist = toCursorDistance(current);
                closest = current;
            }
        }
        return closest;
    }

    public static double toCursorDistance(GameUnit gameUnit) {
        //somehow get cursor position
        int cursorX = 0, cursorY = 0;
        return Math.sqrt(Math.pow(cursorX - gameUnit.posX, 2)
                + Math.pow(cursorY - gameUnit.posY, 2));
    }
}
