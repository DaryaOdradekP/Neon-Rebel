package cz.cvut.fel.pjv.impl.items;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;

import java.util.Objects;
import java.util.Random;

/**
 * Applies item effects and item set bonuses during combat.
 * <p>
 * This class modifies attack damage, attack speed, concentration regeneration
 * and applies on-hit effects such as slow, resonance damage, fragmentation
 * damage and auto-defibrillator revive behavior.
 */
public class ItemEffectManager {
    private final UnitManager unitManager;

    private static final double DEFAULT_MULTIPLIER = 1.0;

    private static final double NEON_EMITTER_DAMAGE_MULTIPLIER = 1.15;

    private static final double OVERCLOCK_ATTACK_SPEED_MULTIPLIER = 1.25;
    private static final int DEFAULT_REGEN_DELAY = 1000;
    private static final int OVERCLOCK_REGEN_DELAY = 1500;

    private static final int CONDENSER_HIT_INTERVAL = 5;
    private static final double CONDENSER_DAMAGE_MULTIPLIER = 1.5;
    private static final double QUANTUM_OVERLOAD_DAMAGE_MULTIPLIER = 1.8;
    private static final int QUANTUM_OVERLOAD_MANA_RESTORE = 2;

    private static final double DATA_PARASITE_SLOW_MULTIPLIER = 0.7;
    private static final int DATA_PARASITE_DURATION = 600;

    private static final double RESONANCE_CHANCE = 0.25;
    private static final double RESONANCE_DAMAGE_MULTIPLIER = 0.5;
    private static final int RESONANCE_RADIUS = 100;

    private static final int FRAGMENTATION_PROJECTILE_COUNT = 3;
    private static final double FRAGMENTATION_DAMAGE_MULTIPLIER = 0.4;
    private static final int FRAGMENTATION_RADIUS = 120;

    private static final int NEON_CHAOS_PROJECTILE_COUNT = 5;
    private static final double NEON_CHAOS_DAMAGE_MULTIPLIER = 0.35;

    private static final int DEFIBRILLATOR_HEAL_AMOUNT = 3;
    private static final int DEFIBRILLATOR_INVULNERABILITY_DURATION = 300;

    private final Random random = new Random();

    /**
     * Creates an item effect manager.
     *
     * @param unitManager manager used to find units affected by area effects
     */
    public ItemEffectManager(UnitManager unitManager) {
        this.unitManager = Objects.requireNonNull(unitManager, "unitManager");
    }

    /**
     * Returns attack damage after passive item modifiers.
     * <p>
     * Currently this applies the Neon Emitter damage bonus.
     *
     * @param unit attacking unit
     * @return modified attack damage
     */
    public int getModifiedAttackDamage(GameUnit unit) {
        Attack attack = unit.getAttack();

        if (attack == null) {
            return 0;
        }

        double damage = attack.getDamage();

        if (unit.hasItem(ItemType.NEON_EMITTER)) {
            damage *= NEON_EMITTER_DAMAGE_MULTIPLIER;
        }

        return (int) Math.round(damage);
    }

    /**
     * Returns attack cooldown recovery multiplier.
     *
     * @param unit unit whose items are checked
     * @return attack speed multiplier
     */
    public double getAttackSpeedMultiplier(GameUnit unit) {
        return unit.hasItem(ItemType.OVERCLOCK_CHIP)
                ? OVERCLOCK_ATTACK_SPEED_MULTIPLIER
                : DEFAULT_MULTIPLIER;
    }

    /**
     * Returns concentration regeneration delay based on item effects.
     *
     * @param unit unit whose items are checked
     * @return regeneration delay in ticks
     */
    public int getConcentrationRegenDelayTicks(GameUnit unit) {
        return unit.hasItem(ItemType.OVERCLOCK_CHIP)
                ? OVERCLOCK_REGEN_DELAY
                : DEFAULT_REGEN_DELAY;
    }

    /**
     * Checks whether the current shot should receive Energy Condenser bonus.
     *
     * @param unit attacking unit
     * @return {@code true} if this is a boosted condenser shot
     */
    public boolean isEnergyCondenserShot(GameUnit unit) {
        return unit.hasItem(ItemType.ENERGY_CONDENSER)
                && (unit.getAttackCounter() + 1) % CONDENSER_HIT_INTERVAL == 0;
    }

    /**
     * Returns damage multiplier for Energy Condenser and Quantum Overload.
     *
     * @param unit attacking unit
     * @return condenser damage multiplier, or default multiplier
     */
    public double getEnergyCondenserMultiplier(GameUnit unit) {
        if (!isEnergyCondenserShot(unit)) {
            return DEFAULT_MULTIPLIER;
        }

        return hasQuantumOverloadSet(unit)
                ? QUANTUM_OVERLOAD_DAMAGE_MULTIPLIER
                : CONDENSER_DAMAGE_MULTIPLIER;
    }

    /**
     * Applies the side effect of the Quantum Overload set.
     * <p>
     * If the current shot is an Energy Condenser shot and the unit has the
     * Quantum Overload set, concentration points are restored.
     *
     * @param unit attacking unit
     */
    public void applyQuantumOverloadBonus(GameUnit unit) {
        if (unit == null) {
            return;
        }

        if (!isEnergyCondenserShot(unit)) {
            return;
        }

        if (!hasQuantumOverloadSet(unit)) {
            return;
        }

        unit.setConcentrationPoints(
                unit.getConcentrationPoints() + QUANTUM_OVERLOAD_MANA_RESTORE
        );
    }

    /**
     * Applies fragmentation damage around the hit target.
     * <p>
     * Fragmentation Core damages nearby enemies. If the attacker has the
     * Neon Chaos set, projectile count and damage multiplier are changed.
     *
     * @param attacker unit that triggered the effect
     * @param target original hit target
     * @param finalDamage damage dealt by the original hit
     */
    public void applyFragmentationEffect(GameUnit attacker, GameUnit target, int finalDamage) {
        if (attacker == null || target == null) {
            return;
        }

        if (!attacker.hasItem(ItemType.FRAGMENTATION_CORE)) {
            return;
        }

        int projectileCount = FRAGMENTATION_PROJECTILE_COUNT;
        double multiplier = FRAGMENTATION_DAMAGE_MULTIPLIER;

        if (hasNeonChaosSet(attacker)) {
            projectileCount = NEON_CHAOS_PROJECTILE_COUNT;
            multiplier = NEON_CHAOS_DAMAGE_MULTIPLIER;
        }

        int damage = (int) Math.round(finalDamage * multiplier);

        GameUnit[] enemies = unitManager.findUnitsInRadius(
                target.getPosX(),
                target.getPosY(),
                FRAGMENTATION_RADIUS
        );

        int applied = 0;

        for (GameUnit enemy : enemies) {
            if (enemy == null) {
                continue;
            }

            if (enemy == target) {
                continue;
            }

            if (enemy.isAlly() == attacker.isAlly()) {
                continue;
            }

            enemy.incrementHealthBy(damage, attacker);
            enemy.onHit();

            applied++;

            if (applied >= projectileCount) {
                break;
            }
        }
    }

    /**
     * Tries to trigger Auto Defibrillator revive effect.
     * <p>
     * The effect can trigger only once and gives the unit a small amount of
     * health and temporary invulnerability.
     *
     * @param unit unit that may be revived
     * @return {@code true} if auto-defibrillator was triggered
     */
    public boolean tryTriggerAutoDefibrillator(GameUnit unit) {
        if (unit == null) {
            return false;
        }

        if (!unit.hasItem(ItemType.AUTO_DEFIBRILLATOR)) {
            return false;
        }

        if (unit.isAutoDefibrillatorUsed()) {
            return false;
        }

        unit.setAutoDefibrillatorUsed(true);

        int missing = DEFIBRILLATOR_HEAL_AMOUNT - unit.getHealth();
        if (missing > 0) {
            unit.heal(missing);
        }

        unit.setInvulnerabilityTimer(DEFIBRILLATOR_INVULNERABILITY_DURATION);

        return true;
    }

    /**
     * Applies all on-hit item effects.
     *
     * @param attacker unit that caused the hit
     * @param target unit that was hit
     * @param finalDamage damage dealt by the hit
     */
    public void applyOnHitEffects(GameUnit attacker, GameUnit target, int finalDamage) {
        if (attacker == null || target == null) {
            return;
        }

        applyDataParasite(attacker, target);
        applyResonance(attacker, target, finalDamage);
    }

    private boolean hasQuantumOverloadSet(GameUnit unit) {
        return unit.hasItem(ItemType.QUANTUM_OVERLOAD);
    }

    private void applyDataParasite(GameUnit attacker, GameUnit target) {
        if (!attacker.hasItem(ItemType.DATA_PARASITE)) {
            return;
        }

        target.applySlow(DATA_PARASITE_SLOW_MULTIPLIER, DATA_PARASITE_DURATION);
    }

    private boolean shouldTriggerResonance(GameUnit unit) {
        return unit.hasItem(ItemType.RESONANCE_CRYSTAL)
                && random.nextDouble() < RESONANCE_CHANCE;
    }

    private void applyResonance(GameUnit attacker, GameUnit target, int finalDamage) {
        if (!shouldTriggerResonance(attacker)) {
            return;
        }

        int damage = (int) Math.round(finalDamage * RESONANCE_DAMAGE_MULTIPLIER);

        GameUnit[] enemies = unitManager.findUnitsInRadius(
                target.getPosX(),
                target.getPosY(),
                RESONANCE_RADIUS
        );

        for (GameUnit enemy : enemies) {
            if (enemy == null) {
                continue;
            }

            if (enemy == target) {
                continue;
            }

            if (enemy.isAlly() == attacker.isAlly()) {
                continue;
            }

            enemy.incrementHealthBy(damage, attacker);
            enemy.onHit();
        }
    }

    private boolean hasNeonChaosSet(GameUnit unit) {
        return unit.hasItem(ItemType.NEON_CHAOS);
    }
}
