package cz.cvut.fel.pjv.impl.unit.utils;

import cz.cvut.fel.pjv.impl.unit.GameUnit;

import java.util.LinkedList;
import java.util.List;

public class EnemyAI {
    private static final List<GameUnit> controlledOfficer= new LinkedList<>();
    private static final List<GameUnit> controlledSecurity = new LinkedList<>();
    private static final List<GameUnit> controlledChief= new LinkedList<>();
    private static final List<GameUnit> controlledBoss= new LinkedList<>();
    private static final List<GameUnit> playerControlledUnits = new LinkedList<>();
    private static int timer = 0;

    public static void reset() {
        controlledBoss.clear();
        controlledChief.clear();
        controlledSecurity.clear();
        controlledOfficer.clear();
    }

    public static void addOfficer(GameUnit officer) {
        System.out.println("Officer added");
        controlledOfficer.add(officer);
    }

    public static void addSecurity(GameUnit security) {
        controlledSecurity.add(security);
    }

    public static void addChief(GameUnit chief) {
        controlledChief.add(chief);
    }

    public static void addBoss(GameUnit boss) {
        controlledBoss.add(boss);
    }

    public static void addPlayerControlledUnit(GameUnit player) {
        playerControlledUnits.add(player);
    }

    // Updates stated below do not require units to be appropriate types.
    // They are designed so any unit can behave itself like any enemy type.

    public static void officerUpdate() {
//        attackClosest(controlledOfficer.toArray(new GameUnit[0]));
        moveLeftRight(controlledOfficer.toArray(new GameUnit[0]));
        for (GameUnit unit : controlledOfficer) {
            unit.update();
        }
    }

    public static void securityUpdate() {
        attackClosest(controlledSecurity.toArray(new GameUnit[0]));
        moveLeftRight(controlledSecurity.toArray(new GameUnit[0]));
        for (GameUnit unit : controlledSecurity) {
            unit.update();
        }
    }

    public static void chiefUpdate() {
        attackClosest(controlledChief.toArray(new GameUnit[0]));
        moveLeftRight(controlledChief.toArray(new GameUnit[0]));
        for (GameUnit unit : controlledChief) {
            unit.update();
        }
    }

    public static void bossUpdate() {
        attackClosest(controlledBoss.toArray(new GameUnit[0]));
        moveLeftRight(controlledBoss.toArray(new GameUnit[0]));
        for (GameUnit unit : controlledBoss) {
            unit.update();
        }
    }

    private static void attackClosest(GameUnit[] units) {

        for (GameUnit unit : units) {
            GameUnit closest = LevelUnitPositions.findClosestToFromList(unit,
                    playerControlledUnits.toArray(new GameUnit[0]));

            // is redundant, since findClosestToFromList returns null only if
            // units is empty, which will lead to skipping the for cycle
            assert closest != null;

            double angleToClosest = LevelUnitPositions.angleBetweenUnits(unit, closest);
            unit.setDirection(angleToClosest);

            if(unit.getAttack() != null) {
                unit.onAttack();
            }
        }
    }

    private static void moveLeftRight(GameUnit[] units) {
        for (GameUnit unit : units) {
            int dir = timer % 180 >= 90 ? 1 : -1;
            unit.setVx(unit.getSpeed() * dir);
        }
    }

    public static void moveToPlayerControlledUnit(GameUnit[] units){

    }

    public static void moveToEdgeOfAttack(GameUnit[] units){

    }


    public static void update() {
        timer++;
        officerUpdate();
        securityUpdate();
        chiefUpdate();
        bossUpdate();
    }
}
