package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Special door that can be opened only with a secret key.
 * <p>
 * Unlike a normal door, this door separates range checking from full interaction
 * checking. This allows the UI to show a hint when the player is close to the
 * secret door but does not have the required key yet.
 */
public class SecretDoor extends Door {
    private static final Logger log = LoggerFactory.getLogger(SecretDoor.class);

    /**
     * Creates a secret door at the given position.
     *
     * @param posX door x position
     * @param posY door y position
     * @param name target room name connected with this door
     */
    public SecretDoor(double posX, double posY, char name) {
        super(posX, posY, name);
    }

    /**
     * Checks only whether the player is close enough to the secret door.
     * <p>
     * This method does not check whether the player has the secret key.
     *
     * @param gameUnit unit checked for range
     * @return {@code true} if the unit is close enough to the door
     */
    public boolean isPlayerInRange(GameUnit gameUnit) {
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
     * Checks whether the player can fully interact with the secret door.
     * <p>
     * The player must be close enough and must have the secret key.
     *
     * @param gameUnit unit checked for interaction
     * @return {@code true} if the unit is in range and has the secret key
     */
    @Override
    public boolean canInteractWith(GameUnit gameUnit) {
        return isPlayerInRange(gameUnit) && gameUnit.hasItem(ItemType.SECRET_KEY);
    }

    /**
     * Interacts with the secret door.
     *
     * @param gameUnit unit interacting with the door
     * @return {@link InteractionResult#SUCCESS} if the player has the key and is close enough,
     *         {@link InteractionResult#TOO_FAR} if the player is not close enough,
     *         or {@link InteractionResult#NO_ITEMS} if the player does not have the key
     */
    @Override
    public InteractionResult onInteraction(GameUnit gameUnit) {
        if (!isPlayerInRange(gameUnit)) {
            return InteractionResult.TOO_FAR;
        }

        if (!gameUnit.hasItem(ItemType.SECRET_KEY)) {
            return InteractionResult.NO_ITEMS;
        }

        log.debug("Unit has the secret key");
        return InteractionResult.SUCCESS;
    }
}
