package cz.cvut.fel.pjv.impl.unit;

import cz.cvut.fel.pjv.impl.items.Inventory;
import cz.cvut.fel.pjv.impl.items.ItemType;

import java.util.EnumSet;
import java.util.Set;

public class UnitStats {
    private int health;
    private int maxHealth;
    private int concentrationPoints;
    private int speed;
    private int reach;
    private int coins;

    public UnitStats(int health, int maxHealth, int concentrationPoints, int speed, int reach, int coins) {
        this.health = health;
        this.maxHealth = maxHealth;
        this.concentrationPoints = concentrationPoints;
        this.speed = speed;
        this.reach = reach;
        this.coins = coins;
    }

    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public int getConcentrationPoints() { return concentrationPoints; }
    public int getSpeed() { return this.speed; }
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
            concentrationPoints -= amount;
        }
    }

    public void restoreMana(int amount) {
        if (amount > 0) {
            concentrationPoints += amount;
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
    public void setConcentrationPoints(int concentrationPoints) { this.concentrationPoints = concentrationPoints; }
}
