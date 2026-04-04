package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Trader is an interactable object that offers 3 random items for sale.
// The unit can interact with the trader if it is close enough.
// Item purchase is handled separately by item index.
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
    public InteractionResult onInteraction(GameUnit gameUnit) {
        // Checks if the unit is close enough to interact with the trader
        // Does NOT perform a purchase, only validates interaction availability
        if (!canInteractWith(gameUnit)) {
            return InteractionResult.TOO_FAR;
        }

        // If trader has no items left, interaction is possible but pointless
        if (itemsForSale.isEmpty()) {
            return InteractionResult.NO_ITEMS;
        }

        // Interaction is valid, UI/shop can be opened
        return InteractionResult.SUCCESS;
    }

    public InteractionResult buyItem(GameUnit gameUnit, int index) {
        // Handles actual purchase of an item by index

        if (!canInteractWith(gameUnit)) {
            return InteractionResult.TOO_FAR;
        }

        if (itemsForSale.isEmpty()) {
            return InteractionResult.NO_ITEMS;
        }

        if (index < 0 || index >= itemsForSale.size()) {
            return InteractionResult.NO_ITEMS;
        }

        TraderItem itemToBuy = itemsForSale.get(index);

        if (!gameUnit.hasEnoughCoins(itemToBuy.getPrice())) {
            return InteractionResult.NOT_ENOUGH_COINS;
        }

        gameUnit.spendCoins(itemToBuy.getPrice());
        itemsForSale.remove(index);

        return InteractionResult.SUCCESS;
    }
}
