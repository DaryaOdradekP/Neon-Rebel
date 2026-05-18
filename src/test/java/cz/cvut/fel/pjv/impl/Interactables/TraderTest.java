package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemService;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TraderTest {

    @Test
    void canInteractWith() {
        Trader trader = new Trader(0, 0, new ItemService());
        GameUnit main = new GameUnit(0, 0, true, 1, Units.DETECTIVE);
        assertTrue(trader.canInteractWith(main));
    }

    @Test
    void onInteraction() {
        Trader trader = new Trader(0, 0, new ItemService());
        GameUnit main = new GameUnit(0, 0, true, 1, Units.DETECTIVE);
        assertEquals(InteractionResult.SUCCESS, trader.onInteraction(main));
    }

    @Test
    void buyItem() {
        Trader trader = new Trader(0, 0, new ItemService());
        GameUnit main = new GameUnit(0, 0, true, 1, Units.DETECTIVE);
        main.setCoins(100);
        assertEquals(InteractionResult.SUCCESS, trader.buyItem(main, 0));
    }

    @Test
    void buyItem1() {
        Trader trader = new Trader(0, 0, new ItemService());
        GameUnit main = new GameUnit(0, 0, true, 1, Units.DETECTIVE);
        main.setCoins(100);
        trader.buyItem(main, 0);
        assertFalse(main.getInventory().getItems().isEmpty());
    }
}