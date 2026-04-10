package cz.cvut.fel.pjv.impl.items;

public class Item {

    private final ItemType type;
    private final int price;

    public Item(ItemType type, int price) {
        this.type = type;
        this.price = price;
    }

    public ItemType getType() {
        return type;
    }

    public String getCodeName() {
        return type.getCodeName();
    }

    public int getPrice() {
        return price;
    }
}
