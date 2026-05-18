package cz.cvut.fel.pjv.impl.unit;

import cz.cvut.fel.pjv.ServerClient.Communication.UnitInventoryEffectsSnapshot;
import cz.cvut.fel.pjv.impl.items.ItemEffectManager;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;

/**
 * Stores and updates temporary effects applied to a game unit.
 * <p>
 * This class handles attack counters, skill-related flags, auto-defibrillator state,
 * invulnerability, slow effect and concentration regeneration timing.
 */
public class UnitEffects {

    private static final int DATA_PARASITE_DURATION = 600;
    private static final double DATA_PARASITE_SLOW_MULTIPLIER = 0.7;

    private int attackCounter;
    private boolean doubleHold;
    private boolean reactiveShield;
    private boolean autoDefibrillatorUsed;
    private int invulnerabilityTimer;

    private boolean slowed;
    private int slowTimer;
    private int originalSpeed;

    private int concentrationRegenTimer = 0;

    private final ItemEffectManager itemEffectManager;

    /**
     * Creates unit effects with a default item effect manager.
     */
    public UnitEffects() {
        this(new ItemEffectManager(new UnitManager()));
    }

    /**
     * Creates unit effects with the given item effect manager.
     *
     * @param itemEffectManager manager used for item-related effect values
     */
    public UnitEffects(ItemEffectManager itemEffectManager) {
        this.itemEffectManager = itemEffectManager;
    }

    /**
     * Creates unit effects from saved effect state.
     * <p>
     * This constructor is used when restoring state from
     * {@link UnitInventoryEffectsSnapshot}.
     *
     * @param attackCounter saved attack counter
     * @param doubleHold saved Double Hold flag
     * @param reactiveShield saved Reactive Shield flag
     * @param autoDefibrillatorUsed whether Auto Defibrillator was already used
     * @param invulnerabilityTimer remaining invulnerability time
     * @param slowed whether the unit is slowed
     * @param slowTimer remaining slow duration
     * @param originalSpeed original speed before slow was applied
     * @param concentrationRegenTimer current concentration regeneration timer
     */
    public UnitEffects(
            int attackCounter,
            boolean doubleHold,
            boolean reactiveShield,
            boolean autoDefibrillatorUsed,
            int invulnerabilityTimer,
            boolean slowed,
            int slowTimer,
            int originalSpeed,
            int concentrationRegenTimer
    ) {
        this(new ItemEffectManager(new UnitManager()));
        this.attackCounter = attackCounter;
        this.doubleHold = doubleHold;
        this.reactiveShield = reactiveShield;
        this.autoDefibrillatorUsed = autoDefibrillatorUsed;
        this.invulnerabilityTimer = invulnerabilityTimer;
        this.slowed = slowed;
        this.slowTimer = slowTimer;
        this.originalSpeed = originalSpeed;
        this.concentrationRegenTimer = concentrationRegenTimer;
    }

    /**
     * Updates all active timed effects for one game tick.
     *
     * @param unit unit affected by these effects
     */
    public void update(GameUnit unit) {
        updateInvulnerability();
        updateSlow(unit);
        updateConcentrationRegen(unit);
    }

    /**
     * Applies a slow effect to the unit.
     * <p>
     * If the unit is not already slowed, its current speed is stored as the
     * original speed. The speed is then reduced by the given multiplier.
     *
     * @param unit unit affected by slow
     * @param multiplier speed multiplier
     * @param duration slow duration in ticks
     */
    public void applySlow(GameUnit unit, double multiplier, int duration) {
        if (!slowed) {
            originalSpeed = unit.getSpeed();
        }

        unit.setSpeed((int) Math.round(originalSpeed * multiplier));
        slowTimer = duration;
        slowed = true;
    }

    /**
     * Applies the default Data Parasite slow effect.
     *
     * @param unit unit affected by the effect
     */
    public void applyDataParasite(GameUnit unit) {
        applySlow(unit, DATA_PARASITE_SLOW_MULTIPLIER, DATA_PARASITE_DURATION);
    }

    private void updateInvulnerability() {
        if (invulnerabilityTimer > 0) {
            invulnerabilityTimer--;
        }
    }

    private void updateSlow(GameUnit unit) {
        if (!slowed) {
            return;
        }

        if (slowTimer > 0) {
            slowTimer--;
        }

        if (slowTimer <= 0) {
            unit.setSpeed(originalSpeed);
            slowed = false;
        }
    }

    private void updateConcentrationRegen(GameUnit unit) {
        if (unit == null) {
            return;
        }

        if (unit.getConcentrationPoints() >= unit.getMaxConcentrationPoints()) {
            concentrationRegenTimer = 0;
            return;
        }

        concentrationRegenTimer++;

        int regenDelay = itemEffectManager.getConcentrationRegenDelayTicks(unit);

        if (concentrationRegenTimer >= regenDelay) {
            int newValue = Math.min(
                    unit.getConcentrationPoints() + 1,
                    unit.getMaxConcentrationPoints()
            );

            unit.setConcentrationPoints(newValue);
            concentrationRegenTimer = 0;
        }
    }

    public int getAttackCounter() {
        return attackCounter;
    }

    public void incrementAttackCounter() {
        attackCounter++;
    }

    public boolean isDoubleHold() {
        return doubleHold;
    }

    public void setDoubleHold(boolean doubleHold) {
        this.doubleHold = doubleHold;
    }

    public boolean isReactiveShield() {
        return reactiveShield;
    }

    public void setReactiveShield(boolean reactiveShield) {
        this.reactiveShield = reactiveShield;
    }

    public boolean isAutoDefibrillatorUsed() {
        return autoDefibrillatorUsed;
    }

    public void setAutoDefibrillatorUsed(boolean autoDefibrillatorUsed) {
        this.autoDefibrillatorUsed = autoDefibrillatorUsed;
    }

    public int getInvulnerabilityTimer() {
        return invulnerabilityTimer;
    }

    public void setInvulnerabilityTimer(int invulnerabilityTimer) {
        this.invulnerabilityTimer = invulnerabilityTimer;
    }

    /**
     * Checks whether the unit is currently invulnerable.
     *
     * @return {@code true} if invulnerability timer is active
     */
    public boolean isInvulnerable() {
        return invulnerabilityTimer > 0;
    }

    public boolean isSlowed() {
        return slowed;
    }

    public int getSlowTimer() {
        return slowTimer;
    }

    public int getOriginalSpeed() {
        return originalSpeed;
    }

    public int getConcentrationRegenTimer() {
        return concentrationRegenTimer;
    }
}
