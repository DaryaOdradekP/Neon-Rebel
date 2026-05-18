package cz.cvut.fel.pjv.impl.items;

import cz.cvut.fel.pjv.ServerClient.Client.ClientServerCom;
import cz.cvut.fel.pjv.ServerClient.Communication.ClientItemData;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

/**
 * Service class that controls whether a unit can obtain an item
 * and handles adding items to inventory.
 * <p>
 * In multiplayer mode it also sends item pickup information to the server.
 */
public class ItemService {
    private final ClientServerCom clientServerCom;

    /**
     * Creates an item service with optional server communication.
     *
     * @param clientServerCom server communication used in multiplayer mode,
     *                        or {@code null} in singleplayer mode
     */
    public ItemService(ClientServerCom clientServerCom) {
        this.clientServerCom = clientServerCom;
    }

    /**
     * Creates an item service without server communication.
     */
    public ItemService() {
        this(null);
    }

    /**
     * Checks whether a unit can obtain the given item.
     *
     * @param unit unit that wants to obtain the item
     * @param item item to check
     * @return {@code true} if the item can be obtained
     */
    public boolean canObtainItem(GameUnit unit, Item item) {
        if (unit == null || item == null) {
            return false;
        }

        return canObtainItem(unit, item.getType());
    }

    /**
     * Checks whether a unit can obtain an item of the given type.
     * <p>
     * A unit cannot obtain an item if it already has it in inventory
     * or if it has already collected this item type before.
     *
     * @param unit unit that wants to obtain the item
     * @param itemType item type to check
     * @return {@code true} if the item type can be obtained
     */
    public boolean canObtainItem(GameUnit unit, ItemType itemType) {
        if (unit == null || itemType == null) {
            return false;
        }

        return !unit.hasCollectedItem(itemType) && !unit.hasItem(itemType);
    }

    /**
     * Tries to add an item to the unit inventory.
     * <p>
     * If the item is successfully added, the item type is registered as collected.
     * In multiplayer mode the item pickup is also sent to the server.
     *
     * @param unit unit that obtains the item
     * @param item item to obtain
     * @return {@code true} if the item was successfully obtained
     */
    public boolean tryObtainItem(GameUnit unit, Item item) {
        if (!canObtainItem(unit, item)) {
            return false;
        }

        boolean added = unit.addItemToInventory(item);
        if (!added) {
            return false;
        }

        if (clientServerCom != null) {
            clientServerCom.addToQueue(ClientItemData.snapshot(item.getType(), unit));
        }

        unit.registerCollectedItem(item.getType());
        return true;
    }
}
