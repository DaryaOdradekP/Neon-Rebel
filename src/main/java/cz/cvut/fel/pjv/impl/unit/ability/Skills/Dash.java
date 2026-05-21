package cz.cvut.fel.pjv.impl.unit.ability.Skills;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Dash skill that quickly moves the user in the current facing direction.
 * <p>
 * The skill consumes concentration points and can be used only when its
 * cooldown timer is zero.
 */
public class Dash implements Skill {
    private static final Logger log = LoggerFactory.getLogger(Dash.class);

    private static final int CONCENTRATION_POINTS_COST = 2;

    private final int dashDistance;
    private final int CD;
    public int CDTimer = 0;
    private final GameUnit user;

    /**
     * Creates a dash skill.
     *
     * @param user unit that uses the skill
     * @param dashDistance distance moved by the dash
     * @param cd skill cooldown
     */
    public Dash(GameUnit user, int dashDistance, int cd) {
        this.user = user;
        this.dashDistance = dashDistance;
        this.CD = cd;
    }

    /**
     * Executes the dash if the skill is not on cooldown and the user has
     * enough concentration points.
     */
    @Override
    public void executeSkill() {
        if (CDTimer > 0 || user.getConcentrationPoints() < CONCENTRATION_POINTS_COST) {
            log.debug("CPoints: {}. CD: {}", user.getConcentrationPoints(), CDTimer);
            return;
        }

        CDTimer = CD;
        user.setConcentrationPoints(user.getConcentrationPoints() - CONCENTRATION_POINTS_COST);

        double xIncrement = dashDistance * Math.cos(user.getDirection());
        double yIncrement = dashDistance * Math.sin(user.getDirection());

        user.incrementX(xIncrement);
        user.incrementY(yIncrement);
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
     * Updates the dash cooldown timer.
     */
    @Override
    public void updateCD() {
        if (CDTimer > 0) {
            CDTimer--;
        }
    }

    /**
     * Returns dash distance.
     *
     * @return dash distance
     */
    public int getDashDistance() {
        return dashDistance;
    }

    /**
     * Returns dash cooldown.
     *
     * @return skill cooldown
     */
    @Override
    public int getCD() {
        return CD;
    }

    /**
     * Returns dash cooldown.
     *
     * @return skill Current cooldown
     */
    @Override
    public int getCDTImer() {
        return CDTimer;
    }
}
