package cz.cvut.fel.pjv.impl.unit.utils;

import cz.cvut.fel.pjv.GraphicsModel.controller.Cursor;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class UnitManager {
    private final List<GameUnit> units = new CopyOnWriteArrayList<>();
    private final Logger LOG = LoggerFactory.getLogger(UnitManager.class);

    public UnitManager() {
    }

    public List<GameUnit> get() {
        return units;
    }

    public GameUnit findById(int id) {
        for (GameUnit unit : units) if (unit.getId() == id) return unit;
        return null;
    }

    public void addUnit(GameUnit unit) {
        units.add(unit);
    }
    
    public boolean removeUnit(int idx) {
        if (units.size() <= idx) return false;
        units.remove(idx);
        return true;
    }

    public void reset() {
        units.clear();
    }

    public void set(GameUnit[] units) {
        for (GameUnit unit : units) addUnit(unit);
    }

    public GameUnit[] unitsOnAttackLine(GameUnit gameUnit) {
        List<GameUnit> retVal = new LinkedList<>();

        for (GameUnit target : units) {
            if (calculateInteraction(target, gameUnit)) {
                // HIT
                retVal.add(target);
            }
        }
        return retVal.toArray(new GameUnit[0]);
    }

    private boolean calculateInteraction(GameUnit target, GameUnit gameUnit) {
        double hitBoxDist = Math.abs((target.getPosY() + target.getHitBox().getyOffset()
                - calculateProj(gameUnit, target.getPosX() + target.getHitBox().getxOffset()))
                * Math.cos(gameUnit.getDirection()));

    /* three conditions:
        1. distance between the attack line and the unit is less or equal to
         hitbox radius + attack width
        2. Target is within attack reach
        3. target is in front of the unit and not behind

        **3. condition might be changed, since it doesn't account on a situation,
            when the target is behind a unit, but a part it's the hitbox is in front of the unit
     */
        boolean hitBoxCond = target.getHitBox().getRadius() + gameUnit.getAttack().getWidth() >= hitBoxDist;
        boolean reachCond = gameUnit.getReach() >= Math.sqrt(Math.pow(unitDistance(gameUnit, target), 2) + Math.pow(hitBoxDist, 2));
        LOG.info("Reach log: distance: {}, unitReach: {}", Math.sqrt(Math.pow(unitDistance(gameUnit, target), 2)), gameUnit.getReach());

        boolean dirCond = dirCond(gameUnit, target);
        LOG.info("Attack log: hitBoxCond {} reachCond {} dirCond {}. unit Id: {}, targetId: {};", hitBoxCond, reachCond, dirCond, gameUnit.getId(), target.getId());
        return  hitBoxCond && reachCond && dirCond;

    }

    private double calculateProj(GameUnit gameUnit, double posX) {
        return (gameUnit.getPosY() + gameUnit.getHitBox().getyOffset() - Math.tan(gameUnit.getDirection()) * (gameUnit.getPosX() + gameUnit.getHitBox().getxOffset() - posX));
    }

    public GameUnit[] updateUnitStatus() {
        LinkedList<GameUnit> ret = new LinkedList<>();
        for (GameUnit unit : units) {
            if (unit.getHealth() <= 0) ret.add(unit);
        }

        units.removeIf(unit -> unit.getHealth() <= 0);
        return ret.toArray(new GameUnit[0]);
    }

    public GameUnit findClosestTo(GameUnit gameUnit) {
        GameUnit closest = units.getFirst();
        GameUnit current;

        double closestDist = unitDistance(gameUnit, closest);
        for (GameUnit unit : units) {
            current = unit;
            if (unitDistance(current, gameUnit) < closestDist && current != gameUnit) {
                closestDist = unitDistance(current, gameUnit);
                closest = current;
            }
        }
        return closest;
    }

    public GameUnit findClosetAlignmentUnit(GameUnit gameUnit, boolean Alignment)  {
        GameUnit closest = null;
        double closestDist = Double.POSITIVE_INFINITY;

        for (GameUnit unit : units) {
            if (unitDistance(unit, gameUnit) < closestDist
                && unit != gameUnit
                && unit.isAlly() == Alignment)
            {
                closestDist = unitDistance(unit, gameUnit);
                closest = unit;
            }
        }
        return closest;
    }

    public GameUnit findClosestToFromList(GameUnit gameUnit, GameUnit[] unitList) {
        if (unitList.length == 0) return null;
        GameUnit closest = unitList[0];
        double closestDist = unitDistance(gameUnit, closest);

        for (GameUnit unit : unitList) {
            if (unitDistance(unit, gameUnit) < closestDist) {
                closestDist = unitDistance(unit, gameUnit);
                closest = unit;
            }
        }
        return closest;
    }

    public GameUnit[] findUnitsInRadius(double posX, double posY, int radius) {
        List<GameUnit> unitsInRadius = new LinkedList<>();

        for (GameUnit unit : units) {
            if (twoPointDist(posX, posY, unit.getPosX(), unit.getPosY()) <= radius) {
                unitsInRadius.add(unit);
            }
        }
        return unitsInRadius.toArray(new GameUnit[0]);
    }

    public double unitDistance(GameUnit unit1, GameUnit unit2) {
        return Math.sqrt(Math.pow(unit1.getPosX() - unit2.getPosX(), 2)
                + Math.pow(unit1.getPosY() - unit2.getPosY(), 2));
    }

    public GameUnit closestToCursor() {
        GameUnit closest = units.getFirst();

        double closestDist = toCursorDistance(closest);
        for (GameUnit unit : units) {
            if (toCursorDistance(unit) < closestDist) {
                closestDist = toCursorDistance(unit);
                closest = unit;
            }
        }
        return closest;
    }

    public GameUnit closestToCursor(boolean isAlly) {
        GameUnit closest = null;

        double closestDist = Double.POSITIVE_INFINITY;
        for (GameUnit unit : units) {
            if (toCursorDistance(unit) < closestDist && unit.isAlly() == isAlly) {
                closestDist = toCursorDistance(unit);
                closest = unit;
            }
        }
        return closest;
    }

    public double toCursorDistance(GameUnit gameUnit) {
        return Math.sqrt(Math.pow(Cursor.getCursorX() - (gameUnit.getPosX() + gameUnit.getHitBox().getxOffset()), 2)
                + Math.pow(Cursor.getCursorY() - (gameUnit.getPosY() + gameUnit.getHitBox().getxOffset()), 2));
    }

    // The calculated angle is a counterclockwise angle between the horizontal axis and a line connecting 2 units.
    // Angle is calculated using cos theorem, where A, B, C are lengths of triangle's sides. The seeked angle is between A and B.
    // Then is multiplied by 1 or -1 to account on enemy being above or below the unit.
    public double angleBetweenUnits(GameUnit unit1, GameUnit unit2) {
        int mult = unit1.getPosY() <= unit2.getPosY() ? 1 : -1;
        double A = unitDistance(unit1, unit2);
        double B = 1;
        double C = twoPointDist(unit1.getPosX() + unit1.getHitBox().getxOffset() + B, unit1.getPosY() + unit1.getHitBox().getyOffset(), unit2.getPosX() + unit2.getHitBox().getxOffset(), unit2.getPosY() + unit2.getHitBox().getyOffset());

        double cosAngle = Math.acos((Math.pow(A, 2) + Math.pow(B, 2) - Math.pow(C, 2)) / (2 * A * B));

        return mult * cosAngle;
    }

    public double angleToCursor(GameUnit unit1) {
        int mult = unit1.getPosY() + unit1.getHitBox().getyOffset() <= Cursor.getCursorY() ? 1 : -1;
        double A = toCursorDistance(unit1);
        double B = 1;
        double C = twoPointDist(unit1.getPosX() + unit1.getHitBox().getxOffset() + B, unit1.getPosY() + unit1.getHitBox().getyOffset(), Cursor.getCursorX(), Cursor.getCursorY());
        double cosAngle = Math.acos((Math.pow(A, 2) + Math.pow(B, 2) - Math.pow(C, 2)) / (2 * A * B));

        return mult * cosAngle;
    }

    public boolean dirCond(GameUnit gameUnit, GameUnit target) {
        double angle = Math.abs((angleToCursor(gameUnit) - angleBetweenUnits(gameUnit, target)));

        return angle <= Math.PI || Math.PI * 2 - angle <= Math.PI;
    }

    public double twoPointDist(double x1, double y1, double x2, double y2) {
        return Math.sqrt(Math.pow(x1- x2, 2) + Math.pow(y1 - y2, 2));
    }


}
