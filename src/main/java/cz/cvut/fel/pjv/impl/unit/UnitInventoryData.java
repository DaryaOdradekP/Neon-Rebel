package cz.cvut.fel.pjv.impl.unit;

import cz.cvut.fel.pjv.impl.items.Inventory;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemType;

import java.util.EnumSet;
import java.util.Set;

public class UnitInventoryData {
    private final Inventory inventory = new Inventory();
    private final Set<ItemType> collectedItemTypes = EnumSet.noneOf(ItemType.class);

    public Inventory getInventory() {
        return inventory;
    }

    public boolean addItemToInventory(Item item) {
        return inventory.addItem(item);
    }

    public boolean hasItem(ItemType itemType) {
        return inventory.hasItem(itemType);
    }

    public int countItem(ItemType itemType) {
        return inventory.countItem(itemType);
    }

    public boolean hasCollectedItem(ItemType itemType) {
        return collectedItemTypes.contains(itemType);
    }

    public void registerCollectedItem(ItemType itemType) {
        collectedItemTypes.add(itemType);
    }

    public Set<ItemType> getCollectedItemTypes() {
        return EnumSet.copyOf(collectedItemTypes);
    }

    public void clearInventory() {
        inventory.clear();
    }
}
