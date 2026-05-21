package cz.cvut.fel.pjv.impl.unit.utils;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.Attacks;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UnitManagerTest {

    @Test
    void unitsOnAttackLine() {
        UnitManager unitManager = new UnitManager();
        GameUnit main = new GameUnit(100, 100, true, 1, Units.DETECTIVE);
        main.setAttack(new Attack(main, Attacks.PISTOL_SHOT, unitManager));
        main.setDirection(0);

        GameUnit unit1 = new GameUnit(400, 100, false, 3, Units.DETECTIVE);
        GameUnit unit2 = new GameUnit(100, 400, false, 4, Units.DETECTIVE);

        unitManager.addUnit(main);
        unitManager.addUnit(unit1);
        unitManager.addUnit(unit2);

        GameUnit[] units = unitManager.unitsOnAttackLine(main);
        assertEquals(1, units.length);
    }

    @Test
    void updateUnitStatus() {
        UnitManager unitManager = new UnitManager();
        GameUnit main = new GameUnit(100, 100, false, 1, Units.DETECTIVE);
        main.setHealth(0);
        unitManager.addUnit(main);
        GameUnit[] units = unitManager.updateUnitStatus();
        assertEquals(1, units.length);

    }

    @Test
    void findClosestTo() {
        UnitManager unitManager = new UnitManager();
        GameUnit main = new GameUnit(100, 100, true, 1, Units.DETECTIVE);
        GameUnit unit1 = new GameUnit(101, 101, true, 3, Units.DETECTIVE);
        GameUnit unit2 = new GameUnit(400, 400, true, 4, Units.DETECTIVE);

        unitManager.addUnit(main);
        unitManager.addUnit(unit1);
        unitManager.addUnit(unit2);

        GameUnit closest = unitManager.findClosestTo(main);
        assertEquals(main, closest);
    }

    @Test
    void findClosetAlignmentUnit() {
        UnitManager unitManager = new UnitManager();
        GameUnit main = new GameUnit(100, 100, true, 1, Units.DETECTIVE);
        GameUnit unit1 = new GameUnit(101, 101, false, 3, Units.DETECTIVE);
        GameUnit unit2 = new GameUnit(400, 400, true, 4, Units.DETECTIVE);

        unitManager.addUnit(main);
        unitManager.addUnit(unit1);
        unitManager.addUnit(unit2);

        GameUnit closest = unitManager.findClosetAlignmentUnit(main, false);
        assertEquals(unit1, closest);
    }

    @Test
    void findClosestToFromList() {
        UnitManager unitManager = new UnitManager();
        GameUnit main = new GameUnit(100, 100, true, 1, Units.DETECTIVE);
        GameUnit unit1 = new GameUnit(101, 101, true, 3, Units.DETECTIVE);
        GameUnit unit2 = new GameUnit(400, 400, true, 4, Units.DETECTIVE);
        GameUnit[] units = {unit1, unit2};

        GameUnit closest = unitManager.findClosestToFromList(main, units);
        assertEquals(unit1, closest);

    }

    @Test
    void findUnitsInRadius() {
        UnitManager unitManager = new UnitManager();
        GameUnit main = new GameUnit(100, 100, true, 1, Units.DETECTIVE);
        GameUnit unit1 = new GameUnit(101, 101, true, 3, Units.DETECTIVE);
        GameUnit unit2 = new GameUnit(400, 400, true, 4, Units.DETECTIVE);
        unitManager.addUnit(main);
        unitManager.addUnit(unit1);
        unitManager.addUnit(unit2);

        GameUnit[] units = unitManager.findUnitsInRadius(100, 100, 100);
        assertEquals(2, units.length);
    }

    @Test
    void unitDistance() {
        UnitManager unitManager = new UnitManager();
        GameUnit main = new GameUnit(0, 0, true, 1, Units.DETECTIVE);
        GameUnit unit1 = new GameUnit(300, 400, true, 3, Units.DETECTIVE);

        double distance = unitManager.unitDistance(main, unit1);
        assertEquals(500, distance);
    }
}