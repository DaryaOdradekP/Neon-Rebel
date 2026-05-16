package cz.cvut.fel.pjv.impl.unit.ability.Skills;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;
import cz.cvut.fel.pjv.impl.unit.ability.TargetSkill;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Heal implements Skill, TargetSkill {
    private final int healPower;
    private final int CD;
    public int CDTimer = 0;
    private final GameUnit user;
    private final int cPointsNeed = 2;
    private final UnitManager unitManager;

    private static final Logger log = LoggerFactory.getLogger(Heal.class);

    public Heal(GameUnit user, int healPower, int cd, UnitManager unitManager) {
        this.user = user;
        this.healPower = healPower;
        this.CD = cd;
        this.unitManager = unitManager;
    }

    @Override
    public void executeSkill() {
        if (CDTimer > 0 || user.getConcentrationPoints() <= cPointsNeed) {
            log.info("CPoints: {}. CD: {}", user.getConcentrationPoints(), CDTimer);
            return;
        }
        CDTimer = CD;

        user.setConcentrationPoints(user.getConcentrationPoints() - cPointsNeed);
        unitManager.closestToCursor().heal(healPower);
        log.info("Target ID {}", unitManager.closestToCursor().getId());
    }

    @Override
    public void executeSkill(GameUnit unit) {
        if (CDTimer > 0 || unit.getConcentrationPoints() <= cPointsNeed) return;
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
