package cz.cvut.fel.pjv.impl.unit.utils;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.Attacks;
import cz.cvut.fel.pjv.impl.utils.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class EnemyAI {
    private static final Logger logger = LoggerFactory.getLogger(EnemyAI.class);

    private final List<GameUnit> controlledOfficer= new LinkedList<>();
    private final List<GameUnit> controlledSecurity = new LinkedList<>();
    private final List<GameUnit> controlledChief= new LinkedList<>();
    private final List<GameUnit> controlledBoss= new LinkedList<>();
    private final List<GameUnit> controlledElder = new LinkedList<>();
    private final GameUnit[] playerControlledUnits;
    private final Map<GameUnit, Integer> bossStageMap = new HashMap<>();
    private static final int NOT_TRANSFORMED = 0;
    private final UnitManager unitManager;


    public EnemyAI(GameUnit[] playerControlledUnits, UnitManager unitManager) {
        this.playerControlledUnits = playerControlledUnits;
        this.unitManager = unitManager;
    }

    public void clear() {
        controlledOfficer.clear();
        controlledSecurity.clear();
        controlledChief.clear();
        controlledBoss.clear();
    }

    public void addOfficer(GameUnit officer) {
        logger.debug("Officer added");
        controlledOfficer.add(officer);
    }

    public void addOfficers(GameUnit[] officers) {
        for (GameUnit unit : officers) {
            addOfficer(unit);
        }
    }

    public void addSecurity(GameUnit security) {
        controlledSecurity.add(security);
    }

    public void addChief(GameUnit chief) {
        controlledChief.add(chief);
    }

    public void addBoss(GameUnit boss) {
        controlledBoss.add(boss);
    }



    // Updates stated below do not require units to be appropriate types.
    // They are designed so any unit can behave itself like any enemy type.

    public void officerUpdate(long now) {
        for (GameUnit officer : controlledOfficer) {
            if (unitManager.get().contains(officer)) {
                attackClosest(officer);
                moveToEdgeOfAttack(officer);
            }
        }
    }

    public void securityUpdate(long now) {
        for (GameUnit security : controlledSecurity) {
            if (unitManager.get().contains(security)) {
                attackClosest(security);
                moveToEdgeOfAttack(security);
            }
        }
    }

    public void chiefUpdate(long now) {
        for (GameUnit chief : controlledChief) {
            if (unitManager.get().contains(chief)) {
                attackClosest(chief);
                moveToEdgeOfAttack(chief);
            }
        }
    }

    public void updateElder(long now) {
        for (GameUnit elder : controlledElder) {
            if (unitManager.get().contains(elder)) {
                moveLeftRight(elder, now);
            }
        }
    }

    public void bossUpdate(long now) {
        for (GameUnit boss : controlledBoss) {
            if (unitManager.get().contains(boss)) {
                attackClosest(boss);
                moveToEdgeOfAttack(boss);
            }
        }
    }

    private void attackClosest(GameUnit unit) {

        GameUnit closest = unitManager.findClosestToFromList(unit,
                playerControlledUnits);

        // is redundant, since findClosestToFromList returns null only if
        // units is empty, which will lead to skipping the for cycle
        assert closest != null && closest != unit;

        double angleToClosest = unitManager.angleBetweenUnits(unit, closest);
        unit.setDirection(angleToClosest);

        if(unit.getAttack() != null && unitManager.unitDistance(closest, unit) < unit.getReach()) {
            unit.onAttack();
        }

    }

    private void moveLeftRight(GameUnit unit, long now) {

        int dir = now % 2_000_000_000 > 1_000_000_000 ? 1 : -1;
        unit.setVx(unit.getSpeed() * dir);

    }


    public void moveToEdgeOfAttack(GameUnit unit){
        GameUnit target = null; // 1. Explicitly reset target to null before searching
        double closestDistance = Double.POSITIVE_INFINITY;

        for (GameUnit player : playerControlledUnits) {
            // 2. Check health FIRST. If dead, Java skips the rest of the line instantly.
            if (player.getHealth() > 0) {

                // 3. Calculate distance exactly ONCE per living player
                double currentDistance = unitManager.unitDistance(player, unit);

                if (currentDistance < closestDistance) {
                    target = player;
                    closestDistance = currentDistance;
                }
            }
        }

        // 4. Safely returns if no living players were found in range
        if (target == null) return;

        if (unit.getReach() < closestDistance) {
            double newVx = unit.getSpeed() * (target.posX - unit.posX > 0 ? 1 : -1);
            double newVy = unit.getSpeed() * (target.posY - unit.posY > 0 ? 1 : -1);
            unit.setVx(newVx);
            unit.setVy(newVy);
        }
        else {
            unit.setVx(0);
            unit.setVy(0);
        }

    }


    public void update(long now) {
        officerUpdate(now);
        securityUpdate(now);
        chiefUpdate(now);
        bossUpdate(now);
        updateElder(now);
    }

    public void addElder(GameUnit unit) {
        bossStageMap.put(unit, NOT_TRANSFORMED);
        controlledElder.add(unit);
    }

    public int updateBossStatus(int roomLastId) {
        int ret = 0;
        for (GameUnit unit : bossStageMap.keySet()) {
            if (unit.getHealth() <= 0 && bossStageMap.get(unit) == NOT_TRANSFORMED) {
                double x = Constants.getRoomXmin() + Constants.getRoomWidth()/2;
                GameUnit boss = new GameUnit(x, 100, false, roomLastId, Units.BOSS);
                boss.setAttack(new Attack(boss, Attacks.BOSS_LASER, unitManager));
                unitManager.addUnit(boss);
                addBoss(boss);
                bossStageMap.remove(unit);
                ret++;
            }
        }
        return ret;
    }
}
