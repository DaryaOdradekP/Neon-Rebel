package cz.cvut.fel.pjv.impl.unit.ability.Skills;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.ChainLighting;
import cz.cvut.fel.pjv.impl.unit.ability.FireBall;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;
import cz.cvut.fel.pjv.impl.unit.ability.TargetSkill;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Reactive Shield skill that gives a selected ally a temporary counterattack shield.
 * <p>
 * The skill selects an allied target closest to the cursor, enables reactive shield
 * on that target and creates a copy of the user's current attack for counterattacks.
 */
public class ReactiveShield implements Skill, TargetSkill {
    private static final Logger log = LoggerFactory.getLogger(ReactiveShield.class);
    private static final int CONCENTRATION_POINTS_COST = 2;

    private final int CD;
    public int CDTimer = 0;

    private final int durationInit;
    private int duration;
    private final GameUnit user;
    private GameUnit target = null;
    private final UnitManager unitManager;

    /**
     * Creates a Reactive Shield skill.
     *
     * @param cd skill cooldown
     * @param durationInit initial shield duration
     * @param user unit that uses the skill
     * @param unitManager manager used to select the shield target
     */
    public ReactiveShield(int cd, int durationInit, GameUnit user, UnitManager unitManager) {
        this.CD = cd;
        this.durationInit = durationInit;
        this.user = user;
        this.unitManager = unitManager;
    }

    /**
     * Executes the skill on an allied unit closest to the cursor.
     */
    @Override
    public void executeSkill() {
        if (CDTimer > 0 || user.getConcentrationPoints() < CONCENTRATION_POINTS_COST) {
            log.debug("CPoints: {}. CD: {}", user.getConcentrationPoints(), CDTimer);
            return;
        }

        GameUnit selectedTarget = unitManager.closestToCursor(user.isAlly());
        if (selectedTarget == null) {
            return;
        }

        CDTimer = CD;
        duration = durationInit;

        user.setConcentrationPoints(user.getConcentrationPoints() - CONCENTRATION_POINTS_COST);

        target = selectedTarget;
        target.setReactiveShield(true);
        target.setReactiveShieldAttack(createReactiveShieldAttack(target));
    }

    /**
     * Executes the skill on a specific target unit.
     *
     * @param unit target unit that receives the reactive shield
     */
    @Override
    public void executeSkill(GameUnit unit) {
        if (unit == null) {
            return;
        }

        if (CDTimer > 0 || user.getConcentrationPoints() < CONCENTRATION_POINTS_COST) {
            return;
        }

        CDTimer = CD;
        duration = durationInit;

        user.setConcentrationPoints(user.getConcentrationPoints() - CONCENTRATION_POINTS_COST);

        target = unit;
        target.setReactiveShield(true);
        target.setReactiveShieldAttack(createReactiveShieldAttack(target));
    }

    /**
     * Returns the id of the current shield target.
     *
     * @return target id, or {@code -1} if no target is available
     */
    @Override
    public int getSkillTargetId() {
        GameUnit selectedTarget = unitManager.closestToCursor(user.isAlly());

        if (selectedTarget == null) {
            return -1;
        }

        return selectedTarget.getId();
    }

    /**
     * Updates cooldown and active shield duration.
     * <p>
     * When the duration ends, the shield is removed from the target.
     */
    @Override
    public void updateCD() {
        if (CDTimer > 0) {
            CDTimer--;
        }

        if (duration > 0) {
            duration--;
        } else if (target != null) {
            target.setReactiveShield(false);
            target.setReactiveShieldAttack(null);
        }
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
     * Returns initial shield duration.
     *
     * @return initial duration
     */
    public int getDurationInit() {
        return durationInit;
    }

    private Attack createReactiveShieldAttack(GameUnit target) {
        Attack attack = user.getAttack();

        if (attack instanceof FireBall fireBall) {
            return new FireBall(
                    target,
                    fireBall.getDamage(),
                    fireBall.getWidth(),
                    fireBall.getCD(),
                    fireBall.getRadius(),
                    fireBall.getRadiusDamage(),
                    unitManager
            );
        }

        if (attack instanceof ChainLighting chainLighting) {
            return new ChainLighting(
                    target,
                    chainLighting.getDamage(),
                    chainLighting.getWidth(),
                    chainLighting.getRepeats(),
                    chainLighting.getCD(),
                    unitManager
            );
        }

        if (attack != null) {
            return new Attack(
                    target,
                    attack.getDamage(),
                    attack.getWidth(),
                    attack.getCD(),
                    unitManager
            );
        }

        return null;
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
