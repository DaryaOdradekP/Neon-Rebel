package cz.cvut.fel.pjv.impl.unit.ability;

import cz.cvut.fel.pjv.impl.items.ItemEffectManager;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.States;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;

/**
 * Represents a basic attack used by a game unit.
 * <p>
 * The attack checks cooldown, finds units in the attack area, applies damage
 * and triggers item-related on-hit effects and set bonuses.
 */
public class Attack {
    protected final int damage;
    protected final int width;
    protected final int CD;

    protected final GameUnit user;
    protected final UnitManager unitManager;
    protected final ItemEffectManager itemEffectManager;

    protected double CDTimer = 0;

    /**
     * Creates an attack from explicit attack parameters.
     *
     * @param user unit that performs the attack
     * @param damage base attack damage
     * @param width attack area width
     * @param cd attack cooldown
     * @param unitManager manager used to find units hit by the attack
     */
    public Attack(GameUnit user, int damage, int width, int cd, UnitManager unitManager) {
        this(user, damage, width, cd, unitManager, new ItemEffectManager(unitManager));
    }

    /**
     * Creates an attack from explicit attack parameters and a custom item effect manager.
     *
     * @param user unit that performs the attack
     * @param damage base attack damage
     * @param width attack area width
     * @param cd attack cooldown
     * @param unitManager manager used to find units hit by the attack
     * @param itemEffectManager manager used to apply item effects
     */
    public Attack(GameUnit user,
                  int damage,
                  int width,
                  int cd,
                  UnitManager unitManager,
                  ItemEffectManager itemEffectManager) {
        this.user = user;
        this.damage = damage;
        this.width = width;
        this.CD = cd;
        this.unitManager = unitManager;
        this.itemEffectManager = itemEffectManager;
    }

    /**
     * Creates an attack from predefined attack data.
     *
     * @param user unit that performs the attack
     * @param attackData predefined attack parameters
     * @param unitManager manager used to find units hit by the attack
     */
    public Attack(GameUnit user, Attacks attackData, UnitManager unitManager) {
        this(user, attackData, unitManager, new ItemEffectManager(unitManager));
    }

    /**
     * Creates an attack from predefined attack data and a custom item effect manager.
     *
     * @param user unit that performs the attack
     * @param attackData predefined attack parameters
     * @param unitManager manager used to find units hit by the attack
     * @param itemEffectManager manager used to apply item effects
     */
    public Attack(GameUnit user,
                  Attacks attackData,
                  UnitManager unitManager,
                  ItemEffectManager itemEffectManager) {
        this.user = user;
        this.damage = attackData.getDamage();
        this.width = attackData.getWidth();
        this.CD = attackData.getCd();
        this.unitManager = unitManager;
        this.itemEffectManager = itemEffectManager;
    }

    /**
     * Returns base attack damage.
     *
     * @return base damage before item modifiers
     */
    public int getDamage() {
        return damage;
    }

    /**
     * Returns attack area width.
     *
     * @return attack width
     */
    public int getWidth() {
        return width;
    }

    /**
     * Returns base cooldown of the attack.
     *
     * @return attack cooldown
     */
    public int getCD() {
        return CD;
    }

    /**
     * Returns remaining cooldown timer.
     *
     * @return current cooldown timer
     */
    public double getCDTimer() {
        return CDTimer;
    }

    /**
     * Sets remaining cooldown timer.
     *
     */
    public void setCDTimer(double CDTimer) {
        this.CDTimer = CDTimer;
    }

    /**
     * Executes the attack if it is not on cooldown.
     * <p>
     * The method changes the user's animation state, finds enemy units in the
     * attack area, applies final damage and triggers item effects. Attack counter
     * and Quantum Overload bonus are updated only if at least one enemy was hit.
     */
    public void onAttack() {
        if (CDTimer > 0) {
            return;
        }

        user.state.setState(States.SHOOTING);
        CDTimer = CD;

        GameUnit[] unitsHurt = unitManager.unitsOnAttackLine(user);
        int finalDamage = getFinalDamage();

        boolean hitEnemy = false;

        for (GameUnit target : unitsHurt) {
            if (target.isAlly() == user.isAlly()) {
                continue;
            }

            hitEnemy = true;

            target.incrementHealthBy(finalDamage, user);
            target.onHit();

            itemEffectManager.applyFragmentationEffect(user, target, finalDamage);
            itemEffectManager.applyOnHitEffects(user, target, finalDamage);
        }

        if (hitEnemy) {
            itemEffectManager.applyQuantumOverloadBonus(user);
            user.incrementAttackCounter();
        }
    }

    /**
     * Calculates final attack damage after item modifiers.
     *
     * @return final damage applied to hit enemies
     */
    protected int getFinalDamage() {
        int modifiedDamage = itemEffectManager.getModifiedAttackDamage(user);
        double condenserMultiplier = itemEffectManager.getEnergyCondenserMultiplier(user);

        return (int) Math.round(modifiedDamage * condenserMultiplier);
    }

    /**
     * Updates attack cooldown timer.
     * <p>
     * Item effects may increase cooldown recovery speed.
     */
    public void updateCD() {
        if (CDTimer > 0) {
            CDTimer -= itemEffectManager.getAttackSpeedMultiplier(user);

            if (CDTimer < 0) {
                CDTimer = 0;
            }
        }
    }
}
