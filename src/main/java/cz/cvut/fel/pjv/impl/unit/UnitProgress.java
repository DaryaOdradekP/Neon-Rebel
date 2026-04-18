package cz.cvut.fel.pjv.impl.unit;

public class UnitProgress {
    private double damageDealt;
    private double manaAccumulated;
    private int totalGoldCollected;

    public double getDamageDealt() {
        return damageDealt;
    }

    public void setDamageDealt(double damageDealt) {
        this.damageDealt = damageDealt;
    }

    public double getManaAccumulated() {
        return manaAccumulated;
    }

    public void setManaAccumulated(double manaAccumulated) {
        this.manaAccumulated = manaAccumulated;
    }

    public int getTotalGoldCollected() {
        return totalGoldCollected;
    }

    public void setTotalGoldCollected(int totalGoldCollected) {
        this.totalGoldCollected = totalGoldCollected;
    }

}
