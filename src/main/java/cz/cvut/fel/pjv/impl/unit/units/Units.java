package cz.cvut.fel.pjv.impl.unit.units;

import cz.cvut.fel.pjv.impl.unit.UnitHitBox;

public enum Units {
    DETECTIVE(10, 10, 10, 100, 500, 0, new UnitHitBox(30, 64, 64)),
    DRWILLIAMS(10, 10, 10, 100, 500, 0, new UnitHitBox(30, 64, 64)),
    SECURITY(10, 10, 10, 100, 500, 0, new UnitHitBox(30, 64, 64)),
    OFFICER(10, 10, 10, 100, 500, 0, new UnitHitBox(30, 64, 64)),
    CHIEF(10, 10, 10, 100, 500, 0, new UnitHitBox(30, 64, 64));

    private int health, concentrationPoints, cpRegen;
    private int maxHealth;
    private int speed, reach;
    private final UnitHitBox hitBox;

    Units(int health, int concentrationPoints, int cpRegen, int maxHealth, int speed, int reach, UnitHitBox hitBox) {
        this.health = health;
        this.concentrationPoints = concentrationPoints;
        this.cpRegen = cpRegen;
        this.maxHealth = maxHealth;
        this.speed = speed;
        this.reach = reach;
        this.hitBox = hitBox;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public int getConcentrationPoints() {
        return concentrationPoints;
    }

    public void setConcentrationPoints(int concentrationPoints) {
        this.concentrationPoints = concentrationPoints;
    }

    public int getCpRegen() {
        return cpRegen;
    }

    public void setCpRegen(int cpRegen) {
        this.cpRegen = cpRegen;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void setMaxHealth(int maxHealth) {
        this.maxHealth = maxHealth;
    }

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public int getReach() {
        return reach;
    }

    public void setReach(int reach) {
        this.reach = reach;
    }

    public UnitHitBox getHitBox() {
        return hitBox;
    }
}