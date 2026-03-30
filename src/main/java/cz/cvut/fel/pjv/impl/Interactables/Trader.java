package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

public class Trader extends GameItem implements Interactable{
    public Trader(int width, int height, int posY, int posX, String imgFolder) {
        super(width, height, posY, posX, imgFolder);
    }

    @Override
    public boolean canInteractWith(GameUnit gameUnit) {
        return false;
    }

    @Override
    public boolean onInteraсtion(GameUnit gameUnit) {
        return false;
    }
}
