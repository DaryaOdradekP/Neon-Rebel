package cz.cvut.fel.pjv.impl.Interactables;

// стоило бы перенести в модел или айтемс потом
public class TraderItem {

    private final String name;
    private final int price;

    public TraderItem(String name, int price) {
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }
}
