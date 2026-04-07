package cz.cvut.fel.pjv.impl.items;

import java.util.ArrayList;
import java.util.List;

public class Inventory {

    private final List<Item> items = new ArrayList<>();

    public void addItem(Item item) {
        items.add(item);
    }

    public boolean removeItem(Item item) {
        return items.remove(item);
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
}
