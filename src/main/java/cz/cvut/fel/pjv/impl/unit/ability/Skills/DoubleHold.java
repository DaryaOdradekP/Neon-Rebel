package cz.cvut.fel.pjv.impl.unit.ability.Skills;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;
import cz.cvut.fel.pjv.impl.unit.units.Detective;

public class DoubleHold implements Skill {
    private final int CD;
    public int CDTimer = 0;
    private final int cPointsNeed = 2;
    private int duration = 180;
    public DoubleHold(int cd) {
        CD = cd;
    }

    @Override
    public void executeSkill(GameUnit unit) {
        if (CDTimer > 0 || unit.getConcentrationPoints() >= cPointsNeed) return;
        else CDTimer = CD;
        unit.setConcentrationPoints(unit.getConcentrationPoints() - cPointsNeed);

        unit.setDoubleHold(true);
    }

    @Override
    public void updateCD() {
        if (CDTimer > 0) this.CDTimer--;
        if (duration > 0) this.duration--;
        // else set doubleHold to false
    }
}
