package cz.cvut.fel.pjv.impl.items;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;

import java.util.Random;

public class ItemEffectManager {

    private static final double NEON_EMITTER_DAMAGE_MULTIPLIER = 1.15;

    private static final int DEFAULT_CONCENTRATION_REGEN_DELAY_TICKS = 1000;
    private static final double OVERCLOCK_CHIP_ATTACK_SPEED_MULTIPLIER = 1.25;
    private static final int OVERCLOCK_CHIP_REGEN_DELAY_TICKS = 1500;

    private static final double ENERGY_CONDENSER_DAMAGE_MULTIPLIER = 1.5;

    private static final double DATA_PARASITE_SLOW_MULTIPLIER = 0.7;
    private static final int DATA_PARASITE_DURATION_TICKS = 600;

    private static final double RESONANCE_CRYSTAL_CHANCE = 0.25;
    private static final double RESONANCE_CRYSTAL_DAMAGE_MULTIPLIER = 0.5;

    private static final int FRAGMENTATION_PROJECTILE_COUNT = 3;
    private static final double FRAGMENTATION_DAMAGE_MULTIPLIER = 0.4;

    private static final int DEFIBRILLATOR_HEAL_AMOUNT = 3;
    private static final int DEFIBRILLATOR_INVULNERABILITY_DURATION = 300;

    private final Random random = new Random();

    // NEON EMITTER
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

    // OVERCLOCK CHIP
    public double getAttackSpeedMultiplier(GameUnit unit) {
        if (unit.hasItem(ItemType.OVERCLOCK_CHIP)) {
            return OVERCLOCK_CHIP_ATTACK_SPEED_MULTIPLIER;
        }

        return 1.0;
    }

    public int getConcentrationRegenDelayTicks(GameUnit unit) {
        if (unit.hasItem(ItemType.OVERCLOCK_CHIP)) {
            return OVERCLOCK_CHIP_REGEN_DELAY_TICKS;
        }

        return DEFAULT_CONCENTRATION_REGEN_DELAY_TICKS;
    }

    // ENERGY CONDENSER
    public double getEnergyCondenserMultiplier(GameUnit unit) {
        if (!unit.hasItem(ItemType.ENERGY_CONDENSER)) {
            return 1.0;
        }

        if (unit.getAttackCounter() > 0 && unit.getAttackCounter() % 5 == 0) {
            return ENERGY_CONDENSER_DAMAGE_MULTIPLIER;
        }

        return 1.0;
    }

    // DATA PARASITE
    private void applyDataParasite(GameUnit attacker, GameUnit target) {
        if (!attacker.hasItem(ItemType.DATA_PARASITE)) {
            return;
        }

        target.applySlow(DATA_PARASITE_SLOW_MULTIPLIER, DATA_PARASITE_DURATION_TICKS);
    }

    // RESONANCE CRYSTAL
    public boolean shouldTriggerResonanceEffect(GameUnit unit) {
        if (!unit.hasItem(ItemType.RESONANCE_CRYSTAL)) {
            return false;
        }

        return random.nextDouble() < RESONANCE_CRYSTAL_CHANCE;
    }

    public double getResonanceDamageMultiplier(GameUnit unit) {
        if (unit.hasItem(ItemType.RESONANCE_CRYSTAL)) {
            return RESONANCE_CRYSTAL_DAMAGE_MULTIPLIER;
        }

        return 0.0;
    }

    private void applyResonanceIfTriggered(GameUnit attacker, GameUnit target) {
        if (!shouldTriggerResonanceEffect(attacker)) {
            return;
        }

        double multiplier = getResonanceDamageMultiplier(attacker);
        int extraDamage = (int) Math.round(attacker.getAttackDamage() * multiplier);

        target.incrementHealthBy(extraDamage);
    }

    // FRAGMENTATION CORE
    public int getFragmentationProjectileCount(GameUnit unit) {
        if (unit.hasItem(ItemType.FRAGMENTATION_CORE)) {
            return FRAGMENTATION_PROJECTILE_COUNT;
        }

        return 1;
    }

    public double getFragmentationDamageMultiplier(GameUnit unit) {
        if (unit.hasItem(ItemType.FRAGMENTATION_CORE)) {
            return FRAGMENTATION_DAMAGE_MULTIPLIER;
        }

        return 1.0;
    }

    public void applyFragmentationEffect(GameUnit attacker, GameUnit target, int finalDamage) {
        if (attacker == null || target == null) {
            return;
        }

        if (!attacker.hasItem(ItemType.FRAGMENTATION_CORE)) {
            return;
        }

        int fragmentDamage = (int) Math.round(finalDamage * FRAGMENTATION_DAMAGE_MULTIPLIER);

        for (int i = 0; i < FRAGMENTATION_PROJECTILE_COUNT; i++) {
            target.incrementHealthBy(fragmentDamage);
        }
    }

    // AUTO DEFIBRILLATOR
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

        int missingHealth = DEFIBRILLATOR_HEAL_AMOUNT - unit.getHealth();
        if (missingHealth > 0) {
            unit.heal(missingHealth);
        }

        unit.setInvulnerabilityTimer(DEFIBRILLATOR_INVULNERABILITY_DURATION);
        return true;
    }

    public void applyOnHitEffects(GameUnit attacker, GameUnit target) {
        if (attacker == null || target == null) {
            return;
        }

        applyDataParasite(attacker, target);
        applyResonanceIfTriggered(attacker, target);
    }
}
