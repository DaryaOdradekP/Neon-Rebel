package cz.cvut.fel.pjv.impl.items;

import java.util.Objects;

/**
 * Represents one item in the game.
 * <p>
 * An item has a type and a price. The type defines its code name and gameplay
 * effect, while the price is used mainly by traders and shop-related logic.
 */
public class Item {

    private final ItemType type;
    private final int price;

    /**
     * Creates an item with the given type and price.
     *
     * @param type item type that defines item identity and effect
     * @param price item price used for buying or selling logic
     */
    public Item(ItemType type, int price) {
        this.type = Objects.requireNonNull(type, "type");
        this.price = price;
    }

    /**
     * Returns the item type.
     *
     * @return item type
     */
    public ItemType getType() {
        return type;
    }

    /**
     * Returns the stable code name of this item type.
     * <p>
     * The code name is used for saving and loading items.
     *
     * @return item code name
     */
    public String getCodeName() {
        return type.getCodeName();
    }

    /**
     * Returns the item price.
     *
     * @return item price
     */
    public int getPrice() {
        return price;
    }
}
