package cz.cvut.fel.pjv.impl.unit.ability.Skills;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class Heal implements Skill {
    private final int healPower;
    private final int CD;
    public int CDTimer = 0;
    private final GameUnit unit;

    public Heal(GameUnit user, int healPower, int cd) {
        unit = user;
        this.healPower = healPower;
        CD = cd;
    }

    @Override
    public void executeSkill() {
        LevelUnitPositions.closestToCursor().incrementHealthBy(-healPower);
    }

    @Override
    public void updateCD() {
        if (CDTimer > 0) this.CDTimer--;
    }
}
