package cz.cvut.fel.pjv.impl.unit.ability.Skills;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;
import cz.cvut.fel.pjv.impl.unit.ability.TargetSkill;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Heal skill that restores health to a target unit.
 * <p>
 * In local execution, the target is selected as the unit closest to the cursor.
 * The skill consumes concentration points and can be used only when its
 * cooldown timer is zero.
 */
public class Heal implements Skill, TargetSkill {
    private static final Logger log = LoggerFactory.getLogger(Heal.class);
    private static final int CONCENTRATION_POINTS_COST = 2;

    private final int healPower;
    private final int CD;
    public int CDTimer = 0;

    private final GameUnit user;
    private final UnitManager unitManager;

    /**
     * Creates a heal skill.
     *
     * @param user unit that uses the skill
     * @param healPower amount of health restored by the skill
     * @param cd skill cooldown
     * @param unitManager manager used to find the target closest to the cursor
     */
    public Heal(GameUnit user, int healPower, int cd, UnitManager unitManager) {
        this.user = user;
        this.healPower = healPower;
        this.CD = cd;
        this.unitManager = unitManager;
    }

    /**
     * Executes the heal skill on the unit closest to the cursor.
     */
    @Override
    public void executeSkill() {
        if (CDTimer > 0 || user.getConcentrationPoints() < CONCENTRATION_POINTS_COST) {
            log.debug("CPoints: {}. CD: {}", user.getConcentrationPoints(), CDTimer);
            return;
        }

        GameUnit target = unitManager.closestToCursor();
        if (target == null) {
            return;
        }

        CDTimer = CD;
        user.setConcentrationPoints(user.getConcentrationPoints() - CONCENTRATION_POINTS_COST);

        target.heal(healPower);
        log.debug("Target ID {}", target.getId());
    }

    /**
     * Executes the heal skill on a specific target unit.
     *
     * @param unit target unit to heal
     */
    @Override
    public void executeSkill(GameUnit unit) {
        if (CDTimer > 0 || unit.getConcentrationPoints() < CONCENTRATION_POINTS_COST) {
            return;
        }

        CDTimer = CD;
        unit.heal(healPower);
    }

    /**
     * Returns the id of the current heal target.
     *
     * @return id of the unit closest to the cursor
     */
    @Override
    public int getSkillTargetId() {
        return unitManager.closestToCursor().getId();
    }

    /**
     * Updates the heal cooldown timer.
     */
    @Override
    public void updateCD() {
        if (CDTimer > 0) {
            CDTimer--;
        }
    }

    /**
     * Returns heal power.
     *
     * @return amount of restored health
     */
    public int getHealPower() {
        return healPower;
    }

    /**
     * Returns heal cooldown.
     *
     * @return skill cooldown
     */
    public int getCD() {
        return CD;
    }

    /**
     * Returns skill cooldown.
     *
     * @return skill Current cooldown
     */
    @Override
    public int getCDTImer() {
        return CDTimer;
    }
}
