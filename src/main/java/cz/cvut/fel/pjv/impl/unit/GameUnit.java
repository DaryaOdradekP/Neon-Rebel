package cz.cvut.fel.pjv.impl.unit;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;
import cz.cvut.fel.pjv.impl.items.Inventory;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import cz.cvut.fel.pjv.utils.Constants;

import java.util.EnumSet;
import java.util.Set;

public class GameUnit extends GameItem {
    //
    protected double vx, vy;
    public double direction;
    private final double sqrt2 = Math.sqrt(2);
    // Identity
    private final boolean ally;
    private final int id;

    // Stats
    private int health;
    private int concentrationPoints;
    private int maxCP;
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
                    int concentrationPoints, int maxCP, int speed, int reach,
                    UnitHitBox hitBox, int id, double posX, double posY) {
        super(posX, posY, imgId);
        this.ally = ally;
        this.id = id;
        this.health = health;
        this.maxHealth = maxHealth;
        this.concentrationPoints = concentrationPoints;
        this.maxCP = maxCP;
        this.speed = speed;
        this.reach = reach;
        this.coins = 0;
        this.hitBox = hitBox;
    }

    public GameUnit(double posX, double posY, boolean ally, int id, Units unitData) {
        super(posX, posY, unitData.getImgId());
        this.ally = ally;
        this.id = id;
        this.health = unitData.getHealth();
        this.maxHealth = unitData.getMaxHealth();
        this.concentrationPoints = unitData.getConcentrationPoints();
        this.maxCP = unitData.getMaxCP();
        this.speed = unitData.getSpeed();
        this.reach = unitData.getReach();
        this.coins = 0;
        this.hitBox = unitData.getHitBox();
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
        if (doubleHold) {
            this.getAttack().onAttack();
        }
    };

    public void onSkill() {
        this.getSkill().executeSkill();
    }

    public void onHit() {
        // hit effect
        if (reactiveShield) {
            this.reactiveShieldAttack.onAttack();
        }
    };

    public void update() {
        double actVx = Math.abs(vx * vy) > this.speed ? vx/sqrt2 : vx;
        double actVy = Math.abs(vx * vy) > this.speed ? vy/sqrt2 : vy;

        posX += posX >= Constants.getRoomXmin() ? (posX <= Constants.getRoomXmax() ? actVx : (actVx <= 0 ? actVx : 0))
                : (actVx >= 0 ? actVx : 0);
        posY += posY >= Constants.getRoomYmin() ? (posY <= Constants.getRoomYmax()? actVy : (actVy <= 0 ? actVy : 0))
                : (actVy >= 0 ? actVy : 0);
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
