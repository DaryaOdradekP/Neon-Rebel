package cz.cvut.fel.pjv.impl.unit;

import cz.cvut.fel.pjv.GraphicsModel.Graphics.ImgId;
import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.items.Inventory;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemEffectManager;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;
import cz.cvut.fel.pjv.impl.unit.units.States;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import cz.cvut.fel.pjv.impl.unit.units.anim.DetectiveAnim;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import cz.cvut.fel.pjv.impl.utils.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;
import java.util.Set;

/**
 * Represents one active unit in the game.
 * <p>
 * A game unit can be a player or an enemy. It stores movement data, identity,
 * combat abilities, hitbox, stats, inventory, progress and active effects.
 * The unit also updates its position, cooldowns and item-related effects.
 */
public class GameUnit extends GameItem {
    private static final Logger log = LoggerFactory.getLogger(GameUnit.class);
    private static final double SQRT_2 = Math.sqrt(2);

    private double vx;
    private double vy;
    private double direction;

    public final UnitState state;

    private final boolean ally;
    private final int id;

    private Attack attack;
    private Skill skill;
    private Attack reactiveShieldAttack;
    private final UnitHitBox hitBox;
    private GameUnit lastDamageDealer;

    private final UnitProgress unitProgress = new UnitProgress();
    private final UnitInventoryData inventoryData = new UnitInventoryData();
    private final UnitStats stats;
    private final UnitEffects effects;
    private final ItemEffectManager itemEffectManager;

    /**
     * Creates a unit from explicit unit parameters.
     *
     * @param imgId image id used for rendering
     * @param ally whether the unit is allied with the player
     * @param health initial health
     * @param maxHealth maximum health
     * @param concentrationPoints initial concentration points
     * @param speed movement speed
     * @param reach attack reach
     * @param hitBox unit hitbox
     * @param id unique unit id
     * @param posX initial x position
     * @param posY initial y position
     */
    public GameUnit(ImgId imgId,
                    boolean ally,
                    int health,
                    int maxHealth,
                    int concentrationPoints,
                    int speed,
                    int reach,
                    UnitHitBox hitBox,
                    int id,
                    double posX,
                    double posY) {
        this(
                imgId,
                ally,
                health,
                maxHealth,
                concentrationPoints,
                speed,
                reach,
                hitBox,
                id,
                posX,
                posY,
                new ItemEffectManager(new UnitManager())
        );
    }

    /**
     * Creates a unit from explicit unit parameters and a shared item effect manager.
     *
     * @param imgId image id used for rendering
     * @param ally whether the unit is allied with the player
     * @param health initial health
     * @param maxHealth maximum health
     * @param concentrationPoints initial concentration points
     * @param speed movement speed
     * @param reach attack reach
     * @param hitBox unit hitbox
     * @param id unique unit id
     * @param posX initial x position
     * @param posY initial y position
     * @param itemEffectManager manager used to apply item effects
     */
    public GameUnit(ImgId imgId,
                    boolean ally,
                    int health,
                    int maxHealth,
                    int concentrationPoints,
                    int speed,
                    int reach,
                    UnitHitBox hitBox,
                    int id,
                    double posX,
                    double posY,
                    ItemEffectManager itemEffectManager) {
        super(posX, posY, imgId);
        this.itemEffectManager = Objects.requireNonNull(itemEffectManager, "itemEffectManager");
        this.effects = new UnitEffects(this.itemEffectManager);
        this.ally = ally;
        this.id = id;
        this.hitBox = hitBox;
        this.stats = new UnitStats(health, maxHealth, concentrationPoints, speed, reach, 0);
        this.state = new UnitState(DetectiveAnim.POS_0);
    }

    /**
     * Creates a unit from predefined unit data.
     *
     * @param posX initial x position
     * @param posY initial y position
     * @param ally whether the unit is allied with the player
     * @param id unique unit id
     * @param unitData predefined unit data
     */
    public GameUnit(double posX, double posY, boolean ally, int id, Units unitData) {
        this(posX, posY, ally, id, unitData, new ItemEffectManager(new UnitManager()));
    }

    /**
     * Creates a unit from predefined unit data and a shared item effect manager.
     *
     * @param posX initial x position
     * @param posY initial y position
     * @param ally whether the unit is allied with the player
     * @param id unique unit id
     * @param unitData predefined unit data
     * @param itemEffectManager manager used to apply item effects
     */
    public GameUnit(double posX,
                    double posY,
                    boolean ally,
                    int id,
                    Units unitData,
                    ItemEffectManager itemEffectManager) {
        super(posX, posY, unitData.getImgId());
        this.itemEffectManager = Objects.requireNonNull(itemEffectManager, "itemEffectManager");
        this.effects = new UnitEffects(this.itemEffectManager);
        this.ally = ally;
        this.id = id;
        this.hitBox = unitData.getHitBox();
        this.stats = new UnitStats(
                unitData.getHealth(),
                unitData.getMaxHealth(),
                unitData.getConcentrationPoints(),
                unitData.getSpeed(),
                unitData.getReach(),
                0
        );
        direction = Math.PI / 2;
        state = new UnitState(unitData.getAnimData());
    }

    /**
     * Returns unique unit id.
     *
     * @return unit id
     */
    public int getId() {
        return id;
    }

    /**
     * Returns whether this unit is allied with the player.
     *
     * @return {@code true} if the unit is an ally
     */
    public boolean isAlly() {
        return ally;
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

    public double getDirection() {
        return direction;
    }

    public void setDirection(double direction) {
        this.direction = direction;
    }

    public int getHealth() {
        return stats.getHealth();
    }

    public int getMaxHealth() {
        return stats.getMaxHealth();
    }

    public int getCoins() {
        return stats.getCoins();
    }

    public int getConcentrationPoints() {
        return stats.getConcentrationPoints();
    }

    public int getMaxConcentrationPoints() {
        return stats.getMaxConcentrationPoints();
    }

    public int getSpeed() {
        return stats.getSpeed();
    }

    public int getReach() {
        return stats.getReach();
    }

    public void setHealth(int health) {
        stats.setHealth(health);
    }

    public void setMaxHealth(int maxHealth) {
        stats.setMaxHealth(maxHealth);
    }

    public void setConcentrationPoints(int concentrationPoints) {
        stats.setConcentrationPoints(concentrationPoints);
    }

    public void setMaxConcentrationPoints(int maxConcentrationPoints) {
        stats.setMaxConcentrationPoints(maxConcentrationPoints);
    }

    public void setCoins(int coins) {
        stats.setCoins(coins);
    }

    public void setSpeed(int speed) {
        stats.setSpeed(speed);
    }

    public void setReach(int reach) {
        stats.setReach(reach);
    }

    public boolean hasEnoughCoins(int amount) {
        return stats.hasEnoughCoins(amount);
    }

    public void spendCoins(int amount) {
        stats.spendCoins(amount);
    }

    public void addCoins(int amount) {
        stats.addCoins(amount);

        if (amount > 0) {
            unitProgress.setTotalGoldCollected(unitProgress.getTotalGoldCollected() + amount);
        }
    }

    public void heal(int amount) {
        stats.heal(amount);
    }

    public void increaseMaxHealth(int amount) {
        stats.increaseMaxHealth(amount);
    }

    /**
     * Applies health change to this unit.
     * <p>
     * If the unit is invulnerable, the change is ignored. If the unit reaches
     * zero health, item effects can try to trigger auto-defibrillator behavior.
     *
     * @param increment damage or health change value passed to stats
     */
    public void incrementHealthBy(int increment) {
        incrementHealthBy(increment, null);
    }

    public void incrementHealthBy(int increment, GameUnit damageDealer) {
        if (isInvulnerable()) {
            return;
        }

        if (damageDealer != null && damageDealer != this && damageDealer.isAlly() != isAlly()) {
            lastDamageDealer = damageDealer;
        }

        stats.takeDamage(increment);

        if (getHealth() <= 0) {
            itemEffectManager.tryTriggerAutoDefibrillator(this);
        }
    }

    public void incrementManaBy(int increment) {
        stats.spendMana(increment);
    }

    public Inventory getInventory() {
        return inventoryData.getInventory();
    }

    public boolean addItemToInventory(Item item) {
        return inventoryData.addItemToInventory(item);
    }

    public boolean removeItemFromInventory(ItemType itemType) {
        return inventoryData.removeItemFromInventory(itemType);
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

    public void clearInventory() {
        inventoryData.clearInventory();
    }

    public Attack getAttack() {
        return attack;
    }

    public void setAttack(Attack attack) {
        this.attack = attack;
    }

    public Skill getSkill() {
        return skill;
    }

    public void setSkill(Skill skill) {
        this.skill = skill;
    }

    public GameUnit getLastDamageDealer() {
        return lastDamageDealer;
    }

    public Attack getReactiveShieldAttack() {
        return reactiveShieldAttack;
    }

    public void setReactiveShieldAttack(Attack reactiveShieldAttack) {
        this.reactiveShieldAttack = reactiveShieldAttack;
    }

    public UnitHitBox getHitBox() {
        return hitBox;
    }

    public int getAttackDamage() {
        return attack != null ? attack.getDamage() : 0;
    }

    /**
     * Executes the unit's current attack if one is assigned.
     */
    public void onAttack() {
        if (attack != null) {
            attack.onAttack();
            if (isDoubleHold() && attack.getCDTimer() <= 0) {
                attack.setCDTimer(0); // Reload
                attack.onAttack();
            }
        }
    }

    /**
     * Executes the unit's current skill if one is assigned.
     */
    public void onSkill() {
        if (skill != null) {
            skill.executeSkill();
        }
    }

    /**
     * Changes the unit animation state to hit and triggers reactive shield attack if active.
     */
    public void onHit() {
        state.setState(States.HIT);
        log.debug("HP left {}", stats.getHealth());

        if (isReactiveShield()) {
            reactiveShieldAttack.onAttack();
        }
    }

    @Override
    public double getWidth() {
        return state.animDat.getData(0).width();
    }

    @Override
    public double getHeight() {
        return state.animDat.getData(0).height();
    }

    /**
     * Updates unit position, clamps it inside the current room and updates effects and cooldowns.
     */
    public void update() {
        double actVx = Math.abs(vx * vy) > getSpeed() ? vx / SQRT_2 : vx;
        double actVy = Math.abs(vx * vy) > getSpeed() ? vy / SQRT_2 : vy;

        posX += actVx;
        posY += actVy;

        double unitWidth = getWidth();
        double unitHeight = getHeight();

        posX = Math.max(0, Math.min(posX, Constants.getRoomWidth() - unitWidth));
        posY = Math.max(0, Math.min(posY, Constants.getRoomHeight() - unitHeight));

        effects.update(this);

        if (skill != null) {
            skill.updateCD();
        }

        if (attack != null) {
            attack.updateCD();
        }
    }

    /**
     * Updates attack and skill cooldowns without moving the unit.
     */
    public void updateCd() {
        if (skill != null) {
            skill.updateCD();
        }

        if (attack != null) {
            attack.updateCD();
        }
    }

    public int getPrevState() {
        return state.StateId;
    }

    public void setPrevState(int prevState) {
        this.state.StateId = prevState;
    }

    public int getAttackCounter() {
        return effects.getAttackCounter();
    }

    public void incrementAttackCounter() {
        effects.incrementAttackCounter();
    }

    public boolean isDoubleHold() {
        return effects.isDoubleHold();
    }

    public void setDoubleHold(boolean doubleHold) {
        effects.setDoubleHold(doubleHold);
    }

    public boolean isReactiveShield() {
        return effects.isReactiveShield();
    }

    public void setReactiveShield(boolean reactiveShield) {
        effects.setReactiveShield(reactiveShield);
    }

    public boolean isInvulnerable() {
        return effects.isInvulnerable();
    }

    public void setInvulnerabilityTimer(int invulnerabilityTimer) {
        effects.setInvulnerabilityTimer(invulnerabilityTimer);
    }

    public boolean isAutoDefibrillatorUsed() {
        return effects.isAutoDefibrillatorUsed();
    }

    public void setAutoDefibrillatorUsed(boolean used) {
        effects.setAutoDefibrillatorUsed(used);
    }

    public void applySlow(double multiplier, int duration) {
        effects.applySlow(this, multiplier, duration);
    }

    public double getDamageDealt() {
        return unitProgress.getDamageDealt();
    }

    public void setDamageDealt(double damageDealt) {
        unitProgress.setDamageDealt(damageDealt);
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
}
