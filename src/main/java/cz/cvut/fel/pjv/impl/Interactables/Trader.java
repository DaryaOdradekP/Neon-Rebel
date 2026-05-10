package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemService;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Trader extends IntractableGameItem {

    private static final double INTERACTION_DISTANCE = 60.0;
    private static final int ITEMS_FOR_SALE_COUNT = 3;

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
    private final ItemService itemService;

    public Trader(double posY, double posX) {
        super(posX, posY, ImgId.TRADER);
        this.itemsForSale = generateRandomItems();
        this.itemService = new ItemService();
    }

    public Trader(double posY, double posX, ItemService itemService) {
        super(posX, posY, ImgId.TRADER);
        this.itemsForSale = generateRandomItems();
        this.itemService = itemService;
    }

    private List<Item> generateRandomItems() {
        List<Item> shuffledItems = new ArrayList<>(ALL_ITEMS);
        Collections.shuffle(shuffledItems);

        int count = Math.min(ITEMS_FOR_SALE_COUNT, shuffledItems.size());
        return new ArrayList<>(shuffledItems.subList(0, count));
    }

    public List<Item> getItemsForSale() {
        return new ArrayList<>(itemsForSale);
    }

    @Override
    public boolean canInteractWith(GameUnit gameUnit) {
        if (gameUnit == null) {
            return false;
        }

        double unitX = gameUnit.getPosX();
        double unitY = gameUnit.getPosY();

        double traderCenterX = posX + getWidth() / 2.0;
        double traderCenterY = posY + getHeight() / 2.0;

        double dx = unitX - traderCenterX;
        double dy = unitY - traderCenterY;

        double distance = Math.sqrt(dx * dx + dy * dy);
        return distance <= INTERACTION_DISTANCE;
    }

    @Override
    public InteractionResult onInteraction(GameUnit gameUnit) {
        return getInteractionAvailability(gameUnit);
    }

    public InteractionResult buyItem(GameUnit gameUnit, int index) {
        InteractionResult availability = getBuyAvailability(gameUnit, index);
        if (availability != InteractionResult.SUCCESS) {
            return availability;
        }

        Item item = getItemByIndex(index);
        performPurchase(gameUnit, item);
        removeItemFromSale(index);

        return InteractionResult.SUCCESS;
    }

    private InteractionResult getInteractionAvailability(GameUnit gameUnit) {
        if (gameUnit == null) {
            return InteractionResult.CANNOT_INTERACT;
        }

        if (!canInteractWith(gameUnit)) {
            return InteractionResult.TOO_FAR;
        }

        if (itemsForSale.isEmpty()) {
            return InteractionResult.NO_ITEMS;
        }

        return InteractionResult.SUCCESS;
    }

    private InteractionResult getBuyAvailability(GameUnit gameUnit, int index) {
        if (gameUnit == null) {
            return InteractionResult.CANNOT_INTERACT;
        }

        if (!canInteractWith(gameUnit)) {
            return InteractionResult.TOO_FAR;
        }

        if (!isValidIndex(index)) {
            return InteractionResult.NO_ITEMS;
        }

        Item item = getItemByIndex(index);

        if (!itemService.canObtainItem(gameUnit, item)) {
            return InteractionResult.ALREADY_OWNED;
        }

        if (!gameUnit.hasEnoughCoins(item.getPrice())) {
            return InteractionResult.NOT_ENOUGH_COINS;
        }

        return InteractionResult.SUCCESS;
    }

    private Item getItemByIndex(int index) {
        return itemsForSale.get(index);
    }

    private boolean isValidIndex(int index) {
        return index >= 0 && index < itemsForSale.size();
    }

    private void performPurchase(GameUnit gameUnit, Item item) {
        boolean success = itemService.tryObtainItem(gameUnit, item);
        if (success) {
            gameUnit.spendCoins(item.getPrice());
        }
    }

    private void removeItemFromSale(int index) {
        itemsForSale.remove(index);
    }
}
