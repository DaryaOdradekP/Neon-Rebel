package cz.cvut.fel.pjv.impl.items;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.Interactables.InteractionResult;
import cz.cvut.fel.pjv.impl.Interactables.IntractableGameItem;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ItemPickup extends IntractableGameItem {

    private static final double INTERACTION_DISTANCE = 50.0;

    private final Item item;
    private final ItemService itemService;
    private boolean collected;

    private static Logger log = LoggerFactory.getLogger(ItemPickup.class);

    public ItemPickup(double posX, double posY, ImgId imgId, Item item, ItemService itemService) {
        super(posX, posY, imgId);
        this.item = item;
        this.itemService = itemService;
        this.collected = false;
    }

    public Item getItem() {
        return item;
    }

    public boolean isCollected() {
        return collected;
    }

    public void setCollected(boolean collected) {
        this.collected = collected;
    }

    @Override
    public boolean canInteractWith(GameUnit gameUnit) {
        if (gameUnit == null) {
            return false;
        }

        double unitCenterX = gameUnit.getPosX() + gameUnit.getWidth() / 2.0;
        double unitCenterY = gameUnit.getPosY() + gameUnit.getHeight() / 2.0;

        double dx = unitCenterX - getCenterX();
        double dy = unitCenterY - getCenterY();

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

        log.info("Item picked up {}", item.getCodeName());
        collected = true;
        return InteractionResult.SUCCESS;
    }
}
