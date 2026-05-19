package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.GraphicsModel.Graphics.ImgId;
import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.utils.Constants;

/**
 * Base class for game items that can be interacted with.
 * <p>
 * This class provides common size and center-position logic for interactable
 * objects such as doors, traders, item pickups and energy drink machines.
 */
public abstract class IntractableGameItem extends GameItem implements Interactable {

    /**
     * Creates an interactable game item at the given position.
     *
     * @param posX item x position
     * @param posY item y position
     * @param imgId image id used for rendering this item
     */
    public IntractableGameItem(double posX, double posY, ImgId imgId) {
        super(posX, posY, imgId);
    }

    /**
     * Returns the default interactable object width.
     *
     * @return object width
     */
    public double getWidth() {
        return Constants.OBJECT_SIZE;
    }

    /**
     * Returns the default interactable object height.
     *
     * @return object height
     */
    public double getHeight() {
        return Constants.OBJECT_SIZE;
    }

    /**
     * Returns the x coordinate of the item center.
     *
     * @return center x coordinate
     */
    public double getCenterX() {
        return posX + getWidth() / 2.0;
    }

    /**
     * Returns the y coordinate of the item center.
     *
     * @return center y coordinate
     */
    public double getCenterY() {
        return posY + getHeight() / 2.0;
    }

    /**
     * Checks whether the given unit can interact with this item.
     *
     * @param unit unit trying to interact
     * @return {@code true} if interaction is possible
     */
    @Override
    public abstract boolean canInteractWith(GameUnit unit);

    /**
     * Performs interaction with this item.
     *
     * @param unit unit interacting with this item
     * @return result of the interaction
     */
    @Override
    public abstract InteractionResult onInteraction(GameUnit unit);

    /**
     * Checks if the center of a given game unit is within a specified distance
     * from the center of this object.
     *
     * @param unit The game unit to check. Can be null.
     * @param Distance The maximum distance (radius) to check against.
     * @return {@code true} if the unit is within the specified distance,
     *         {@code false} otherwise or if the unit is null.
     */
    protected boolean isUnitInRange(GameUnit unit, double Distance) {
        if (unit == null) {
            return false;
        }

        double unitCenterX = unit.getPosX() + unit.getWidth() / 2.0;
        double unitCenterY = unit.getPosY() + unit.getHeight() / 2.0;

        double dx = unitCenterX - getCenterX();
        double dy = unitCenterY - getCenterY();

        double distance = Math.sqrt(dx * dx + dy * dy);

        return distance <= Distance;
    }
}
