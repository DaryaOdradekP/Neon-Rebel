package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Trader is an interactable object that offers 3 random items for sale.
// Player can interact if close enough and buy items by index.
public class Trader extends GameItem implements Interactable {

    private static final double INTERACTION_DISTANCE = 60.0;

    // All possible items trader can sell
    private static final List<Item> ALL_ITEMS = List.of(
            new Item(ItemType.NEON_EMITTER, 5),
            new Item(ItemType.OVERCLOCK_CHIP, 7),
            new Item(ItemType.ENERGY_CONDENSER, 10),
            new Item(ItemType.DATA_PARASITE, 6),
            new Item(ItemType.RESONANCE_CRYSTAL, 12),
            new Item(ItemType.FRAGMENTATION_CORE, 15),
            new Item(ItemType.AUTO_DEFIBRILLATOR, 8)
    );

    private final List<Item> itemsForSale;

    public Trader(int width, int height, int posY, int posX, String imgFolder) {
        super(width, height, posY, posX, imgFolder);
        this.itemsForSale = generateRandomItems();
    }

    // Selects 3 random items from ALL_ITEMS
    private List<Item> generateRandomItems() {
        List<Item> shuffledItems = new ArrayList<>(ALL_ITEMS);
        Collections.shuffle(shuffledItems);
        return new ArrayList<>(shuffledItems.subList(0, 3));
    }

    // Returns copy of items to prevent external modification
    public List<Item> getItemsForSale() {
        return new ArrayList<>(itemsForSale);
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
        // Checks if interaction is possible (distance + items availability)

        if (!canInteractWith(gameUnit)) {
            return InteractionResult.TOO_FAR;
        }

        if (itemsForSale.isEmpty()) {
            return InteractionResult.NO_ITEMS;
        }

        return InteractionResult.SUCCESS;
    }

    // Attempts to buy an item by index
    public InteractionResult buyItem(GameUnit gameUnit, int index) {

        if (!canInteractWith(gameUnit)) {
            return InteractionResult.TOO_FAR;
        }

        if (itemsForSale.isEmpty()) {
            return InteractionResult.NO_ITEMS;
        }

        if (index < 0 || index >= itemsForSale.size()) {
            return InteractionResult.INVALID_INDEX;
        }

        Item itemToBuy = itemsForSale.get(index);

        if (!gameUnit.hasEnoughCoins(itemToBuy.getPrice())) {
            return InteractionResult.NOT_ENOUGH_COINS;
        }

        // Perform purchase
        gameUnit.spendCoins(itemToBuy.getPrice());
        gameUnit.addItemToInventory(itemToBuy);
        itemsForSale.remove(index);

        return InteractionResult.SUCCESS;
    }
}
