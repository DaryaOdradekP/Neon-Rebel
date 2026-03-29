package cz.cvut.fel.pjv.impl.unit.ability;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class   Attack {
    private final int damage, reach, width, CD;


    public Attack(int damage, int reach, int width, int cd) {
        this.damage = damage;
        this.reach = reach;
        this.width = width;
        CD = cd;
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
        System.out.println("launch");
        GameUnit[] unitsHurt = LevelUnitPositions.unitsOnAttackLine(unit);
        for (GameUnit gameUnit : unitsHurt) {
            if (gameUnit.isAlly() != unit.isAlly()) {
                gameUnit.incrementHealthBy(damage);
                gameUnit.onHit();
            }
        }
        if (unitsHurt.length != 0) System.out.println("hit!");
//        LevelUnitPositions.updateUnitStatus();
    }

    public int getCD() {
        return CD;
    }
}
