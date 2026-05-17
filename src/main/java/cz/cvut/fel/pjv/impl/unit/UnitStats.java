package cz.cvut.fel.pjv.impl.unit;

public class UnitStats {
    private int health;
    private int maxHealth;
    private int concentrationPoints;
    private int maxConcentrationPoints;
    private int speed;
    private int reach;
    private int coins;

    public UnitStats(int health, int maxHealth, int concentrationPoints, int speed, int reach, int coins) {
        this.health = health;
        this.maxHealth = maxHealth;
        this.concentrationPoints = concentrationPoints;
        this.maxConcentrationPoints = concentrationPoints;
        this.speed = speed;
        this.reach = reach;
        this.coins = coins;
    }

    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public int getConcentrationPoints() { return concentrationPoints; }
    public int getMaxConcentrationPoints() { return maxConcentrationPoints; }
    public int getSpeed() { return speed; }
    public int getReach() { return reach; }
    public int getCoins() { return coins; }

    public void heal(int amount) {
        if (amount > 0) {
            health = Math.min(health + amount, maxHealth);
        }
    }

    public void takeDamage(int damage) {
        if (damage > 0) {
            health -= damage;
        }
    }

    public void spendMana(int amount) {
        if (amount > 0) {
            concentrationPoints = Math.max(0, concentrationPoints - amount);
        }
    }

    public void restoreMana(int amount) {
        if (amount > 0) {
            concentrationPoints = Math.min(maxConcentrationPoints, concentrationPoints + amount);
        }
    }

    public boolean hasEnoughCoins(int amount) {
        return coins >= amount;
    }

    public void spendCoins(int amount) {
        if (amount > 0 && coins >= amount) {
            coins -= amount;
        }
    }

    public void addCoins(int amount) {
        if (amount > 0) {
            coins += amount;
        }
    }

    public void increaseMaxHealth(int amount) {
        if (amount > 0) {
            maxHealth += amount;
        }
    }

    public void setSpeed(int speed) { this.speed = speed; }
    public void setReach(int reach) { this.reach = reach; }

    public void setConcentrationPoints(int concentrationPoints) {
        this.concentrationPoints = Math.max(0, Math.min(concentrationPoints, maxConcentrationPoints));
    }

    public void setHealth(int health) {
        this.health = Math.max(0, Math.min(health, maxHealth));
    }

    public void setMaxHealth(int maxHealth) {
        if (maxHealth < 0) {
            return;
        }
        this.maxHealth = maxHealth;
        this.health = Math.min(this.health, this.maxHealth);
    }

    public void setMaxConcentrationPoints(int maxConcentrationPoints) {
        if (maxConcentrationPoints < 0) {
            return;
        }
        this.maxConcentrationPoints = maxConcentrationPoints;
        this.concentrationPoints = Math.min(this.concentrationPoints, this.maxConcentrationPoints);
    }

    public void setCoins(int coins) {
        this.coins = Math.max(0, coins);
    }

}
