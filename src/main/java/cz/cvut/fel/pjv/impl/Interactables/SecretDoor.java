package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SecretDoor extends Door {
    private static final Logger log = LoggerFactory.getLogger(SecretDoor.class);

    public SecretDoor(double posX, double posY, char name) {
        super(posX, posY, name);
    }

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

    @Override
    public boolean canInteractWith(GameUnit gameUnit) {
        return isPlayerInRange(gameUnit) && gameUnit.hasItem(ItemType.SECRET_KEY);
    }

    @Override
    public InteractionResult onInteraction(GameUnit gameUnit) {
        if (!isPlayerInRange(gameUnit)) {
            return InteractionResult.TOO_FAR;
        }

        if (!gameUnit.hasItem(ItemType.SECRET_KEY)) {
            return InteractionResult.NO_ITEMS;
        }

        log.info("Unit has the secret key");
        return InteractionResult.SUCCESS;
    }
}
