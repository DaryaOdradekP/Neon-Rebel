package cz.cvut.fel.pjv.impl.scrap.attacks;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;

public class GunShot {
    private final int damage = 7, width = 2, reach = 10;


    public int getDamage() {
        return damage;
    }


    public int getWidth() {
        return width;
    }


    public int getReach() {
        return reach;
    }


    public void onAttack(GameUnit unit) {

    }
}
