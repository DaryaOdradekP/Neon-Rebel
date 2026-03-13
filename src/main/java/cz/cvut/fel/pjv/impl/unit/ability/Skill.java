package cz.cvut.fel.pjv.impl.unit.ability;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class Skill {
    private final int length, width;

    public Skill(int length, int width) {
        this.length = length;
        this.width = width;
    }


    public void attack(GameUnit unit) {
        LevelUnitPositions.idxOnAttackLine(unit);
    }
}
