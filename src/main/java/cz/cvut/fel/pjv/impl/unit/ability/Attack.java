package cz.cvut.fel.pjv.impl.unit.ability;

import cz.cvut.fel.pjv.impl.unit.GameUnit;

public interface  Attack {
    int getDamage();
    int getWidth();
    public int getReach();
    public void onAttack(GameUnit unit);
}
