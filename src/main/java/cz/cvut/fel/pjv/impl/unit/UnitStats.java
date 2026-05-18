package cz.cvut.fel.pjv.impl.unit;

/**
 * Stores numeric stats of a game unit.
 * <p>
 * This class contains health, concentration points, speed, attack reach and
 * coins. It also provides safe methods for healing, damage, mana spending,
 * coin spending and stat restoration from saved data.
 */
public class UnitStats {
    private int health;
    private int maxHealth;
    private int concentrationPoints;
    private int maxConcentrationPoints;
    private int speed;
    private int reach;
    private int coins;

    /**
     * Creates unit stats.
     *
     * @param health initial health
     * @param maxHealth maximum health
     * @param concentrationPoints initial concentration points
     * @param speed movement speed
     * @param reach attack reach
     * @param coins initial amount of coins
     */
    public UnitStats(int health, int maxHealth, int concentrationPoints, int speed, int reach, int coins) {
        this.health = health;
        this.maxHealth = maxHealth;
        this.concentrationPoints = concentrationPoints;
        this.maxConcentrationPoints = concentrationPoints;
        this.speed = speed;
        this.reach = reach;
        this.coins = coins;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getConcentrationPoints() {
        return concentrationPoints;
    }

    public int getMaxConcentrationPoints() {
        return maxConcentrationPoints;
    }

    public int getSpeed() {
        return speed;
    }

    public int getReach() {
        return reach;
    }

    public int getCoins() {
        return coins;
    }

    /**
     * Restores health without exceeding maximum health.
     *
     * @param amount amount of health to restore
     */
    public void heal(int amount) {
        if (amount > 0) {
            health = Math.min(health + amount, maxHealth);
        }
    }

    /**
     * Applies damage to health.
     *
     * @param damage damage amount
     */
    public void takeDamage(int damage) {
        if (damage > 0) {
            health -= damage;
        }
    }

    /**
     * Spends concentration points.
     *
     * @param amount amount of concentration points to spend
     */
    public void spendMana(int amount) {
        if (amount > 0) {
            concentrationPoints = Math.max(0, concentrationPoints - amount);
        }
    }

    /**
     * Restores concentration points without exceeding maximum concentration.
     *
     * @param amount amount of concentration points to restore
     */
    public void restoreMana(int amount) {
        if (amount > 0) {
            concentrationPoints = Math.min(maxConcentrationPoints, concentrationPoints + amount);
        }
    }

    /**
     * Checks whether there are enough coins.
     *
     * @param amount required amount
     * @return {@code true} if the unit has enough coins
     */
    public boolean hasEnoughCoins(int amount) {
        return coins >= amount;
    }

    /**
     * Spends coins if there are enough coins available.
     *
     * @param amount amount of coins to spend
     */
    public void spendCoins(int amount) {
        if (amount > 0 && coins >= amount) {
            coins -= amount;
        }
    }

    /**
     * Adds coins.
     *
     * @param amount amount of coins to add
     */
    public void addCoins(int amount) {
        if (amount > 0) {
            coins += amount;
        }
    }

    /**
     * Increases maximum health.
     *
     * @param amount amount added to maximum health
     */
    public void increaseMaxHealth(int amount) {
        if (amount > 0) {
            maxHealth += amount;
        }
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public void setReach(int reach) {
        this.reach = reach;
    }

    /**
     * Sets concentration points and clamps them to the valid range.
     *
     * @param concentrationPoints new concentration points value
     */
    public void setConcentrationPoints(int concentrationPoints) {
        this.concentrationPoints = Math.max(0, Math.min(concentrationPoints, maxConcentrationPoints));
    }

    /**
     * Sets health and clamps it to the valid range.
     *
     * @param health new health value
     */
    public void setHealth(int health) {
        this.health = Math.max(0, Math.min(health, maxHealth));
    }

    /**
     * Sets maximum health and clamps current health if needed.
     *
     * @param maxHealth new maximum health
     */
    public void setMaxHealth(int maxHealth) {
        if (maxHealth < 0) {
            return;
        }

        this.maxHealth = maxHealth;
        this.health = Math.min(this.health, this.maxHealth);
    }

    /**
     * Sets maximum concentration points and clamps current concentration if needed.
     *
     * @param maxConcentrationPoints new maximum concentration points
     */
    public void setMaxConcentrationPoints(int maxConcentrationPoints) {
        if (maxConcentrationPoints < 0) {
            return;
        }

        this.maxConcentrationPoints = maxConcentrationPoints;
        this.concentrationPoints = Math.min(this.concentrationPoints, this.maxConcentrationPoints);
    }

    /**
     * Sets coins and prevents negative values.
     *
     * @param coins new coin amount
     */
    public void setCoins(int coins) {
        this.coins = Math.max(0, coins);
    }
}
