package cz.cvut.fel.pjv.impl.unit.ability.Skills;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;

public class DoubleHold implements Skill {
    private final int CD;
    public int CDTimer = 0;
    private final int cPointsNeed = 2;
    private int duration = 180;
    private final GameUnit unit;
    public DoubleHold(GameUnit user, int cd) {
        this.unit = user;
        CD = cd;
    }

    @Override
    public void executeSkill() {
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
