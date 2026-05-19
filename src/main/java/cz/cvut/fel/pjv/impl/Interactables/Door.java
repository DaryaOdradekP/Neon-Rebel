package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.GraphicsModel.Graphics.ImgId;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

/**
 * Basic door interactable used for moving between rooms.
 * <p>
 * A door can be used when a unit is close enough to its center.
 * The door stores the target room name that is later used by the model
 * to initialize the next room.
 */
public class Door extends IntractableGameItem {

    protected static final double INTERACTION_DISTANCE = 80.0;

    private final char name;

    /**
     * Creates a door at the given position.
     *
     * @param posX door x position
     * @param posY door y position
     * @param name target room name connected with this door
     */
    public Door(double posX, double posY, char name) {
        super(posX, posY, ImgId.DOOR);
        this.name = name;
    }

    /**
     * Checks whether the given unit is close enough to interact with the door.
     *
     * @param gameUnit unit checked for interaction
     * @return {@code true} if the unit is close enough to the door
     */
    @Override
    public boolean canInteractWith(GameUnit gameUnit) {
        return isUnitInRange(gameUnit, INTERACTION_DISTANCE);
    }

    /**
     * Interacts with the door if the unit is close enough.
     *
     * @param gameUnit unit interacting with the door
     * @return {@link InteractionResult#SUCCESS} if interaction is possible,
     *         otherwise {@link InteractionResult#TOO_FAR}
     */
    @Override
    public InteractionResult onInteraction(GameUnit gameUnit) {
        if (!canInteractWith(gameUnit)) {
            return InteractionResult.TOO_FAR;
        }

        return InteractionResult.SUCCESS;
    }

    /**
     * Returns the target room name connected with this door.
     *
     * @return target room name
     */
    public char getName() {
        return name;
    }
}
