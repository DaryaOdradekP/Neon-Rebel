package cz.cvut.fel.pjv.ServerClient.Communication;

import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.UnitEffects;
import cz.cvut.fel.pjv.impl.unit.UnitInventoryData;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public record ClientUnitInventoryData(List<InventoryItemSnapshot> inventoryItems,
                                      Set<ItemType> collectedItemTypes) implements Payload {

    private static final long serialVersionUID = 1L;

    @Override
    public byte[] toBytes() {
        return new byte[0];
    }

    public record InventoryItemSnapshot(ItemType type, int price) implements Serializable {
        private static final long serialVersionUID = 1L;
    }

    public static ClientUnitInventoryData snapshot(UnitInventoryData inventoryData) {
        Objects.requireNonNull(inventoryData, "inventoryData");

        List<InventoryItemSnapshot> items = inventoryData.getInventory()
                .getItems()
                .stream()                .map(i -> new InventoryItemSnapshot(i.getType(), i.getPrice()))
                .toList();

        return new ClientUnitInventoryData(items, inventoryData.getCollectedItemTypes());
    }


}
