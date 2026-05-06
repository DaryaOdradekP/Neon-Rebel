package cz.cvut.fel.pjv.impl.unit.utils;

import cz.cvut.fel.pjv.impl.unit.GameUnit;

import java.util.LinkedList;
import java.util.List;

public class EnemyAI {
    private final List<GameUnit> controlledOfficer= new LinkedList<>();
    private final List<GameUnit> controlledSecurity = new LinkedList<>();
    private final List<GameUnit> controlledChief= new LinkedList<>();
    private final List<GameUnit> controlledBoss= new LinkedList<>();
    private final GameUnit[] playerControlledUnits;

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
        attackClosest(controlledOfficer.toArray(new GameUnit[0]));
        moveToEdgeOfAttack(controlledOfficer.toArray(new GameUnit[0]));
    }

    public void securityUpdate(long now) {
        attackClosest(controlledSecurity.toArray(new GameUnit[0]));
        moveLeftRight(controlledSecurity.toArray(new GameUnit[0]), now );
        for (GameUnit unit : controlledSecurity) {
            unit.update();
        }
    }

    public void chiefUpdate(long now) {
        attackClosest(controlledChief.toArray(new GameUnit[0]));
        moveLeftRight(controlledChief.toArray(new GameUnit[0]), now);
        for (GameUnit unit : controlledChief) {
            unit.update();
        }
    }

    public void bossUpdate(long now) {
        attackClosest(controlledBoss.toArray(new GameUnit[0]));
        moveLeftRight(controlledBoss.toArray(new GameUnit[0]), now);
        for (GameUnit unit : controlledBoss) {
            unit.update();
        }
    }

    private void attackClosest(GameUnit[] units) {

        for (GameUnit unit : units) {
            GameUnit closest = LevelUnitPositions.findClosestToFromList(unit,
                    playerControlledUnits);

            // is redundant, since findClosestToFromList returns null only if
            // units is empty, which will lead to skipping the for cycle
            assert closest != null && closest != unit;

            double angleToClosest = LevelUnitPositions.angleBetweenUnits(unit, closest);
            unit.setDirection(angleToClosest);

            if(unit.getAttack() != null) {
                unit.onAttack();
            }
        }
    }

    private void moveLeftRight(GameUnit[] units, long now) {
        for (GameUnit unit : units) {
            int dir = now % 600_000_000 > 300_000_000 ? 1 : -1;
            unit.setVx(unit.getSpeed() * dir);
        }
    }

    public void moveToPlayerControlledUnit(GameUnit[] units){

    }

    public void moveToEdgeOfAttack(GameUnit[] units){
        for (GameUnit unit : units) {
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
    }


    public void update(long now) {
        officerUpdate(now);
        securityUpdate(now);
        chiefUpdate(now);
        bossUpdate(now);
    }
}
