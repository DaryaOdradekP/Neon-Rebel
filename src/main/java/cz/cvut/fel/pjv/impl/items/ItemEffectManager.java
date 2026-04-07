package cz.cvut.fel.pjv.impl.items;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;

// Provides basic calculations for item-based bonuses.
public class ItemEffectManager {

    private static final double NEON_EMITTER_DAMAGE_MULTIPLIER = 1.15;
    private static final int DEFAULT_CONCENTRATION_REGEN_DELAY_MS = 1000;
    private static final int OVERCLOCK_CHIP_REGEN_DELAY_MS = 1500;

    // Calculates final attack damage after applying item bonuses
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

    // Returns delay between concentration regeneration ticks, affected by items
    public int getConcentrationRegenDelayMs(GameUnit unit) {
        if (unit.hasItem(ItemType.OVERCLOCK_CHIP)) {
            return OVERCLOCK_CHIP_REGEN_DELAY_MS;
        }

        return DEFAULT_CONCENTRATION_REGEN_DELAY_MS;
    }

    // Checks whether the AutoDefibrillator effect can be used (must exist and not be used yet)
    public boolean canUseAutoDefibrillator(GameUnit unit, boolean autoDefibrillatorAlreadyUsed) {
        return unit.hasItem(ItemType.AUTO_DEFIBRILLATOR) && !autoDefibrillatorAlreadyUsed;
    }
}
