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

public class ReactiveShield implements Skill, TargetSkill {
    private static final Logger log = LoggerFactory.getLogger(ReactiveShield.class);
    private final int CD;
    public int CDTimer = 0;
    private final int durationInit;
    private int duration;
    private final GameUnit user;
    private final int cPointsNeed = 2;
    private GameUnit target = null;
    private final UnitManager unitManager;

    public ReactiveShield(int cd, int durationInit, GameUnit user, UnitManager unitManager) {
        CD = cd;
        this.durationInit = durationInit;
        this.user = user;
        this.unitManager = unitManager;
    }

    @Override
    public void executeSkill() {
        if (CDTimer > 0 || user.getConcentrationPoints() <= cPointsNeed) {
            log.info("CPoints: {}. CD: {}", user.getConcentrationPoints(), CDTimer);
            return;
        }
        CDTimer = CD;
        duration = durationInit;

        user.setConcentrationPoints(user.getConcentrationPoints() - cPointsNeed);
        target = unitManager.closestToCursor(user.isAlly());
        if (target == null) return;
        target.setReactiveShield(true);
        target.setReactiveShieldAttack(createReactiveShieldAttack(target));
    }

    @Override
    public void executeSkill(GameUnit unit) {
        if (CDTimer > 0 || user.getConcentrationPoints() <= cPointsNeed) return;
        CDTimer = CD;
        duration = durationInit;
        user.setConcentrationPoints(user.getConcentrationPoints() - cPointsNeed);

        unit.setReactiveShield(true);
        unit.setReactiveShieldAttack(createReactiveShieldAttack(unit));
    }

    public Attack createReactiveShieldAttack(GameUnit target) {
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

    @Override
    public int getSkillTargetId() {
        return unitManager.closestToCursor().getId();
    }

    @Override
    public void updateCD() {
        if (CDTimer > 0) this.CDTimer--;
        if (this.duration > 0) this.duration--;
        else if (target != null) {
            target.setReactiveShield(false);
            target.setReactiveShieldAttack(null);
        }
    }

    public int getCD() {
        return CD;
    }

    public int getDurationInit() {
        return durationInit;
    }
}
