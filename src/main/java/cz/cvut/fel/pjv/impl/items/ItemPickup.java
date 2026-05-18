package cz.cvut.fel.pjv.impl.items;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.Interactables.InteractionResult;
import cz.cvut.fel.pjv.impl.Interactables.IntractableGameItem;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Interactable item lying in the room.
 * <p>
 * A player can pick up this item when close enough. After a successful pickup,
 * the item is marked as collected and should no longer be rendered or collected again.
 */
public class ItemPickup extends IntractableGameItem {

    private static final Logger log = LoggerFactory.getLogger(ItemPickup.class);

    private static final double INTERACTION_DISTANCE = 50.0;

    private final Item item;
    private final ItemService itemService;
    private boolean collected;

    /**
     * Creates an item pickup at the given position.
     *
     * @param posX item x position
     * @param posY item y position
     * @param imgId image id used for rendering the item
     * @param item item stored in this pickup
     * @param itemService service used to validate and obtain the item
     */
    public ItemPickup(double posX, double posY, ImgId imgId, Item item, ItemService itemService) {
        super(posX, posY, imgId);
        this.item = item;
        this.itemService = itemService;
        this.collected = false;
    }

    /**
     * Returns the item stored in this pickup.
     *
     * @return pickup item
     */
    public Item getItem() {
        return item;
    }

    /**
     * Returns whether this pickup has already been collected.
     *
     * @return {@code true} if the item was collected
     */
    public boolean isCollected() {
        return collected;
    }

    /**
     * Sets whether this pickup is collected.
     *
     * @param collected new collected state
     */
    public void setCollected(boolean collected) {
        this.collected = collected;
    }

    /**
     * Checks whether the given unit is close enough to pick up the item.
     *
     * @param gameUnit unit checked for interaction
     * @return {@code true} if the unit is close enough
     */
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

    /**
     * Tries to collect the item.
     * <p>
     * The pickup succeeds only if the unit is close enough, the item has not
     * already been collected and the item service allows this unit to obtain it.
     *
     * @param gameUnit unit trying to collect the item
     * @return result of the pickup interaction
     */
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
