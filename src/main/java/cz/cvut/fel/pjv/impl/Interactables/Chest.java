package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemService;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

import java.util.Random;

public class Chest extends IntractableGameItem {
    private static final double INTERACTION_DISTANCE = 60.0;
    private final ItemType itemType;
    private final ItemService itemService;

    /**
     * Creates an interactable game item at the given position.
     *
     * @param posX  item x position
     * @param posY  item y position
     * @param itemService service used to validate and obtain items
     */
    public Chest(double posX, double posY, ItemService itemService) {
        super(posX, posY, ImgId.CHEST_CLOSE);
        this.itemService = itemService;
        Random rnd = new Random();
        itemType = ItemType.values()[rnd.nextInt(ItemType.values().length)];
    }

    @Override
    public boolean canInteractWith(GameUnit unit) {
        if (unit == null) {
            return false;
        }

        double unitCenterX = unit.getPosX() + unit.getWidth() / 2.0;
        double unitCenterY = unit.getPosY() + unit.getHeight() / 2.0;

        double dx = unitCenterX - getCenterX();
        double dy = unitCenterY - getCenterY();

        double distance = Math.sqrt(dx * dx + dy * dy);

        return distance <= INTERACTION_DISTANCE;
    }

    @Override
    public InteractionResult onInteraction(GameUnit unit) {
        if (!canInteractWith(unit)) {
            return InteractionResult.TOO_FAR;
        } else if (unit.hasItem(itemType)) {
            imgId = ImgId.CHEST_OPEN;
            return InteractionResult.ALREADY_OWNED;
        }
        itemService.tryObtainItem(unit, new Item(itemType, 0));
        imgId = ImgId.CHEST_OPEN;
        return InteractionResult.SUCCESS;
    }
}
