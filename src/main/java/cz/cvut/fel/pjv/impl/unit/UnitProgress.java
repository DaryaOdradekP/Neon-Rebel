package cz.cvut.fel.pjv.impl.unit;

/**
 * Stores progress statistics collected by a unit during the game.
 * <p>
 * This class tracks values such as total damage dealt, accumulated mana
 * and total gold collected. These values can be saved and restored as part
 * of player progress.
 */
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
