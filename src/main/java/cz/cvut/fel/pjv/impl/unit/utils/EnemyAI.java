package cz.cvut.fel.pjv.impl.unit.utils;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.Attacks;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import cz.cvut.fel.pjv.impl.utils.Constants;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class EnemyAI {
    private final List<GameUnit> controlledOfficer= new LinkedList<>();
    private final List<GameUnit> controlledSecurity = new LinkedList<>();
    private final List<GameUnit> controlledChief= new LinkedList<>();
    private final List<GameUnit> controlledBoss= new LinkedList<>();
    private final List<GameUnit> controlledElder = new LinkedList<>();
    private final GameUnit[] playerControlledUnits;
    private final Map<GameUnit, Integer> bossStageMap = new HashMap<>();
    private static final int NOT_TRANSFORMED = 0;


    public EnemyAI(GameUnit[] playerControlledUnits) {
        this.playerControlledUnits = playerControlledUnits;
    }

    public void clear() {
        controlledOfficer.clear();
        controlledSecurity.clear();
        controlledChief.clear();
        controlledBoss.clear();
    }

    public void addOfficer(GameUnit officer) {
        System.out.println("Officer added");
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
            if (LevelUnitPositions.get().contains(officer)) {
                attackClosest(officer);
                moveToEdgeOfAttack(officer);
            }
        }
    }

    public void securityUpdate(long now) {
        for (GameUnit security : controlledSecurity) {
            if (LevelUnitPositions.get().contains(security)) {
                attackClosest(security);
                moveToEdgeOfAttack(security);
            }
        }
    }

    public void chiefUpdate(long now) {
        for (GameUnit chief : controlledChief) {
            if (LevelUnitPositions.get().contains(chief)) {
                attackClosest(chief);
                moveToEdgeOfAttack(chief);
            }
        }
    }

    public void updateElder(long now) {
        for (GameUnit elder : controlledElder) {
            if (LevelUnitPositions.get().contains(elder)) {
                moveLeftRight(elder, now);
            }
        }
    }

    public void bossUpdate(long now) {
        for (GameUnit boss : controlledBoss) {
            if (LevelUnitPositions.get().contains(boss)) {
                attackClosest(boss);
                moveToEdgeOfAttack(boss);
            }
        }
    }

    private void attackClosest(GameUnit unit) {

        GameUnit closest = LevelUnitPositions.findClosestToFromList(unit,
                playerControlledUnits);

        // is redundant, since findClosestToFromList returns null only if
        // units is empty, which will lead to skipping the for cycle
        assert closest != null && closest != unit;

        double angleToClosest = LevelUnitPositions.angleBetweenUnits(unit, closest);
        unit.setDirection(angleToClosest);

        if(unit.getAttack() != null && LevelUnitPositions.unitDistance(closest, unit) < unit.getReach()) {
            unit.onAttack();
        }

    }

    private void moveLeftRight(GameUnit unit, long now) {

        int dir = now % 2_000_000_000 > 1_000_000_000 ? 1 : -1;
        unit.setVx(unit.getSpeed() * dir);

    }


    public void moveToEdgeOfAttack(GameUnit unit){
        GameUnit target = playerControlledUnits[0];
        double distance = LevelUnitPositions.unitDistance(target, unit);
        for (GameUnit player : playerControlledUnits) {
            if (LevelUnitPositions.unitDistance(player, unit) < distance) {
                target = player;
                distance = LevelUnitPositions.unitDistance(player, unit);
            }
        }
        if (unit.getReach() < distance) {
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
                boss.setAttack(new Attack(boss, Attacks.BOSS_LASER));
                LevelUnitPositions.addUnit(boss);
                addBoss(boss);
                bossStageMap.remove(unit);
                ret++;
            }
        }
        return ret;
    }
}
