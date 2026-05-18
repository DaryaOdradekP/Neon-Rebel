package cz.cvut.fel.pjv.impl.unit;

import cz.cvut.fel.pjv.impl.items.Inventory;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemType;

import java.util.EnumSet;
import java.util.Set;

/**
 * Stores inventory-related data of a game unit.
 * <p>
 * This class wraps the unit inventory and also remembers which item types
 * were already collected during the game. It also combines specific item pairs
 * into set items when both required items are obtained.
 */
public class UnitInventoryData {
    private final Inventory inventory = new Inventory();
    private final Set<ItemType> collectedItemTypes = EnumSet.noneOf(ItemType.class);

    /**
     * Returns the unit inventory.
     *
     * @return inventory object
     */
    public Inventory getInventory() {
        return inventory;
    }

    /**
     * Adds an item to the inventory.
     * <p>
     * After a successful addition, this method checks whether any item set
     * can be created from the current inventory contents.
     *
     * @param item item to add
     * @return {@code true} if the item was added
     */
    public boolean addItemToInventory(Item item) {
        boolean added = inventory.addItem(item);

        if (added) {
            combineSetsIfPossible();
        }

        return added;
    }

    /**
     * Checks whether the unit has an item type.
     * <p>
     * This also returns {@code true} for items that are part of an already
     * owned set item.
     *
     * @param itemType item type to check
     * @return {@code true} if the item or its set equivalent is owned
     */
    public boolean hasItem(ItemType itemType) {
        if (inventory.hasItem(itemType)) {
            return true;
        }

        return isItemPartOfOwnedSet(itemType);
    }

    /**
     * Counts items of the given type in the inventory.
     *
     * @param itemType item type to count
     * @return number of items of this type
     */
    public int countItem(ItemType itemType) {
        return inventory.countItem(itemType);
    }

    /**
     * Checks whether this item type has already been collected before.
     *
     * @param itemType item type to check
     * @return {@code true} if the item type was already collected
     */
    public boolean hasCollectedItem(ItemType itemType) {
        return collectedItemTypes.contains(itemType);
    }

    /**
     * Registers an item type as collected.
     *
     * @param itemType collected item type
     */
    public void registerCollectedItem(ItemType itemType) {
        collectedItemTypes.add(itemType);
    }

    /**
     * Returns a copy of collected item types.
     *
     * @return copied set of collected item types
     */
    public Set<ItemType> getCollectedItemTypes() {
        return EnumSet.copyOf(collectedItemTypes);
    }

    /**
     * Clears all items from the inventory.
     */
    public void clearInventory() {
        inventory.clear();
    }

    /**
     * Removes an item of the given type from the inventory.
     *
     * @param itemType item type to remove
     * @return {@code true} if the item was removed
     */
    public boolean removeItemFromInventory(ItemType itemType) {
        return inventory.removeItem(itemType);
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
