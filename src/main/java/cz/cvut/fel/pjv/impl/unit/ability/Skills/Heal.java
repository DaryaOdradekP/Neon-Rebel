package cz.cvut.fel.pjv.impl.unit.ability.Skills;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class Heal implements Skill {
    private final int healPower;

    public Heal(int healPower) {
        this.healPower = healPower;
    }

    @Override
    public void executeSkill(GameUnit unit) {
        LevelUnitPositions.closestToCursor().incrementHealthBy(-healPower);
    }
}
