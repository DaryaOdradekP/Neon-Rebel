package cz.cvut.fel.pjv.impl.unit;

public class UnitEffects {

    private int attackCounter;
    private boolean doubleHold;
    private boolean reactiveShield;
    private boolean autoDefibrillatorUsed;
    private int invulnerabilityTimer;

    private boolean slowed;
    private int slowTimer;
    private int originalSpeed;

    // ====== CONSTANTS ======
    private static final int DATA_PARASITE_DURATION = 600;
    private static final double DATA_PARASITE_SLOW_MULTIPLIER = 0.7;

    // ====== UPDATE ======
    public void update(GameUnit unit) {
        updateInvulnerability();
        updateSlow(unit);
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
}
