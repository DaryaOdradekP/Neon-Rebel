package cz.cvut.fel.pjv.impl;

import cz.cvut.fel.pjv.impl.unit.GameUnit;

public interface Interactable {
    boolean canInteractWith(GameUnit gameUnit);
    boolean onIntercation(GameUnit gameUnit);
}
