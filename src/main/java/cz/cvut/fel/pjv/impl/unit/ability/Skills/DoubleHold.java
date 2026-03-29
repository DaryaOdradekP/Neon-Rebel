package cz.cvut.fel.pjv.impl.unit.ability.Skills;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;

public class DoubleHold implements Skill {
    private final int CD;
    public int CDTimer = 0;

    public DoubleHold(int cd) {
        CD = cd;
    }

    @Override
    public void executeSkill(GameUnit unit) {
        // Somehow make doublehold
    }

    @Override
    public void updateCD() {
        if (CDTimer > 0) this.CDTimer--;
    }
}
