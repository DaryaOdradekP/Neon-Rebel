package cz.cvut.fel.pjv.impl.items;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InventoryTest {

    @Test
    void addItem1() {
        Inventory inventory = new Inventory();
        Item item = new Item(ItemType.AUTO_DEFIBRILLATOR, 10);
        boolean ret = inventory.addItem(item);
        assertTrue(ret);
    }
    @Test
    void addItem2() {
        Inventory inventory = new Inventory();
        Item item = new Item(ItemType.AUTO_DEFIBRILLATOR, 10);
        inventory.addItem(item);
        boolean ret = inventory.addItem(item);
        assertFalse(ret);
    }

    @Test
    void removeItem() {
        Inventory inventory = new Inventory();
        Item item = new Item(ItemType.AUTO_DEFIBRILLATOR, 10);
        inventory.addItem(item);
        boolean ret = inventory.removeItem(item);
        assertTrue(ret);
    }

    @Test
    void testRemoveItem() {
        Inventory inventory = new Inventory();
        Item item = new Item(ItemType.AUTO_DEFIBRILLATOR, 10);
        inventory.addItem(item);
        boolean ret = inventory.removeItem(ItemType.AUTO_DEFIBRILLATOR);
        assertTrue(ret);
    }

    @Test
    void testRemoveItem1() {
        Inventory inventory = new Inventory();
        boolean ret = inventory.removeItem(ItemType.AUTO_DEFIBRILLATOR);
        assertFalse(ret);
    }

    @Test
    void getItems() {
        Inventory inventory = new Inventory();
        Item item = new Item(ItemType.AUTO_DEFIBRILLATOR, 10);
        inventory.addItem(item);
        Item[] items = inventory.getItems().toArray(new Item[0]);
        assertEquals(1, items.length);
    }

    @Test
    void getItems1() {
        Inventory inventory = new Inventory();
        Item item = new Item(ItemType.AUTO_DEFIBRILLATOR, 10);
        inventory.addItem(item);
        Item[] items = inventory.getItems().toArray(new Item[0]);
        assertEquals(items[0], item);
    }

    @Test
    void hasItem() {
        Inventory inventory = new Inventory();
        Item item = new Item(ItemType.AUTO_DEFIBRILLATOR, 10);
        inventory.addItem(item);
        boolean ret = inventory.hasItem(ItemType.AUTO_DEFIBRILLATOR);
        assertTrue(ret);
    }

    @Test
    void isEmpty() {
        Inventory inventory = new Inventory();
        boolean ret = inventory.isEmpty();
        assertTrue(ret);
    }

    @Test
    void size() {
        Inventory inventory = new Inventory();
        Item item = new Item(ItemType.AUTO_DEFIBRILLATOR, 10);
        inventory.addItem(item);
        int ret = inventory.size();
        assertEquals(1, ret);
    }

    @Test
    void clear() {
        Inventory inventory = new Inventory();
        Item item = new Item(ItemType.AUTO_DEFIBRILLATOR, 10);
        inventory.addItem(item);
        inventory.clear();
        boolean ret = inventory.isEmpty();
        assertTrue(ret);
    }
}