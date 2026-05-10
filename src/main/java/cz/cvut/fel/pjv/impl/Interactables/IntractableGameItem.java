package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.utils.Constants;

public abstract class IntractableGameItem extends GameItem implements Interactable {

    public IntractableGameItem(double posX, double posY, ImgId imgId) {
        super(posX, posY, imgId);
    }

    public double getWidth() {
        return Constants.OBJECT_SIZE;
    }

    public double getHeight() {
        return Constants.OBJECT_SIZE;
    }

    public double getCenterX() {
        return posX + getWidth() / 2.0;
    }

    public double getCenterY() {
        return posY + getHeight() / 2.0;
    }

    @Override
    public abstract boolean canInteractWith(GameUnit unit);

    @Override
    public abstract InteractionResult onInteraction(GameUnit unit);
}
