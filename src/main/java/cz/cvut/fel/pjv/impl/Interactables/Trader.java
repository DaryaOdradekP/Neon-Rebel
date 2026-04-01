package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// При создании торговец получает 3?? случайных предмета из общего списка. Позже расширится
public class Trader extends GameItem implements Interactable {

    private static final double INTERACTION_DISTANCE = 60.0;

    // пока рандом значения
    private static final List<TraderItem> ALL_ITEMS = List.of(
            new TraderItem("NeonEmitter", 5),
            new TraderItem("OverclockChip", 7),
            new TraderItem("EnergyCondenser", 10),
            new TraderItem("DataParasite", 6),
            new TraderItem("ResonanceCrystal", 12),
            new TraderItem("FragmentationCore", 15),
            new TraderItem("AutoDefibrillator", 8)
    );

    private final List<TraderItem> itemsForSale;

    public Trader(int width, int height, int posY, int posX, String imgFolder) {
        super(width, height, posY, posX, imgFolder);
        this.itemsForSale = generateRandomItems();
    }

    private List<TraderItem> generateRandomItems() {
        List<TraderItem> shuffledItems = new ArrayList<>(ALL_ITEMS);
        Collections.shuffle(shuffledItems);
        return new ArrayList<>(shuffledItems.subList(0, 3));
    }

    public List<TraderItem> getItemsForSale() {
        return itemsForSale;
    }

    @Override
    public boolean canInteractWith(GameUnit gameUnit) {
        double unitX = gameUnit.getPosX();
        double unitY = gameUnit.getPosY();

        double traderCenterX = this.posX + getWidth() / 2.0;
        double traderCenterY = this.posY + getHeight() / 2.0;

        double dx = unitX - traderCenterX;
        double dy = unitY - traderCenterY;

        double distance = Math.sqrt(dx * dx + dy * dy);
        return distance <= INTERACTION_DISTANCE;
    }

    @Override
    public boolean onInteraction(GameUnit gameUnit) {
        if (!canInteractWith(gameUnit)) {
            return false;
        }

        if (itemsForSale.isEmpty()) {
            return false;
        }

        TraderItem itemToBuy = itemsForSale.get(0);

        if (!gameUnit.hasEnoughCoins(itemToBuy.getPrice())) {
            return false;
        }

        gameUnit.spendCoins(itemToBuy.getPrice());
        itemsForSale.remove(0);

        return true;
    }
}
