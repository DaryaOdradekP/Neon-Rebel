package cz.cvut.fel.pjv.impl.unit.utils;

import cz.cvut.fel.pjv.GraphicsModel.Graphics.ImgId;
import cz.cvut.fel.pjv.GraphicsModel.controller.Cursor;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.utils.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Manages active game units and provides helper methods for unit lookup,
 * distance calculation, aiming and attack collision detection.
 * <p>
 * The manager stores players and enemies currently active in the game.
 * It is also used by combat logic to find units hit by attacks or affected
 * by area effects.
 */
public class UnitManager {
    private static final Logger LOG = LoggerFactory.getLogger(UnitManager.class);

    private final List<GameUnit> units = new CopyOnWriteArrayList<>();

    /**
     * Creates an empty unit manager.
     */
    public UnitManager() {
    }

    /**
     * Returns the internal list of active units.
     *
     * @return active unit list
     */
    public List<GameUnit> get() {
        return units;
    }

    /**
     * Finds a unit by its id.
     *
     * @param id unit id
     * @return matching unit, or {@code null} if no unit with this id exists
     */
    public GameUnit findById(int id) {
        for (GameUnit unit : units) {
            if (unit.getId() == id) {
                return unit;
            }
        }

        return null;
    }

    /**
     * Adds a unit to the active unit list.
     *
     * @param unit unit to add
     */
    public void addUnit(GameUnit unit) {
        units.add(unit);
    }

    /**
     * Removes a unit by index.
     *
     * @param idx index of the unit to remove
     * @return {@code true} if a unit was removed
     */
    public boolean removeUnit(int idx) {
        if (units.size() <= idx) {
            return false;
        }

        units.remove(idx);
        return true;
    }

    /**
     * Removes all active units.
     */
    public void reset() {
        units.clear();
    }

    /**
     * Adds all units from the given array.
     *
     * @param units units to add
     */
    public void set(GameUnit[] units) {
        for (GameUnit unit : units) {
            addUnit(unit);
        }
    }

    /**
     * Finds all units that are hit by the attack line of the given unit.
     *
     * @param gameUnit attacking unit
     * @return units intersecting the attack line
     */
    public GameUnit[] unitsOnAttackLine(GameUnit gameUnit) {
        List<GameUnit> retVal = new LinkedList<>();

        for (GameUnit target : units) {
            if (calculateInteraction(target, gameUnit)) {
                retVal.add(target);
            }
        }

        return retVal.toArray(new GameUnit[0]);
    }

    private boolean calculateInteraction(GameUnit target, GameUnit gameUnit) {
        double hitBoxDist = Math.abs((target.getPosY() + target.getHitBox().getyOffset()
                - calculateProj(gameUnit, target.getPosX() + target.getHitBox().getxOffset()))
                * Math.cos(gameUnit.getDirection()));

        /*
         * Three conditions:
         * 1. distance between the attack line and the unit is less or equal to
         *    hitbox radius + attack width
         * 2. target is within attack reach
         * 3. target is in front of the unit and not behind
         *
         * The third condition may need improvement because it does not handle
         * the case where the target is behind the unit but part of its hitbox
         * is still in front of the unit.
         */
        boolean hitBoxCond = target.getHitBox().getRadius() + gameUnit.getAttack().getWidth() >= hitBoxDist;
        boolean reachCond = gameUnit.getReach() >= Math.sqrt(
                Math.pow(unitDistance(gameUnit, target), 2) + Math.pow(hitBoxDist, 2)
        );

        LOG.debug(
                "Reach log: distance: {}, unitReach: {}",
                Math.sqrt(Math.pow(unitDistance(gameUnit, target), 2)),
                gameUnit.getReach()
        );

        boolean dirCond = dirCond(gameUnit, target);

        LOG.info(
                "Attack log: hitBoxCond {} reachCond {} dirCond {}. unit Id: {}, targetId: {};",
                hitBoxCond,
                reachCond,
                dirCond,
                gameUnit.getId(),
                target.getId()
        );

        return hitBoxCond && reachCond && dirCond;
    }

    private double calculateProj(GameUnit gameUnit, double posX) {
        return gameUnit.getPosY()
                + gameUnit.getHitBox().getyOffset()
                - Math.tan(gameUnit.getDirection())
                * (gameUnit.getPosX() + gameUnit.getHitBox().getxOffset() - posX);
    }

    /**
     * Removes dead units from the active unit list and returns them.
     *
     * @return units whose health is less than or equal to zero
     */
    public GameUnit[] updateUnitStatus() {
        LinkedList<GameUnit> ret = new LinkedList<>();

        for (GameUnit unit : units) {
            if (unit.getHealth() <= 0 && !unit.isAlly()) {
                awardCoinsForKill(unit);
                ret.add(unit);
            }
        }

        units.removeIf(unit -> unit.getHealth() <= 0  && !unit.isAlly());
        return ret.toArray(new GameUnit[0]);
    }

    private void awardCoinsForKill(GameUnit defeatedUnit) {
        if (defeatedUnit == null || defeatedUnit.isAlly()) {
            return;
        }

        GameUnit killer = defeatedUnit.getLastDamageDealer();

        if (killer == null || !killer.isAlly()) {
            return;
        }

        int reward = defeatedUnit.imgId == ImgId.BOSS
                ? Constants.BOSS_KILL_REWARD
                : Constants.ENEMY_KILL_REWARD;

        killer.addCoins(reward);

        LOG.info(
                "Unit {} received {} coins for defeating unit {}",
                killer.getId(),
                reward,
                defeatedUnit.getId()
        );
    }

    /**
     * Finds the closest unit to the given unit.
     *
     * @param gameUnit source unit
     * @return closest unit
     */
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

    /**
     * Finds the closest unit with the given alignment.
     *
     * @param gameUnit source unit
     * @param alignment required alignment
     * @return closest matching unit, or {@code null} if no matching unit exists
     */
    public GameUnit findClosetAlignmentUnit(GameUnit gameUnit, boolean alignment) {
        GameUnit closest = null;
        double closestDist = Double.POSITIVE_INFINITY;

        for (GameUnit unit : units) {
            if (unitDistance(unit, gameUnit) < closestDist
                    && unit != gameUnit
                    && unit.isAlly() == alignment) {
                closestDist = unitDistance(unit, gameUnit);
                closest = unit;
            }
        }

        return closest;
    }

    /**
     * Finds the closest unit to the given unit from a provided unit array.
     *
     * @param gameUnit source unit
     * @param unitList units to search
     * @return closest unit from the array, or {@code null} if the array is empty
     */
    public GameUnit findClosestToFromList(GameUnit gameUnit, GameUnit[] unitList) {
        if (unitList.length == 0) {
            return null;
        }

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

    /**
     * Finds all units in a radius around the given point.
     *
     * @param posX center x position
     * @param posY center y position
     * @param radius radius to search
     * @return units inside the radius
     */
    public GameUnit[] findUnitsInRadius(double posX, double posY, int radius) {
        List<GameUnit> unitsInRadius = new LinkedList<>();

        for (GameUnit unit : units) {
            if (twoPointDist(posX, posY, unit.getPosX(), unit.getPosY()) <= radius) {
                unitsInRadius.add(unit);
            }
        }

        return unitsInRadius.toArray(new GameUnit[0]);
    }

    /**
     * Calculates distance between two units.
     *
     * @param unit1 first unit
     * @param unit2 second unit
     * @return distance between units
     */
    public double unitDistance(GameUnit unit1, GameUnit unit2) {
        return Math.sqrt(Math.pow(unit1.getPosX() - unit2.getPosX(), 2)
                + Math.pow(unit1.getPosY() - unit2.getPosY(), 2));
    }

    /**
     * Finds the unit closest to the cursor.
     *
     * @return closest unit to cursor
     */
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

    /**
     * Finds the unit with the given alignment closest to the cursor.
     *
     * @param isAlly required alignment
     * @return closest matching unit, or {@code null} if no matching unit exists
     */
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

    /**
     * Calculates distance between a unit and the cursor.
     *
     * @param gameUnit unit
     * @return distance from unit to cursor
     */
    public double toCursorDistance(GameUnit gameUnit) {
        return Math.sqrt(Math.pow(Cursor.getCursorX() - (gameUnit.getPosX() + gameUnit.getHitBox().getxOffset()), 2)
                + Math.pow(Cursor.getCursorY() - (gameUnit.getPosY() + gameUnit.getHitBox().getxOffset()), 2));
    }

    /**
     * Calculates the counterclockwise angle between the horizontal axis and
     * the line connecting two units.
     * <p>
     * The angle is calculated using the cosine theorem. The sign is then
     * adjusted depending on whether the second unit is above or below the first one.
     *
     * @param unit1 source unit
     * @param unit2 target unit
     * @return signed angle between units
     */
    public double angleBetweenUnits(GameUnit unit1, GameUnit unit2) {
        int mult = unit1.getPosY() <= unit2.getPosY() ? 1 : -1;
        double a = unitDistance(unit1, unit2);
        double b = 1;
        double c = twoPointDist(
                unit1.getPosX() + unit1.getHitBox().getxOffset() + b,
                unit1.getPosY() + unit1.getHitBox().getyOffset(),
                unit2.getPosX() + unit2.getHitBox().getxOffset(),
                unit2.getPosY() + unit2.getHitBox().getyOffset()
        );

        double cosAngle = Math.acos((Math.pow(a, 2) + Math.pow(b, 2) - Math.pow(c, 2)) / (2 * a * b));

        return mult * cosAngle;
    }

    /**
     * Calculates the signed angle from a unit to the cursor.
     *
     * @param unit1 source unit
     * @return signed angle to cursor
     */
    public double angleToCursor(GameUnit unit1) {
        int mult = unit1.getPosY() + unit1.getHitBox().getyOffset() <= Cursor.getCursorY() ? 1 : -1;
        double a = toCursorDistance(unit1);
        double b = 1;
        double c = twoPointDist(
                unit1.getPosX() + unit1.getHitBox().getxOffset() + b,
                unit1.getPosY() + unit1.getHitBox().getyOffset(),
                Cursor.getCursorX(),
                Cursor.getCursorY()
        );

        double cosAngle = Math.acos((Math.pow(a, 2) + Math.pow(b, 2) - Math.pow(c, 2)) / (2 * a * b));

        return mult * cosAngle;
    }

    /**
     * Checks whether the target is in the attack direction of the attacking unit.
     *
     * @param gameUnit attacking unit
     * @param target target unit
     * @return {@code true} if target is in attack direction
     */
    public boolean dirCond(GameUnit gameUnit, GameUnit target) {
        double angle = Math.abs(angleToCursor(gameUnit) - angleBetweenUnits(gameUnit, target));

        return angle <= Math.PI || Math.PI * 2 - angle <= Math.PI;
    }

    /**
     * Calculates distance between two points.
     *
     * @param x1 first x coordinate
     * @param y1 first y coordinate
     * @param x2 second x coordinate
     * @param y2 second y coordinate
     * @return distance between points
     */
    public double twoPointDist(double x1, double y1, double x2, double y2) {
        return Math.sqrt(Math.pow(x1 - x2, 2) + Math.pow(y1 - y2, 2));
    }
}
