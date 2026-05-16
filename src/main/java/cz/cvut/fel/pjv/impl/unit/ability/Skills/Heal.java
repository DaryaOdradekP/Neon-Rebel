package cz.cvut.fel.pjv.impl.unit.ability.Skills;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;
import cz.cvut.fel.pjv.impl.unit.ability.TargetSkill;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;

public class Heal implements Skill, TargetSkill {
    private final int healPower;
    private final int CD;
    public int CDTimer = 0;
    private final GameUnit unit;
    private final int cPointsNeed = 2;
    private final UnitManager unitManager;

    public Heal(GameUnit user, int healPower, int cd, UnitManager unitManager) {
        this.unit = user;
        this.healPower = healPower;
        this.CD = cd;
        this.unitManager = unitManager;
    }

    @Override
    public void executeSkill() {
        if (CDTimer > 0 || unit.getConcentrationPoints() >= cPointsNeed) return;
        CDTimer = CD;

        unitManager.closestToCursor().heal(healPower);
    }

    @Override
    public void executeSkill(GameUnit unit) {
        if (CDTimer > 0 || unit.getConcentrationPoints() >= cPointsNeed) return;
        CDTimer = CD;
        unit.heal(healPower);
    }

    @Override
    public int getSkillTargetId() {
        return unitManager.closestToCursor().getId();
    }

    @Override
    public void updateCD() {
        if (CDTimer > 0) this.CDTimer--;
    }

    public int getHealPower() {
        return healPower;
    }

    public int getCD() {
        return CD;
    }
}
