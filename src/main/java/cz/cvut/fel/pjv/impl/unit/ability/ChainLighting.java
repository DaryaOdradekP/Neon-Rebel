package cz.cvut.fel.pjv.impl.unit.ability;

import cz.cvut.fel.pjv.impl.items.ItemEffectManager;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.States;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;

/**
 * Chain lightning attack that jumps between enemy units.
 * <p>
 * The first target is the closest enemy to the user. After the first hit,
 * the attack repeatedly searches for the closest enemy to the previous target
 * and applies the same final damage. Item on-hit effects are applied to each
 * hit target, while Quantum Overload and attack counter are applied once per cast.
 */
public class ChainLighting extends Attack {
    private final int repeats;

    /**
     * Creates a chain lightning attack from explicit parameters.
     *
     * @param user unit that performs the attack
     * @param damage base attack damage
     * @param width attack width
     * @param repeats number of additional chain jumps
     * @param cd attack cooldown
     * @param unitManager manager used to find target units
     */
    public ChainLighting(GameUnit user,
                         int damage,
                         int width,
                         int repeats,
                         int cd,
                         UnitManager unitManager) {
        super(user, damage, width, cd, unitManager);
        this.repeats = repeats;
    }

    /**
     * Creates a chain lightning attack from explicit parameters and a custom item effect manager.
     *
     * @param user unit that performs the attack
     * @param damage base attack damage
     * @param width attack width
     * @param repeats number of additional chain jumps
     * @param cd attack cooldown
     * @param unitManager manager used to find target units
     * @param itemEffectManager manager used to apply item effects
     */
    public ChainLighting(GameUnit user,
                         int damage,
                         int width,
                         int repeats,
                         int cd,
                         UnitManager unitManager,
                         ItemEffectManager itemEffectManager) {
        super(user, damage, width, cd, unitManager, itemEffectManager);
        this.repeats = repeats;
    }

    /**
     * Creates a chain lightning attack from predefined attack data.
     *
     * @param user unit that performs the attack
     * @param attackData predefined attack parameters
     * @param unitManager manager used to find target units
     */
    public ChainLighting(GameUnit user, Attacks attackData, UnitManager unitManager) {
        super(user, attackData.getDamage(), attackData.getWidth(), attackData.getCd(), unitManager);
        this.repeats = attackData.getOption1();
    }

    /**
     * Creates a chain lightning attack from predefined attack data and a custom item effect manager.
     *
     * @param user unit that performs the attack
     * @param attackData predefined attack parameters
     * @param unitManager manager used to find target units
     * @param itemEffectManager manager used to apply item effects
     */
    public ChainLighting(GameUnit user,
                         Attacks attackData,
                         UnitManager unitManager,
                         ItemEffectManager itemEffectManager) {
        super(user, attackData.getDamage(), attackData.getWidth(), attackData.getCd(), unitManager, itemEffectManager);
        this.repeats = attackData.getOption1();
    }

    /**
     * Returns number of additional chain jumps.
     *
     * @return number of repeated jumps after the first target
     */
    public int getRepeats() {
        return repeats;
    }

    /**
     * Executes the chain lightning attack if it is not on cooldown.
     * <p>
     * The attack damages the first closest enemy and then jumps to additional
     * enemies according to the repeat count.
     */
    @Override
    public void onAttack() {
        if (CDTimer > 0) {
            return;
        }

        CDTimer = CD;
        user.state.setState(States.SHOOTING);

        int finalDamage = getFinalDamage();

        GameUnit target = unitManager.findClosetAlignmentUnit(user, !user.isAlly());
        if (target == null) {
            return;
        }

        target.incrementHealthBy(finalDamage, user);
        target.onHit();

        itemEffectManager.applyFragmentationEffect(user, target, finalDamage);
        itemEffectManager.applyOnHitEffects(user, target, finalDamage);

        for (int i = 0; i < repeats; i++) {
            target = unitManager.findClosetAlignmentUnit(target, !user.isAlly());

            if (target == null) {
                break;
            }

            target.incrementHealthBy(finalDamage, user);
            target.onHit();

            itemEffectManager.applyFragmentationEffect(user, target, finalDamage);
            itemEffectManager.applyOnHitEffects(user, target, finalDamage);
        }

        itemEffectManager.applyQuantumOverloadBonus(user);
        user.incrementAttackCounter();
    }
}
