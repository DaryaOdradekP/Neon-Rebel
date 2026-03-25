package cz.cvut.fel.pjv.impl.unit;

import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;

public abstract class GameUnit{
    public int posX, posY;

    private final boolean ally;
    private final int id;
    private int health, concentrationPoints, cpRegen;
    private int speed, reach;
    private int coins;
    private final Attack attack;
    private final Skill skill;
    private final UnitHitBox hitBox;
    public double direction;

    public GameUnit(boolean ally, int id, int health, int concentrationPoints, int speed, int reach, int coins, Attack attack, Skill skill, UnitHitBox hitBox) {
        this.ally = ally;
        this.id = id;
        this.health = health;
        this.concentrationPoints = concentrationPoints;
        this.speed = speed;
        this.reach = reach;
        this.coins = coins;
        this.attack = attack;
        this.skill = skill;
        this.hitBox = hitBox;
    }

    public int getHealth() {
        return health;
    }

    public void incrementHealthBy(int increment) {
        this.health -= increment;
    }

    public void incrementManaBy(int increment) {
        this.concentrationPoints -= increment;
    }

    public int getAttackDamage() {
        return attack.getDamage();
    }

    public UnitHitBox getHitBox() {
        return hitBox;
    }

    public Attack getAttack() {
        return attack;
    }

    public abstract void onAttack();

    public abstract void onHit();

    public int getPosX() {
        return posX;
    }

    public void setPosX(int posX) {
        this.posX = posX;
    }

    public int getPosY() {
        return posY;
    }

    public void setPosY(int posY) {
        this.posY = posY;
    }

    public double getDirection() {
        return direction;
    }

    public void setDirection(int direction) {
        this.direction = direction;
    }

    public int getId() {
        return id;
    }
}
