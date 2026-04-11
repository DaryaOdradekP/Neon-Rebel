package cz.cvut.fel.pjv.save;

public class StatsData {

    private double damageDealt;
    private int range;
    private int unitOfSpeed;
    private double manaAccumulated;
    private int totalGoldCollected;

    public StatsData() {
    }

    public double getDamageDealt() {
        return damageDealt;
    }

    public void setDamageDealt(double damageDealt) {
        this.damageDealt = damageDealt;
    }

    public int getRange() {
        return range;
    }

    public void setRange(int range) {
        this.range = range;
    }

    public int getUnitOfSpeed() {
        return unitOfSpeed;
    }

    public void setUnitOfSpeed(int unitOfSpeed) {
        this.unitOfSpeed = unitOfSpeed;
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
