package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

// Door is an interactable object that allows a unit to move to another room.
// For now, it only checks whether the unit is close enough to interact with it.

public class Door extends GameItem implements Interactable {

    private static final double INTERACTION_DISTANCE = 60.0;
    private final char Name;

    public Door(ImgId imgId, double posY, double posX, char name) {
        super(posX, posY, imgId);
        Name = name;
    }

    @Override
    public boolean canInteractWith(GameUnit gameUnit) {
        double unitX = gameUnit.getPosX();
        double unitY = gameUnit.getPosY();

        double doorCenterX = this.posX + getWidth() / 2.0;
        double doorCenterY = this.posY + getHeight() / 2.0;

        double dx = unitX - doorCenterX;
        double dy = unitY - doorCenterY;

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
        return Name;
    }
}
