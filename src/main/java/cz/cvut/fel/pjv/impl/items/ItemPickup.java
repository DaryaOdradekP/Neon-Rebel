package cz.cvut.fel.pjv.impl.items;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.Interactables.InteractionResult;
import cz.cvut.fel.pjv.impl.Interactables.IntractableGameItem;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

public class ItemPickup extends IntractableGameItem {

    private static final double INTERACTION_DISTANCE = 50.0;

    private final Item item;
    private final ItemService itemService;
    private boolean collected;

    public ItemPickup(double posX, double posY, ImgId imgId, Item item) {
        super(posX, posY, imgId);
        this.item = item;
        this.itemService = new ItemService();
        this.collected = false;
    }

    public Item getItem() {
        return item;
    }

    public boolean isCollected() {
        return collected;
    }

    @Override
    public boolean canInteractWith(GameUnit gameUnit) {
        if (gameUnit == null || collected) {
            return false;
        }

        double unitX = gameUnit.getPosX();
        double unitY = gameUnit.getPosY();

        double centerX = this.posX + getWidth() / 2.0;
        double centerY = this.posY + getHeight() / 2.0;

        double dx = unitX - centerX;
        double dy = unitY - centerY;

        double distance = Math.sqrt(dx * dx + dy * dy);
        return distance <= INTERACTION_DISTANCE;
    }

    @Override
    public InteractionResult onInteraction(GameUnit gameUnit) {
        if (gameUnit == null) {
            return InteractionResult.CANNOT_INTERACT;
        }

        if (collected) {
            return InteractionResult.CANNOT_INTERACT;
        }

        if (!canInteractWith(gameUnit)) {
            return InteractionResult.TOO_FAR;
        }

        if (!itemService.canObtainItem(gameUnit, item)) {
            return InteractionResult.ALREADY_OWNED;
        }

        boolean success = itemService.tryObtainItem(gameUnit, item);
        if (!success) {
            return InteractionResult.CANNOT_INTERACT;
        }

        collected = true;
        return InteractionResult.SUCCESS;
    }
}
