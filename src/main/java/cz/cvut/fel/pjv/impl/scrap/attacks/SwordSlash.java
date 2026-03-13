package cz.cvut.fel.pjv.impl.scrap.attacks;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class SwordSlash implements Attack {
    private final int damage = 5, width = 5, reach = 5;

    @Override
    public int getDamage() {
        return damage;
    }

    @Override
    public int getWidth() {
        return 5;
    }

    public int getReach() {
        return reach;
    }

    @Override
    public void onAttack(GameUnit unit) {
        GameUnit[] unitsHurt = LevelUnitPositions.unitsOnAttackLine(unit);
        for (int i = 0; i < unitsHurt.length; i++) {
            unitsHurt[i].incrementHealthBy(damage);
        }
    }
}
