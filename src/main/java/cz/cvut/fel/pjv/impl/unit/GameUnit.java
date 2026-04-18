package cz.cvut.fel.pjv.impl.unit;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;
import cz.cvut.fel.pjv.impl.items.Inventory;
import cz.cvut.fel.pjv.impl.unit.units.Units;

import java.util.Set;

public abstract class GameUnit extends GameItem {
    //
    protected double vx, vy;
    public double direction;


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

    private final UnitProgress unitProgress = new UnitProgress();
    private final UnitInventoryData inventoryData = new UnitInventoryData();

    public GameUnit(ImgId imgId, boolean ally, int health, int maxHealth,
                    int concentrationPoints, int speed, int reach,
                    UnitHitBox hitBox, int id, double posX, double posY) {
        super(posX, posY, imgId);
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

    public GameUnit(double posX, double posY, ImgId imgId, boolean ally, int id, Units unitData) {
        super(posX, posY, imgId);
        this.ally = ally;
        this.id = id;
        this.health = unitData.getHealth();
        this.maxHealth = unitData.getMaxHealth();
        this.concentrationPoints = unitData.getConcentrationPoints();
        this.speed = unitData.getSpeed();
        this.reach = unitData.getReach();
        this.coins = 0;
        this.hitBox = unitData.getHitBox();
    }

    // Inventory

    public Inventory getInventory() {
        return inventoryData.getInventory();
    }

    public boolean addItemToInventory(Item item) {
        return inventoryData.addItemToInventory(item);
    }

    public boolean hasItem(ItemType itemType) {
        return inventoryData.hasItem(itemType);
    }

    public int countItem(ItemType itemType) {
        return inventoryData.countItem(itemType);
    }

    public boolean hasCollectedItem(ItemType itemType) {
        return inventoryData.hasCollectedItem(itemType);
    }

    public void registerCollectedItem(ItemType itemType) {
        inventoryData.registerCollectedItem(itemType);
    }

    public Set<ItemType> getCollectedItemTypes() {
        return inventoryData.getCollectedItemTypes();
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

    public void onAttack() {
        this.getAttack().onAttack();
    };

    public void onSkill() {
        this.getSkill().executeSkill();
    }

    public void onHit() {

    };

    public void update() {

    };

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
        return unitProgress.getDamageDealt();
    }

    public void setDamageDealt(double damageDealt) {
        unitProgress.setDamageDealt(damageDealt);
    }

    public int getReach() {
        return reach;
    }

    public void setReach(int reach) {
        this.reach = reach;
    }

    public double getManaAccumulated() {
        return unitProgress.getManaAccumulated();
    }

    public void setManaAccumulated(double manaAccumulated) {
        unitProgress.setManaAccumulated(manaAccumulated);
    }

    public int getTotalGoldCollected() {
        return unitProgress.getTotalGoldCollected();
    }

    public void setTotalGoldCollected(int totalGoldCollected) {
        unitProgress.setTotalGoldCollected(totalGoldCollected);
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public void clearInventory() {
        inventoryData.clearInventory();
    }
}
