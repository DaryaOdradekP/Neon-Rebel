package cz.cvut.fel.pjv.impl.items;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;

import java.util.Random;
import java.util.Objects;

public class ItemEffectManager {
    private final UnitManager unitManager;
    // GENERAL CONSTANTS
    private static final double DEFAULT_MULTIPLIER = 1.0;

    // NEON EMITTER
    // +15% damage
    private static final double NEON_EMITTER_DAMAGE_MULTIPLIER = 1.15;

    // OVERCLOCK CHIP
    private static final double OVERCLOCK_ATTACK_SPEED_MULTIPLIER = 1.25;

    // regen delay (ticks)
    private static final int DEFAULT_REGEN_DELAY = 1000;
    private static final int OVERCLOCK_REGEN_DELAY = 1500;

    // ENERGY CONDENSER + SET
    private static final int CONDENSER_HIT_INTERVAL = 5;

    // base bonus: +50%
    private static final double CONDENSER_DAMAGE_MULTIPLIER = 1.5;

    // set bonus: +80%
    private static final double QUANTUM_OVERLOAD_DAMAGE_MULTIPLIER = 1.8;
    private static final int QUANTUM_OVERLOAD_MANA_RESTORE = 2;

    // DATA PARASITE
    // slow = 30%
    private static final double DATA_PARASITE_SLOW_MULTIPLIER = 0.7;
    private static final int DATA_PARASITE_DURATION = 600;

    // RESONANCE CRYSTAL
    private static final double RESONANCE_CHANCE = 0.25;
    private static final double RESONANCE_DAMAGE_MULTIPLIER = 0.5;

    private static final int RESONANCE_RADIUS = 100;

    // FRAGMENTATION CORE + SET
    private static final int FRAGMENTATION_PROJECTILE_COUNT = 3;
    private static final double FRAGMENTATION_DAMAGE_MULTIPLIER = 0.4;

    // Neon Chaos set
    private static final int NEON_CHAOS_PROJECTILE_COUNT = 5;
    private static final double NEON_CHAOS_DAMAGE_MULTIPLIER = 0.35;

    private static final int FRAGMENTATION_RADIUS = 120;

    // AUTO DEFIBRILLATOR
    private static final int DEFIBRILLATOR_HEAL_AMOUNT = 3;
    private static final int DEFIBRILLATOR_INVULNERABILITY_DURATION = 300;

    private final Random random = new Random();

    public ItemEffectManager(UnitManager unitManager) {
        this.unitManager = Objects.requireNonNull(unitManager, "unitManager");
    }

    // DAMAGE MODIFIERS
    // Base attack damage + Neon emitter bonus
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

    // OVERCLOCK
    public double getAttackSpeedMultiplier(GameUnit unit) {
        return unit.hasItem(ItemType.OVERCLOCK_CHIP)
                ? OVERCLOCK_ATTACK_SPEED_MULTIPLIER
                : DEFAULT_MULTIPLIER;
    }

    public int getConcentrationRegenDelayTicks(GameUnit unit) {
        return unit.hasItem(ItemType.OVERCLOCK_CHIP)
                ? OVERCLOCK_REGEN_DELAY
                : DEFAULT_REGEN_DELAY;
    }

    // ENERGY CONDENSER
    // every N-th hit
    public boolean isEnergyCondenserShot(GameUnit unit) {
        return unit.hasItem(ItemType.ENERGY_CONDENSER)
                && (unit.getAttackCounter() + 1) % CONDENSER_HIT_INTERVAL == 0;
    }

    public double getEnergyCondenserMultiplier(GameUnit unit) {
        if (!isEnergyCondenserShot(unit)) {
            return DEFAULT_MULTIPLIER;
        }

        return hasQuantumOverloadSet(unit)
                ? QUANTUM_OVERLOAD_DAMAGE_MULTIPLIER
                : CONDENSER_DAMAGE_MULTIPLIER;
    }

    // applies ONLY side effect of the set (mana restore)
    public void applyQuantumOverloadBonus(GameUnit unit) {
        if (unit == null) return;
        if (!isEnergyCondenserShot(unit)) return;
        if (!hasQuantumOverloadSet(unit)) return;

        unit.setConcentrationPoints(
                unit.getConcentrationPoints() + QUANTUM_OVERLOAD_MANA_RESTORE
        );
    }

    private boolean hasQuantumOverloadSet(GameUnit unit) {
        return unit.hasItem(ItemType.OVERCLOCK_CHIP)
                && unit.hasItem(ItemType.ENERGY_CONDENSER);
    }

    // DATA PARASITE
    private void applyDataParasite(GameUnit attacker, GameUnit target) {
        if (!attacker.hasItem(ItemType.DATA_PARASITE)) {
            return;
        }

        target.applySlow(DATA_PARASITE_SLOW_MULTIPLIER, DATA_PARASITE_DURATION);
    }

    // RESONANCE CRYSTAL (AoE)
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
            if (enemy == null) continue;
            if (enemy == target) continue;
            if (enemy.isAlly() == attacker.isAlly()) continue;

            enemy.incrementHealthBy(damage);
            enemy.onHit();
        }
    }

    // FRAGMENTATION CORE
    public void applyFragmentationEffect(GameUnit attacker, GameUnit target, int finalDamage) {
        if (attacker == null || target == null) return;
        if (!attacker.hasItem(ItemType.FRAGMENTATION_CORE)) return;

        int projectileCount = FRAGMENTATION_PROJECTILE_COUNT;
        double multiplier = FRAGMENTATION_DAMAGE_MULTIPLIER;

        // Neon Chaos set override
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
            if (enemy == null) continue;

            if (enemy == target) continue;

            if (enemy.isAlly() == attacker.isAlly()) continue;

            enemy.incrementHealthBy(damage);
            enemy.onHit();

            applied++;
            if (applied >= projectileCount) break;
        }
    }

    private boolean hasNeonChaosSet(GameUnit unit) {
        return unit.hasItem(ItemType.NEON_EMITTER)
                && unit.hasItem(ItemType.FRAGMENTATION_CORE);
    }

    // AUTO DEFIBRILLATOR
    public boolean tryTriggerAutoDefibrillator(GameUnit unit) {
        if (unit == null) return false;
        if (!unit.hasItem(ItemType.AUTO_DEFIBRILLATOR)) return false;
        if (unit.isAutoDefibrillatorUsed()) return false;

        unit.setAutoDefibrillatorUsed(true);

        int missing = DEFIBRILLATOR_HEAL_AMOUNT - unit.getHealth();
        if (missing > 0) {
            unit.heal(missing);
        }

        unit.setInvulnerabilityTimer(DEFIBRILLATOR_INVULNERABILITY_DURATION);
        return true;
    }

    // ON-HIT PIPELINE
    public void applyOnHitEffects(GameUnit attacker, GameUnit target, int finalDamage) {
        if (attacker == null || target == null) return;

        applyDataParasite(attacker, target);
        applyResonance(attacker, target, finalDamage);
    }
}
