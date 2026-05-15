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
        boolean added = inventory.addItem(item);

        if (added) {
            combineSetsIfPossible();
        }

        return added;
    }

    public boolean hasItem(ItemType itemType) {
        if (inventory.hasItem(itemType)) {
            return true;
        }

        return isItemPartOfOwnedSet(itemType);
    }

    private boolean isItemPartOfOwnedSet(ItemType itemType) {
        if (inventory.hasItem(ItemType.NEON_CHAOS)) {
            return itemType == ItemType.NEON_EMITTER
                    || itemType == ItemType.FRAGMENTATION_CORE;
        }

        if (inventory.hasItem(ItemType.QUANTUM_OVERLOAD)) {
            return itemType == ItemType.OVERCLOCK_CHIP
                    || itemType == ItemType.ENERGY_CONDENSER;
        }

        return false;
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

    public boolean removeItemFromInventory(ItemType itemType) {
        return inventory.removeItem(itemType);
    }

    private void combineSetsIfPossible() {
        combineSet(
                ItemType.NEON_EMITTER,
                ItemType.FRAGMENTATION_CORE,
                ItemType.NEON_CHAOS
        );

        combineSet(
                ItemType.OVERCLOCK_CHIP,
                ItemType.ENERGY_CONDENSER,
                ItemType.QUANTUM_OVERLOAD
        );
    }

    private void combineSet(ItemType firstItem, ItemType secondItem, ItemType setItem) {
        if (inventory.hasItem(setItem)) {
            return;
        }

        if (!inventory.hasItem(firstItem) || !inventory.hasItem(secondItem)) {
            return;
        }

        inventory.removeItem(firstItem);
        inventory.removeItem(secondItem);
        inventory.addItem(new Item(setItem, 0));

        collectedItemTypes.add(setItem);
    }
}
