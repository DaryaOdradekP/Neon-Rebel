package cz.cvut.fel.pjv.impl.unit.ability.Skills;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;

public class DoubleHold implements Skill {
    private final int CD;
    public int CDTimer = 0;
    private final int cPointsNeed = 2;
    private int duration = 180;
    private final int initDuration;
    private final GameUnit user;
    public DoubleHold(GameUnit user, int cd, int initDuration) {
        this.user = user;
        CD = cd;
        this.initDuration = initDuration;
    }

    @Override
    public void executeSkill() {
        if (CDTimer > 0 || user.getConcentrationPoints() < cPointsNeed) return;
        CDTimer = CD;
        duration = initDuration;

        user.setConcentrationPoints(user.getConcentrationPoints() - cPointsNeed);
        user.setDoubleHold(true);
    }

    @Override
    public void updateCD() {
        if (CDTimer > 0) this.CDTimer--;
        if (duration > 0) this.duration--;
        else {
            user.setDoubleHold(false);
        }
    }

    @Override
    public int getSkillTargetId() {
        return this.user.getId();
    }

    public int getCD() {
        return CD;
    }

    public int getInitDuration() {
        return initDuration;
    }
}
