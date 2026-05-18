package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnergyDrinkMachineTest {

    @Test
    void canInteractWith() {
        EnergyDrinkMachine energyDrinkMachine = new EnergyDrinkMachine(0, 0);
        GameUnit main = new GameUnit(0, 0, true, 1, Units.DETECTIVE);

        assertTrue(energyDrinkMachine.canInteractWith(main));
    }

    @Test
    void canInteractWith1() {
        EnergyDrinkMachine energyDrinkMachine = new EnergyDrinkMachine(0, 0);
        GameUnit main = new GameUnit(0, 100, true, 1, Units.DETECTIVE);
        assertFalse(energyDrinkMachine.canInteractWith(main));
    }

    @Test
    void onInteraction() {
        EnergyDrinkMachine energyDrinkMachine = new EnergyDrinkMachine(0, 0);
        GameUnit main = new GameUnit(0, 0, true, 1, Units.DETECTIVE);
        main.setCoins(100);

        energyDrinkMachine.onInteraction(main);
        assertEquals(Units.DETECTIVE.getMaxHealth() + 1, main.getMaxHealth());
    }

    @Test
    void onInteraction1() {
        EnergyDrinkMachine energyDrinkMachine = new EnergyDrinkMachine(0, 0);
        GameUnit main = new GameUnit(0, 0, true, 1, Units.DETECTIVE);
        main.setCoins(0);

        energyDrinkMachine.onInteraction(main);
        assertEquals(Units.DETECTIVE.getMaxHealth(), main.getMaxHealth());
    }
}