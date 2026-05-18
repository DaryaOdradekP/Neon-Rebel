package cz.cvut.fel.pjv.save;

/**
 * Data transfer object representing saved unit statistics.
 * <p>
 * This class is serialized to and deserialized from JSON. It stores combat
 * stats, resources, movement-related values and progress statistics needed
 * to restore a player from a save file.
 */
public class StatsData {

    private int health;
    private int maxHealth;
    private int concentrationPoints;
    private int maxConcentrationPoints;
    private int coins;

    private double damageDealt;
    private int range;
    private int unitOfSpeed;
    private double manaAccumulated;
    private int totalGoldCollected;

    /**
     * Creates an empty stats data object.
     * <p>
     * Required by Jackson for JSON deserialization.
     */
    public StatsData() {
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void setMaxHealth(int maxHealth) {
        this.maxHealth = maxHealth;
    }

    public int getConcentrationPoints() {
        return concentrationPoints;
    }

    public void setConcentrationPoints(int concentrationPoints) {
        this.concentrationPoints = concentrationPoints;
    }

    public int getMaxConcentrationPoints() {
        return maxConcentrationPoints;
    }

    public void setMaxConcentrationPoints(int maxConcentrationPoints) {
        this.maxConcentrationPoints = maxConcentrationPoints;
    }

    public int getCoins() {
        return coins;
    }

    public void setCoins(int coins) {
        this.coins = coins;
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
