package cz.cvut.fel.pjv.impl.unit.ability.Skills;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;

/**
 * Skill that temporarily enables the Double Hold effect for the user.
 * <p>
 * The skill consumes concentration points, starts its cooldown and keeps
 * the Double Hold effect active for a limited duration.
 */
public class DoubleHold implements Skill {
    private static final int CONCENTRATION_POINTS_COST = 2;

    private final int CD;
    public int CDTimer = 0;

    private int duration = 180;
    private final int initDuration;
    private final GameUnit user;

    /**
     * Creates a Double Hold skill.
     *
     * @param user unit that uses the skill
     * @param cd skill cooldown
     * @param initDuration initial duration of the Double Hold effect
     */
    public DoubleHold(GameUnit user, int cd, int initDuration) {
        this.user = user;
        this.CD = cd;
        this.initDuration = initDuration;
    }

    /**
     * Executes the skill if it is not on cooldown and the user has enough
     * concentration points.
     */
    @Override
    public void executeSkill() {
        if (CDTimer > 0 || user.getConcentrationPoints() < CONCENTRATION_POINTS_COST) {
            return;
        }

        CDTimer = CD;
        duration = initDuration;

        user.setConcentrationPoints(user.getConcentrationPoints() - CONCENTRATION_POINTS_COST);
        user.setDoubleHold(true);
    }

    /**
     * Updates cooldown and active effect duration.
     * <p>
     * When the duration ends, the Double Hold effect is disabled.
     */
    @Override
    public void updateCD() {
        if (CDTimer > 0) {
            CDTimer--;
        }

        if (duration > 0) {
            duration--;
        } else {
            user.setDoubleHold(false);
        }
    }

    /**
     * Returns the id of the skill user.
     *
     * @return user id
     */
    @Override
    public int getSkillTargetId() {
        return user.getId();
    }

    /**
     * Returns skill cooldown.
     *
     * @return skill cooldown
     */
    @Override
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

    /**
     * Returns initial effect duration.
     *
     * @return initial duration
     */
    public int getInitDuration() {
        return initDuration;
    }
}
