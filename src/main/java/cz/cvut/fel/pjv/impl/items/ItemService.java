package cz.cvut.fel.pjv.impl.items;

import cz.cvut.fel.pjv.impl.unit.GameUnit;

public class ItemService {

    public boolean canObtainItem(GameUnit unit, Item item) {
        if (unit == null || item == null) {
            return false;
        }

        return canObtainItem(unit, item.getType());
    }

    public boolean canObtainItem(GameUnit unit, ItemType itemType) {
        if (unit == null || itemType == null) {
            return false;
        }

        return !unit.hasCollectedItem(itemType) && !unit.hasItem(itemType);
    }

    public boolean tryObtainItem(GameUnit unit, Item item) {
        if (!canObtainItem(unit, item)) {
            return false;
        }

        boolean added = unit.addItemToInventory(item);
        if (!added) {
            return false;
        }

        unit.registerCollectedItem(item.getType());
        return true;
    }
}
