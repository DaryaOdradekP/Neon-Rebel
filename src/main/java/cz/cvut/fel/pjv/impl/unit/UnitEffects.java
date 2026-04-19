package cz.cvut.fel.pjv.impl.unit;

public class UnitEffects {
    private int attackCounter;
    private boolean doubleHold;
    private boolean reactiveShield;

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
}
