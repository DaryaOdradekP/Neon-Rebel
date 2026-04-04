package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Trader extends GameItem implements Interactable {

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

    public Trader(int width, int height, int posY, int posX, String imgFolder) {
        super(width, height, posY, posX, imgFolder);
        this.itemsForSale = generateRandomItems();
    }

    private List<Item> generateRandomItems() {
        List<Item> shuffledItems = new ArrayList<>(ALL_ITEMS);
        Collections.shuffle(shuffledItems);
        return new ArrayList<>(shuffledItems.subList(0, ITEMS_FOR_SALE_COUNT));
    }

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
        return getInteractionAvailability(gameUnit);
    }

    public InteractionResult buyItem(GameUnit gameUnit, int index) {
        InteractionResult availabilityResult = getInteractionAvailability(gameUnit);
        if (availabilityResult != InteractionResult.SUCCESS) {
            return availabilityResult;
        }

        if (index < 0 || index >= itemsForSale.size()) {
            return InteractionResult.INVALID_INDEX;
        }

        Item itemToBuy = itemsForSale.get(index);

        if (!gameUnit.hasEnoughCoins(itemToBuy.getPrice())) {
            return InteractionResult.NOT_ENOUGH_COINS;
        }

        gameUnit.spendCoins(itemToBuy.getPrice());
        gameUnit.addItemToInventory(itemToBuy);
        itemsForSale.remove(index);

        return InteractionResult.SUCCESS;
    }

    private InteractionResult getInteractionAvailability(GameUnit gameUnit) {
        if (!canInteractWith(gameUnit)) {
            return InteractionResult.TOO_FAR;
        }

        if (itemsForSale.isEmpty()) {
            return InteractionResult.NO_ITEMS;
        }

        return InteractionResult.SUCCESS;
    }
}
