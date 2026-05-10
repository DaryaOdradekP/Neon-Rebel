package cz.cvut.fel.pjv.impl.unit;

import cz.cvut.fel.pjv.ServerClient.Communication.UnitInventoryEffectsSnapshot;
import cz.cvut.fel.pjv.impl.items.ItemEffectManager;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;

public class UnitEffects {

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

    // ====== CONSTANTS ======
    private static final int DATA_PARASITE_DURATION = 600;
    private static final double DATA_PARASITE_SLOW_MULTIPLIER = 0.7;

    // ====== UPDATE ======
    public void update(GameUnit unit) {
        updateInvulnerability();
        updateSlow(unit);
        updateConcentrationRegen(unit);
    }

    public UnitEffects() {
        this(new ItemEffectManager(new UnitManager()));
    }

    public UnitEffects(ItemEffectManager itemEffectManager) {
        this.itemEffectManager = itemEffectManager;
    }

    /**
     * Constructor used for restoring state from {@link UnitInventoryEffectsSnapshot}.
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

    // ====== APPLY EFFECTS ======
    public void applySlow(GameUnit unit, double multiplier, int duration) {
        if (!slowed) {
            originalSpeed = unit.getSpeed();
        }

        unit.setSpeed((int) Math.round(originalSpeed * multiplier));
        slowTimer = duration;
        slowed = true;
    }

    public void applyDataParasite(GameUnit unit) {
        applySlow(unit, DATA_PARASITE_SLOW_MULTIPLIER, DATA_PARASITE_DURATION);
    }

    // ====== GETTERS / SETTERS ======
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
