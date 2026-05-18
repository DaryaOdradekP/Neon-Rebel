package cz.cvut.fel.pjv.ServerClient.Communication;

import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.UnitInventoryData;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Payload containing inventory-related data of a client unit.
 * <p>
 * This record stores current inventory items and item types that were already
 * collected by the unit. It is used to transfer inventory state between
 * multiplayer components.
 *
 * @param inventoryItems items currently stored in the inventory
 * @param collectedItemTypes item types already collected during the game
 */
public record ClientUnitInventoryData(List<InventoryItemSnapshot> inventoryItems,
                                      Set<ItemType> collectedItemTypes) implements Payload {

    private static final long serialVersionUID = 1L;

    /**
     * Serializes this inventory data into bytes.
     * <p>
     * This method is currently not implemented and returns an empty byte array.
     *
     * @return empty byte array
     */
    @Override
    public byte[] toBytes() {
        return new byte[0];
    }

    /**
     * Snapshot of one inventory item.
     *
     * @param type item type
     * @param price item price
     */
    public record InventoryItemSnapshot(ItemType type, int price) implements Serializable {
        private static final long serialVersionUID = 1L;
    }

    /**
     * Creates an inventory data snapshot from unit inventory data.
     *
     * @param inventoryData inventory data to copy
     * @return inventory snapshot payload
     * @throws NullPointerException if inventory data is {@code null}
     */
    public static ClientUnitInventoryData snapshot(UnitInventoryData inventoryData) {
        Objects.requireNonNull(inventoryData, "inventoryData");

        List<InventoryItemSnapshot> items = inventoryData.getInventory()
                .getItems()
                .stream()
                .map(item -> new InventoryItemSnapshot(item.getType(), item.getPrice()))
                .toList();

        return new ClientUnitInventoryData(items, inventoryData.getCollectedItemTypes());
    }
}
