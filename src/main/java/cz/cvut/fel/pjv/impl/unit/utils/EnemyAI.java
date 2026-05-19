package cz.cvut.fel.pjv.impl.unit.utils;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.Attacks;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import cz.cvut.fel.pjv.impl.utils.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * Controls enemy behavior in the game.
 * <p>
 * This class stores groups of enemies by behavior type and updates their
 * movement and attacks. It also handles the final boss phase change when
 * an elder unit dies and transforms into the boss.
 */
public class EnemyAI {
    private static final Logger logger = LoggerFactory.getLogger(EnemyAI.class);

    private static final int NOT_TRANSFORMED = 0;

    private final List<GameUnit> controlledOfficer = new LinkedList<>();
    private final List<GameUnit> controlledSecurity = new LinkedList<>();
    private final List<GameUnit> controlledChief = new LinkedList<>();
    private final List<GameUnit> controlledBoss = new LinkedList<>();
    private final List<GameUnit> controlledElder = new LinkedList<>();

    private final GameUnit[] playerControlledUnits;
    private final Map<GameUnit, Integer> bossStageMap = new HashMap<>();
    private final UnitManager unitManager;

    /**
     * Creates enemy AI for the given player units and unit manager.
     *
     * @param playerControlledUnits player units used as enemy targets
     * @param unitManager manager containing active units in the game
     */
    public EnemyAI(GameUnit[] playerControlledUnits, UnitManager unitManager) {
        this.playerControlledUnits = playerControlledUnits;
        this.unitManager = unitManager;
    }

    /**
     * Clears all controlled enemy groups.
     */
    public void clear() {
        controlledOfficer.clear();
        controlledSecurity.clear();
        controlledChief.clear();
        controlledBoss.clear();
        controlledElder.clear();
        bossStageMap.clear();
    }

    /**
     * Adds an officer enemy to AI control.
     *
     * @param officer officer unit
     */
    public void addOfficer(GameUnit officer) {
        logger.debug("Officer added");
        controlledOfficer.add(officer);
    }

    /**
     * Adds multiple officer enemies to AI control.
     *
     * @param officers officer units
     */
    public void addOfficers(GameUnit[] officers) {
        for (GameUnit unit : officers) {
            addOfficer(unit);
        }
    }

    /**
     * Adds a security enemy to AI control.
     *
     * @param security security unit
     */
    public void addSecurity(GameUnit security) {
        controlledSecurity.add(security);
    }

    /**
     * Adds a chief enemy to AI control.
     *
     * @param chief chief unit
     */
    public void addChief(GameUnit chief) {
        controlledChief.add(chief);
    }

    /**
     * Adds a boss enemy to AI control.
     *
     * @param boss boss unit
     */
    public void addBoss(GameUnit boss) {
        controlledBoss.add(boss);
    }

    /**
     * Adds an elder unit that can transform into the final boss after death.
     *
     * @param unit elder unit
     */
    public void addElder(GameUnit unit) {
        bossStageMap.put(unit, NOT_TRANSFORMED);
        controlledElder.add(unit);
    }

    /**
     * Updates all controlled enemy groups.
     *
     * @param now current time used by time-based enemy behavior
     */
    public void update(long now) {
        officerUpdate(now);
        securityUpdate(now);
        chiefUpdate(now);
        bossUpdate(now);
        updateElder(now);
    }

    /**
     * Updates officer behavior.
     *
     * @param now current time
     */
    public void officerUpdate(long now) {
        for (GameUnit officer : controlledOfficer) {
            if (unitManager.get().contains(officer)) {
                attackClosest(officer);
                moveToEdgeOfAttack(officer);
            }
        }
    }

    /**
     * Updates security behavior.
     *
     * @param now current time
     */
    public void securityUpdate(long now) {
        for (GameUnit security : controlledSecurity) {
            if (unitManager.get().contains(security)) {
                attackClosest(security);
                moveToEdgeOfAttack(security);
            }
        }
    }

    /**
     * Updates chief behavior.
     *
     * @param now current time
     */
    public void chiefUpdate(long now) {
        for (GameUnit chief : controlledChief) {
            if (unitManager.get().contains(chief)) {
                attackClosest(chief);
                moveToEdgeOfAttack(chief);
            }
        }
    }

    /**
     * Updates elder behavior.
     *
     * @param now current time used for left-right movement
     */
    public void updateElder(long now) {
        for (GameUnit elder : controlledElder) {
            if (unitManager.get().contains(elder)) {
                moveLeftRight(elder, now);
            }
        }
    }

    /**
     * Updates boss behavior.
     *
     * @param now current time
     */
    public void bossUpdate(long now) {
        for (GameUnit boss : controlledBoss) {
            if (unitManager.get().contains(boss)) {
                attackClosest(boss);
                moveToEdgeOfAttack(boss);
            }
        }
    }

    /**
     * Moves a unit toward the closest living player until it reaches attack range.
     *
     * @param unit enemy unit to move
     */
    public void moveToEdgeOfAttack(GameUnit unit) {
        GameUnit target = null;
        double closestDistance = Double.POSITIVE_INFINITY;

        for (GameUnit player : playerControlledUnits) {
            if (player.getHealth() <= 0) {
                continue;
            }

            double currentDistance = unitManager.unitDistance(player, unit);

            if (currentDistance < closestDistance) {
                target = player;
                closestDistance = currentDistance;
            }
        }

        if (target == null) {
            logger.info("No target found");
            return;
        }

        if (unit.getReach() < closestDistance) {
            int tolerance = unit.getSpeed() * 2 ;
            double xDelta = target.posX - unit.posX;
            double yDelta = target.posY - unit.posY;

            Random rnd = new Random();
            double mult = (double) rnd.nextInt(40, 100) / 100;

            double newVx = mult * unit.getSpeed() * (xDelta > tolerance ? 1 : xDelta < -tolerance ? -1 : 0);
            double newVy = mult * unit.getSpeed() * (yDelta > tolerance ? 1 : yDelta < -tolerance ? -1 : 0);



            unit.setVx(newVx);
            unit.setVy(newVy);
        } else {
            unit.setVx(0);
            unit.setVy(0);
        }
    }

    /**
     * Updates boss transformation state.
     * <p>
     * When an elder unit dies and has not transformed yet, this method creates
     * the final boss unit, gives it a boss attack and adds it to active units.
     *
     * @param roomLastId last used unit id in the current room
     * @return number of newly created boss units
     */
    public int updateBossStatus(int roomLastId) {
        int createdBossCount = 0;
        List<GameUnit> transformedUnits = new ArrayList<>();

        for (GameUnit unit : bossStageMap.keySet()) {
            if (unit.getHealth() <= 0 && bossStageMap.get(unit) == NOT_TRANSFORMED) {
                double x = Constants.getRoomXmin() + Constants.getRoomWidth() / 2;

                GameUnit boss = new GameUnit(x, 100, false, roomLastId, Units.BOSS);
                boss.setAttack(new Attack(boss, Attacks.BOSS_LASER, unitManager));

                unitManager.addUnit(boss);
                addBoss(boss);

                transformedUnits.add(unit);
                createdBossCount++;
            }
        }

        for (GameUnit unit : transformedUnits) {
            bossStageMap.remove(unit);
        }

        return createdBossCount;
    }

    private void attackClosest(GameUnit unit) {
        GameUnit closest = null;
        double closestDistance = Double.POSITIVE_INFINITY;
        for (GameUnit player : playerControlledUnits) {
            if (player.getHealth() <= 0) {
                continue;
            }

            double currentDistance = unitManager.unitDistance(player, unit);

            if (currentDistance < closestDistance) {
                closest = player;
                closestDistance = currentDistance;
            }
        }
        if (closest == null) {
            return;
        }


        double angleToClosest = unitManager.angleBetweenUnits(unit, closest);
        unit.setDirection(angleToClosest);

        if (unit.getAttack() != null && unitManager.unitDistance(closest, unit) < unit.getReach()) {
            unit.onAttack();
        }
    }

    private void moveLeftRight(GameUnit unit, long now) {
        int dir = now % 2_000_000_000 > 1_000_000_000 ? 1 : -1;
        unit.setVx(unit.getSpeed() * dir);
    }

    public boolean isGameOver() {
        boolean over = true;
        for (GameUnit unit : bossStageMap.keySet()) {
            if (bossStageMap.get(unit) == NOT_TRANSFORMED) {
                over = false;
                break;
            }
        }
        for (GameUnit boss : controlledBoss) {
            if (boss.getHealth() > 0) {
                over = false;
                break;
            }
        }
        return over;
    }
}
