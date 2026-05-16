package cz.cvut.fel.pjv.impl.unit.utils;

import cz.cvut.fel.pjv.impl.unit.GameUnit;

import java.util.LinkedList;
import java.util.List;

public class EnemyAI {
    private final List<GameUnit> controlledOfficer= new LinkedList<>();
    private final List<GameUnit> controlledSecurity = new LinkedList<>();
    private final List<GameUnit> controlledChief= new LinkedList<>();
    private final List<GameUnit> controlledBoss= new LinkedList<>();
    private final List<GameUnit> playerControlledUnits = new LinkedList<>();
    private final UnitManager unitManager;
    private int timer = 0;

    public EnemyAI(UnitManager unitManager) {
        this.unitManager = unitManager;
    }

    public void reset() {
        controlledBoss.clear();
        controlledChief.clear();
        controlledSecurity.clear();
        controlledOfficer.clear();
    }

    public void addOfficer(GameUnit officer) {
        System.out.println("Officer added");
        controlledOfficer.add(officer);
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

    public void addPlayerControlledUnit(GameUnit player) {
        playerControlledUnits.add(player);
    }

    // Updates stated below do not require units to be appropriate types.
    // They are designed so any unit can behave itself like any enemy type.

    public void officerUpdate() {
//        attackClosest(controlledOfficer.toArray(new GameUnit[0]));
        moveLeftRight(controlledOfficer.toArray(new GameUnit[0]));
        for (GameUnit unit : controlledOfficer) {
            unit.update();
        }
    }

    public void securityUpdate() {
        attackClosest(controlledSecurity.toArray(new GameUnit[0]));
        moveLeftRight(controlledSecurity.toArray(new GameUnit[0]));
        for (GameUnit unit : controlledSecurity) {
            unit.update();
        }
    }

    public void chiefUpdate() {
        attackClosest(controlledChief.toArray(new GameUnit[0]));
        moveLeftRight(controlledChief.toArray(new GameUnit[0]));
        for (GameUnit unit : controlledChief) {
            unit.update();
        }
    }

    public void bossUpdate() {
        attackClosest(controlledBoss.toArray(new GameUnit[0]));
        moveLeftRight(controlledBoss.toArray(new GameUnit[0]));
        for (GameUnit unit : controlledBoss) {
            unit.update();
        }
    }

    private void attackClosest(GameUnit[] units) {

        for (GameUnit unit : units) {
            GameUnit closest = unitManager.findClosestToFromList(unit,
                    playerControlledUnits.toArray(new GameUnit[0]));

            // is redundant, since findClosestToFromList returns null only if
            // units is empty, which will lead to skipping the for cycle
            assert closest != null;

            double angleToClosest = unitManager.angleBetweenUnits(unit, closest);
            unit.setDirection(angleToClosest);

            if(unit.getAttack() != null) {
                unit.onAttack();
            }
        }
    }

    private void moveLeftRight(GameUnit[] units) {
        for (GameUnit unit : units) {
            int dir = timer % 180 >= 90 ? 1 : -1;
            unit.setVx(unit.getSpeed() * dir);
        }
    }



    public void update() {
        timer++;
        officerUpdate();
        securityUpdate();
        chiefUpdate();
        bossUpdate();
    }

    public int updateBossStatus(int lastId) {
        return 0;
    }
}
