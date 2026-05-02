package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

public abstract class IntractableGameItem extends GameItem implements Interactable{
    // BridgeClass
    public IntractableGameItem(double posX, double posY, ImgId imgId) {
        super(posX, posY, imgId);
    }

    @Override
    public abstract boolean canInteractWith(GameUnit unit);

    @Override
    public abstract InteractionResult onInteraction(GameUnit unit);

}
