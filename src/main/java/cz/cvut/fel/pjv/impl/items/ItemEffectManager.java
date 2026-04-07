package cz.cvut.fel.pjv.impl.items;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;

import java.util.Random;

public class ItemEffectManager {

    private static final double NEON_EMITTER_DAMAGE_MULTIPLIER = 1.15;

    private static final int DEFAULT_CONCENTRATION_REGEN_DELAY_MS = 1000;

    private static final double OVERCLOCK_CHIP_ATTACK_SPEED_MULTIPLIER = 1.25;
    private static final int OVERCLOCK_CHIP_REGEN_DELAY_MS = 1500;

    private static final double ENERGY_CONDENSER_DAMAGE_MULTIPLIER = 1.5;

    private static final double DATA_PARASITE_SLOW_MULTIPLIER = 0.7;
    private static final int DATA_PARASITE_DURATION_MS = 10000;

    private static final double RESONANCE_CRYSTAL_CHANCE = 0.25;
    private static final double RESONANCE_CRYSTAL_DAMAGE_MULTIPLIER = 0.5;

    private static final int FRAGMENTATION_PROJECTILE_COUNT = 3;
    private static final double FRAGMENTATION_DAMAGE_MULTIPLIER = 0.4;

    private final Random random = new Random();

    // NEON EMITTER
    // +15% damage
    public int getModifiedAttackDamage(GameUnit unit) {
        Attack attack = unit.getAttack();
        if (attack == null) { return 0; }

        double damage = attack.getDamage();

        if (unit.hasItem(ItemType.NEON_EMITTER)) {
            damage *= NEON_EMITTER_DAMAGE_MULTIPLIER;
        }

        return (int) Math.round(damage);
    }

    // OVERCLOCK CHIP
    // +25% attack speed
    public double getAttackSpeedMultiplier(GameUnit unit) {
        if (unit.hasItem(ItemType.OVERCLOCK_CHIP)) {
            return OVERCLOCK_CHIP_ATTACK_SPEED_MULTIPLIER;
        }
        return 1.0;
    }

    // slower energy regeneration
    public int getConcentrationRegenDelayMs(GameUnit unit) {
        if (unit.hasItem(ItemType.OVERCLOCK_CHIP)) {
            return OVERCLOCK_CHIP_REGEN_DELAY_MS;
        }
        return DEFAULT_CONCENTRATION_REGEN_DELAY_MS;
    }

    // ENERGY CONDENSER
    // every 5th attack deals more damage
    public double getEnergyCondenserMultiplier(GameUnit unit) {
        if (!unit.hasItem(ItemType.ENERGY_CONDENSER)) {
            return 1.0;
        }

        if (unit.getAttackCounter() % 5 == 0) {
            return ENERGY_CONDENSER_DAMAGE_MULTIPLIER;
        }

        return 1.0;
    }

    // DATA PARASITE
    // returns slow multiplier for enemy
    public double getSlowMultiplier(GameUnit unit) {
        if (unit.hasItem(ItemType.DATA_PARASITE)) {
            return DATA_PARASITE_SLOW_MULTIPLIER;
        }
        return 1.0;
    }

    // slow duration
    public int getSlowDurationMs(GameUnit unit) {
        if (unit.hasItem(ItemType.DATA_PARASITE)) {
            return DATA_PARASITE_DURATION_MS;
        }
        return 0;
    }

    // RESONANCE CRYSTAL
    // chance to trigger AoE wave
    public boolean shouldTriggerResonanceEffect(GameUnit unit) {
        if (!unit.hasItem(ItemType.RESONANCE_CRYSTAL)) {
            return false;
        }

        return random.nextDouble() < RESONANCE_CRYSTAL_CHANCE;
    }

    // AoE damage multiplier
    public double getResonanceDamageMultiplier(GameUnit unit) {
        if (unit.hasItem(ItemType.RESONANCE_CRYSTAL)) {
            return RESONANCE_CRYSTAL_DAMAGE_MULTIPLIER;
        }
        return 0.0;
    }

    // FRAGMENTATION CORE
    // number of split projectiles
    public int getFragmentationProjectileCount(GameUnit unit) {
        if (unit.hasItem(ItemType.FRAGMENTATION_CORE)) {
            return FRAGMENTATION_PROJECTILE_COUNT;
        }
        return 1;
    }

    // damage of each fragment
    public double getFragmentationDamageMultiplier(GameUnit unit) {
        if (unit.hasItem(ItemType.FRAGMENTATION_CORE)) {
            return FRAGMENTATION_DAMAGE_MULTIPLIER;
        }
        return 1.0;
    }

    // AUTO DEFIBRILLATOR
    // checks if effect can be used
    public boolean canUseAutoDefibrillator(GameUnit unit, boolean used) {
        return unit.hasItem(ItemType.AUTO_DEFIBRILLATOR) && !used;
    }
}
