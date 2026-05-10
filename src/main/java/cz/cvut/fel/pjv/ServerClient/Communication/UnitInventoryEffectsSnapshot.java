package cz.cvut.fel.pjv.ServerClient.Communication;

import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.UnitEffects;
import cz.cvut.fel.pjv.impl.unit.UnitInventoryData;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Serializable snapshot combining {@link UnitInventoryData} and {@link UnitEffects}.
 * <p>
 * This record intentionally stores only primitive/enum/collection state, because the original
 * classes reference non-serializable components (e.g. {@code Inventory} / {@code ItemEffectManager}).
 */
public record UnitInventoryEffectsSnapshot(
        List<InventoryItemSnapshot> inventoryItems,
        Set<ItemType> collectedItemTypes,
        int attackCounter,
        boolean doubleHold,
        boolean reactiveShield,
        boolean autoDefibrillatorUsed,
        int invulnerabilityTimer,
        boolean slowed,
        int slowTimer,
        int originalSpeed,
        int concentrationRegenTimer
) implements Serializable {

    private static final long serialVersionUID = 1L;

    public static record InventoryItemSnapshot(ItemType type, int price) implements Serializable {
        private static final long serialVersionUID = 1L;
    }

    public static UnitInventoryEffectsSnapshot snapshot(UnitInventoryData inventoryData, UnitEffects effects) {
        Objects.requireNonNull(inventoryData, "inventoryData");
        Objects.requireNonNull(effects, "effects");

        List<InventoryItemSnapshot> items = inventoryData.getInventory()
                .getItems()
                .stream()
                .map(i -> new InventoryItemSnapshot(i.getType(), i.getPrice()))
                .toList();

        return new UnitInventoryEffectsSnapshot(
                items,
                inventoryData.getCollectedItemTypes(),
                effects.getAttackCounter(),
                effects.isDoubleHold(),
                effects.isReactiveShield(),
                effects.isAutoDefibrillatorUsed(),
                effects.getInvulnerabilityTimer(),
                effects.isSlowed(),
                effects.getSlowTimer(),
                effects.getOriginalSpeed(),
                effects.getConcentrationRegenTimer()
        );
    }

    public UnitInventoryData toUnitInventoryData() {
        UnitInventoryData data = new UnitInventoryData();

        for (InventoryItemSnapshot item : inventoryItems) {
            data.addItemToInventory(new Item(item.type(), item.price()));
        }

        for (ItemType itemType : collectedItemTypes) {
            data.registerCollectedItem(itemType);
        }

        return data;
    }

    public UnitEffects toUnitEffects() {
        return new UnitEffects(
                attackCounter,
                doubleHold,
                reactiveShield,
                autoDefibrillatorUsed,
                invulnerabilityTimer,
                slowed,
                slowTimer,
                originalSpeed,
                concentrationRegenTimer
        );
    }
}

