package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

public interface Interactable {

    boolean canInteractWith(GameUnit gameUnit);
    boolean onInteraction(GameUnit gameUnit);
}
