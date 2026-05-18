package cz.cvut.fel.pjv.impl.unit.ability;

import cz.cvut.fel.pjv.impl.items.ItemEffectManager;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.States;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;

/**
 * Fireball attack that damages the first target on the attack line
 * and also deals area damage around that target.
 * <p>
 * The direct hit uses normal attack damage and item effects. The area damage
 * is applied separately to nearby enemy units.
 */
public class FireBall extends Attack {
    private final int radius;
    private final int radiusDamage;

    /**
     * Creates a fireball attack from explicit parameters.
     *
     * @param user unit that performs the attack
     * @param damage direct hit damage
     * @param width attack line width
     * @param cd attack cooldown
     * @param radius area damage radius
     * @param radiusDamage damage dealt to units inside the area
     * @param unitManager manager used to find hit units
     */
    public FireBall(GameUnit user,
                    int damage,
                    int width,
                    int cd,
                    int radius,
                    int radiusDamage,
                    UnitManager unitManager) {
        super(user, damage, width, cd, unitManager);
        this.radius = radius;
        this.radiusDamage = radiusDamage;
    }

    /**
     * Creates a fireball attack from explicit parameters and a custom item effect manager.
     *
     * @param user unit that performs the attack
     * @param damage direct hit damage
     * @param width attack line width
     * @param cd attack cooldown
     * @param radius area damage radius
     * @param radiusDamage damage dealt to units inside the area
     * @param unitManager manager used to find hit units
     * @param itemEffectManager manager used to apply item effects
     */
    public FireBall(GameUnit user,
                    int damage,
                    int width,
                    int cd,
                    int radius,
                    int radiusDamage,
                    UnitManager unitManager,
                    ItemEffectManager itemEffectManager) {
        super(user, damage, width, cd, unitManager, itemEffectManager);
        this.radius = radius;
        this.radiusDamage = radiusDamage;
    }

    /**
     * Creates a fireball attack from predefined attack data.
     *
     * @param user unit that performs the attack
     * @param attackData predefined attack parameters
     * @param unitManager manager used to find hit units
     */
    public FireBall(GameUnit user, Attacks attackData, UnitManager unitManager) {
        super(user, attackData.getDamage(), attackData.getWidth(), attackData.getCd(), unitManager);
        this.radius = attackData.getOption1();
        this.radiusDamage = attackData.getOption2();
    }

    /**
     * Creates a fireball attack from predefined attack data and a custom item effect manager.
     *
     * @param user unit that performs the attack
     * @param attackData predefined attack parameters
     * @param unitManager manager used to find hit units
     * @param itemEffectManager manager used to apply item effects
     */
    public FireBall(GameUnit user,
                    Attacks attackData,
                    UnitManager unitManager,
                    ItemEffectManager itemEffectManager) {
        super(user, attackData.getDamage(), attackData.getWidth(), attackData.getCd(), unitManager, itemEffectManager);
        this.radius = attackData.getOption1();
        this.radiusDamage = attackData.getOption2();
    }

    /**
     * Returns area damage radius.
     *
     * @return fireball area radius
     */
    public int getRadius() {
        return radius;
    }

    /**
     * Returns area damage amount.
     *
     * @return area damage
     */
    public int getRadiusDamage() {
        return radiusDamage;
    }

    /**
     * Executes the fireball attack if it is not on cooldown.
     * <p>
     * The closest unit hit by the attack line becomes the explosion center.
     * Nearby enemies receive area damage, and the main target receives direct
     * damage with item effects.
     */
    @Override
    public void onAttack() {
        if (CDTimer > 0) {
            return;
        }

        CDTimer = CD;
        user.state.setState(States.SHOOTING);

        GameUnit[] unitsHurt = unitManager.unitsOnAttackLine(user);
        GameUnit hurtUnit = unitManager.findClosestToFromList(user, unitsHurt);

        if (hurtUnit == null) {
            return;
        }

        GameUnit[] unitsHitByBlast = unitManager.findUnitsInRadius(
                hurtUnit.getPosX(),
                hurtUnit.getPosY(),
                radius
        );

        for (GameUnit unit : unitsHitByBlast) {
            if (unit == hurtUnit) {
                continue;
            }

            if (unit.isAlly() == user.isAlly()) {
                continue;
            }

            unit.incrementHealthBy(radiusDamage, user);
            unit.onHit();
        }

        if (hurtUnit.isAlly() != user.isAlly()) {
            int finalDamage = getFinalDamage();

            hurtUnit.incrementHealthBy(finalDamage, user);
            hurtUnit.onHit();

            itemEffectManager.applyFragmentationEffect(user, hurtUnit, finalDamage);
            itemEffectManager.applyOnHitEffects(user, hurtUnit, finalDamage);
            itemEffectManager.applyQuantumOverloadBonus(user);

            user.incrementAttackCounter();
        }
    }
}
