package cz.cvut.fel.pjv.impl.items;

import java.util.ArrayList;
import java.util.List;

public class Inventory {

    private final List<Item> items = new ArrayList<>();

    public boolean addItem(Item item) {
        if (hasItem(item.getType())) {
            return false;
        }

        items.add(item);
        return true;
    }

    public boolean removeItem(Item item) {
        return items.remove(item);
    }

    public boolean removeItem(ItemType itemType) {
        for (Item item : items) {
            if (item.getType() == itemType) {
                return items.remove(item);
            }
        }
        return false;
    }

    public List<Item> getItems() {
        return new ArrayList<>(items);
    }

    public boolean hasItem(ItemType itemType) {
        for (Item item : items) {
            if (item.getType() == itemType) {
                return true;
            }
        }
        return false;
    }

    // counts items of this type 0/1
    public int countItem(ItemType itemType) {
        int count = 0;
        for (Item item : items) {
            if (item.getType() == itemType) {
                count++;
            }
        }
        return count;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int size() {
        return items.size();
    }

    public void clear() {
        items.clear();
    }
}
