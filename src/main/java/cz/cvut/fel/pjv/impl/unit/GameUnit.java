package cz.cvut.fel.pjv.impl.unit;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;
import cz.cvut.fel.pjv.impl.items.Inventory;

import java.util.EnumSet;
import java.util.Set;

public abstract class GameUnit {

    // Position and movement
    protected double posX, posY;
    protected double vx, vy;
    public double direction;

    // Visuals
    public final ImgId imgId;

    // Identity
    private final boolean ally;
    private final int id;

    // Stats
    private int health;
    private int concentrationPoints;
    private int cpRegen;
    private int maxHealth;
    private int speed;
    private int reach;
    private int coins;

    // Combat and abilities
    private Attack attack;
    private Skill skill;
    private Attack reactiveShieldAttack;
    private final UnitHitBox hitBox;

    private int attackCounter = 0;

    // States
    private boolean doubleHold = false;
    private boolean reactiveShield = false;

    // Inventory
    private final Inventory inventory = new Inventory();
    private final Set<ItemType> collectedItemTypes = EnumSet.noneOf(ItemType.class);

    private double damageDealt;
    private double manaAccumulated;
    private int totalGoldCollected;

    public GameUnit(ImgId imgId, boolean ally, int health, int maxHealth,
                    int concentrationPoints, int speed, int reach,
                    UnitHitBox hitBox, int id) {
        this.imgId = imgId;
        this.ally = ally;
        this.id = id;
        this.health = health;
        this.maxHealth = maxHealth;
        this.concentrationPoints = concentrationPoints;
        this.speed = speed;
        this.reach = reach;
        this.coins = 0;
        this.hitBox = hitBox;
    }

    // Inventory

    public Inventory getInventory() {
        return inventory;
    }

    public boolean addItemToInventory(Item item) {
        return inventory.addItem(item);
    }

    public boolean hasItem(ItemType itemType) {
        return inventory.hasItem(itemType);
    }

    public int countItem(ItemType itemType) {
        return inventory.countItem(itemType);
    }

    public boolean hasCollectedItem(ItemType itemType) {
        return false;
    }

    public void registerCollectedItem(ItemType itemType) { }

    public Set<ItemType> getCollectedItemTypes() {
        return null;
    }

    // Health, mana, coins

    public int getHealth() {
        return health;
    }

    public int getCoins() {
        return coins;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public boolean hasEnoughCoins(int amount) {
        return coins >= amount;
    }

    public void spendCoins(int amount) {
        if (amount > 0 && coins >= amount) {
            coins -= amount;
        }
    }

    public void heal(int amount) {
        if (amount > 0) {
            health = Math.min(health + amount, maxHealth);
        }
    }

    public void increaseMaxHealth(int amount) {
        if (amount > 0) {
            maxHealth += amount;
        }
    }

    public void incrementAttackCounter() {
        attackCounter++;
    }

    public void incrementHealthBy(int increment) {
        this.health -= increment;
    }

    public void incrementManaBy(int increment) {
        this.concentrationPoints -= increment;
    }

    public int getConcentrationPoints() {
        return concentrationPoints;
    }

    public void setConcentrationPoints(int concentrationPoints) {
        this.concentrationPoints = concentrationPoints;
    }

    // Combat

    public int getAttackDamage() {
        return attack.getDamage();
    }

    public UnitHitBox getHitBox() {
        return hitBox;
    }

    public void setAttack(Attack attack) {
        this.attack = attack;
    }

    public void setSkill(Skill skill) {
        this.skill = skill;
    }

    public Attack getAttack() {
        return attack;
    }

    public Skill getSkill() {
        return skill;
    }

    public void setReactiveShieldAttack(Attack reactiveShieldAttack) {
        this.reactiveShieldAttack = reactiveShieldAttack;
    }

    public Attack getReactiveShieldAttack() {
        return reactiveShieldAttack;
    }

    // Abstract actions

    public abstract void onAttack();

    public abstract void onSkill();

    public abstract void onHit();

    public abstract void update();

    // Position

    public double getPosX() {
        return posX;
    }

    public void setPosX(double posX) {
        this.posX = posX;
    }

    public double getPosY() {
        return posY;
    }

    public void setPosY(double posY) {
        this.posY = posY;
    }

    public void incrementX(double X) {
        this.posX += X;
    }

    public void incrementY(double Y) {
        this.posY += Y;
    }

    public double getDirection() {
        return direction;
    }

    public void setDirection(double direction) {
        this.direction = direction;
    }

    public double getVx() {
        return vx;
    }

    public void setVx(double vx) {
        this.vx = vx;
    }

    public double getVy() {
        return vy;
    }

    public void setVy(double vy) {
        this.vy = vy;
    }

    // State flags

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

    // Basic getters

    public int getId() {
        return id;
    }

    public boolean isAlly() {
        return ally;
    }

    public int getSpeed() {
        return speed;
    }

    public int getAttackCounter() {
        return attackCounter;
    }

    public double getDamageDealt() {
        return damageDealt;
    }

    public void setDamageDealt(double damageDealt) {
        this.damageDealt = damageDealt;
    }

    public int getReach() {
        return reach;
    }

    public void setReach(int reach) {
        this.reach = reach;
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

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public void clearInventory() {
        inventory.clear();
    }
}
