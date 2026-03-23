package cz.cvut.fel.pjv.impl.unit.ability;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class   Attack {
    private final int damage, reach, width;


    public Attack(int damage, int reach, int width) {
        this.damage = damage;
        this.reach = reach;
        this.width = width;
    }

    public int getDamage() {
        return damage;
    }

    public int getReach() {
        return reach;
    }

    public int getWidth() {
        return width;
    }

    public void onAttack(GameUnit unit) {
        GameUnit[] unitsHurt = LevelUnitPositions.unitsOnAttackLine(unit);
        for (int i = 0; i < unitsHurt.length; i++) {
            unitsHurt[i].incrementHealthBy(damage);
        }
        if (unitsHurt.length != 0) System.out.println("hit!");
    }
}
