package cz.cvut.fel.pjv.impl.unit.ability.Skills;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;
import cz.cvut.fel.pjv.impl.unit.ability.TargetSkill;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;

public class ReactiveShield implements Skill, TargetSkill {
    private final int CD;
    public int CDTimer = 0;
    private final int durationInit;
    private int duration;
    private final GameUnit user;
    private final int cPointsNeed = 2;
    private GameUnit target;
    private final UnitManager unitManager;

    public ReactiveShield(int cd, int durationInit, GameUnit user, UnitManager unitManager) {
        CD = cd;
        this.durationInit = durationInit;
        this.user = user;
        this.unitManager = unitManager;
    }

    @Override
    public void executeSkill() {
        if (CDTimer > 0 || user.getConcentrationPoints() >= cPointsNeed) return;
        CDTimer = CD;
        duration = durationInit;

        target = unitManager.closestToCursor();
        target.setReactiveShield(true);
    }

    @Override
    public void executeSkill(GameUnit unit) {
        if (CDTimer > 0 || user.getConcentrationPoints() >= cPointsNeed) return;
        CDTimer = CD;
        duration = durationInit;
        unit.setReactiveShield(true);
    }

    @Override
    public int getSkillTargetId() {
        return unitManager.closestToCursor().getId();
    }

    @Override
    public void updateCD() {
        if (CDTimer > 0) this.CDTimer--;
        if (this.duration > 0) this.duration--;
        else {
            target.setReactiveShield(false);
        }
    }

    public int getCD() {
        return CD;
    }

    public int getDurationInit() {
        return durationInit;
    }
}
