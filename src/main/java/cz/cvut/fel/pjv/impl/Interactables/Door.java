package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

public class Door extends IntractableGameItem {

    private static final double INTERACTION_DISTANCE = 80.0;
    private static final double DOOR_SIZE = 64.0;

    private final char name;

    public Door(double posX, double posY, char name) {
        super(posX, posY, ImgId.DOOR);
        this.name = name;
    }

    @Override
    public boolean canInteractWith(GameUnit gameUnit) {
        if (gameUnit == null) {
            return false;
        }

        double unitCenterX = gameUnit.getPosX() + gameUnit.getWidth() / 2.0;
        double unitCenterY = gameUnit.getPosY() + gameUnit.getHeight() / 2.0;

        double doorCenterX = posX + DOOR_SIZE / 2.0;
        double doorCenterY = posY + DOOR_SIZE / 2.0;

        double dx = unitCenterX - doorCenterX;
        double dy = unitCenterY - doorCenterY;

        double distance = Math.sqrt(dx * dx + dy * dy);

        return distance <= INTERACTION_DISTANCE;
    }

    @Override
    public InteractionResult onInteraction(GameUnit gameUnit) {
        if (!canInteractWith(gameUnit)) {
            return InteractionResult.TOO_FAR;
        }

        return InteractionResult.SUCCESS;
    }

    public char getName() {
        return name;
    }
}
