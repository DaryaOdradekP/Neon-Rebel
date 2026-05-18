package cz.cvut.fel.pjv.impl.items;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores items owned by a unit.
 * <p>
 * The inventory does not allow duplicate item types. Each item type can be
 * stored only once.
 */
public class Inventory {

    private final List<Item> items = new ArrayList<>();

    /**
     * Adds an item to the inventory.
     * <p>
     * The item is not added if another item of the same type is already present.
     *
     * @param item item to add
     * @return {@code true} if the item was added, {@code false} if the item type is already present
     */
    public boolean addItem(Item item) {
        if (hasItem(item.getType())) {
            return false;
        }

        items.add(item);
        return true;
    }

    /**
     * Removes a specific item instance from the inventory.
     *
     * @param item item instance to remove
     * @return {@code true} if the item was removed
     */
    public boolean removeItem(Item item) {
        return items.remove(item);
    }

    /**
     * Removes the first item with the given type from the inventory.
     *
     * @param itemType item type to remove
     * @return {@code true} if an item of this type was found and removed
     */
    public boolean removeItem(ItemType itemType) {
        for (Item item : items) {
            if (item.getType() == itemType) {
                return items.remove(item);
            }
        }

        return false;
    }

    /**
     * Returns a copy of all items in the inventory.
     *
     * @return copied list of inventory items
     */
    public List<Item> getItems() {
        return new ArrayList<>(items);
    }

    /**
     * Checks whether the inventory contains an item of the given type.
     *
     * @param itemType item type to check
     * @return {@code true} if the inventory contains this item type
     */
    public boolean hasItem(ItemType itemType) {
        for (Item item : items) {
            if (item.getType() == itemType) {
                return true;
            }
        }

        return false;
    }

    /**
     * Counts items of the given type.
     * <p>
     * Since duplicate item types are not allowed, this usually returns either
     * {@code 0} or {@code 1}.
     *
     * @param itemType item type to count
     * @return number of items with the given type
     */
    public int countItem(ItemType itemType) {
        int count = 0;

        for (Item item : items) {
            if (item.getType() == itemType) {
                count++;
            }
        }

        return count;
    }

    /**
     * Checks whether the inventory has no items.
     *
     * @return {@code true} if the inventory is empty
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Returns the number of items in the inventory.
     *
     * @return inventory size
     */
    public int size() {
        return items.size();
    }

    /**
     * Removes all items from the inventory.
     */
    public void clear() {
        items.clear();
    }
}
