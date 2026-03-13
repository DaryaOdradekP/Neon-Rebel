package cz.cvut.fel.pjv.impl.scrap.attacks;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;

public class GunShot implements Attack {
    private final int damage = 7, width = 2, reach = 10;

    @Override
    public int getDamage() {
        return damage;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getReach() {
        return reach;
    }

    @Override
    public void onAttack(GameUnit unit) {

    }
}
