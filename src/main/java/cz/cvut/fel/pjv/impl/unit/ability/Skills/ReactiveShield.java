package cz.cvut.fel.pjv.impl.unit.ability.Skills;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;

public class ReactiveShield implements Skill {
    private final int CD;
    public int CDTimer = 0;

    public ReactiveShield(int cd) {
        CD = cd;
    }

    @Override
    public void executeSkill(GameUnit unit) {
        //somehow make this work
    }

    @Override
    public void updateCD() {
        if (CDTimer > 0) this.CDTimer--;
    }
}
