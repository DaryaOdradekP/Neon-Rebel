package cz.cvut.fel.pjv.impl.unit.units;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.unit.UnitHitBox;
import cz.cvut.fel.pjv.impl.unit.units.anim.*;

public enum Units {
    DETECTIVE(100, 100, 100, 100, 100, 500, 500, new UnitHitBox(30, 64, 64), ImgId.DETECTIVE, DetectiveAnim.POS_0),
    DR_WILLIAMS(200, 200, 100,100,  100, 500, 500, new UnitHitBox(30, 64, 64), ImgId.DETECTIVE, DetectiveAnim.POS_0),
    SECURITY(10, 10, 10,  100, 100, 3, 111, new UnitHitBox(30, 64, 64), ImgId.SECURITY, SecAnim.POS_0),
    OFFICER(10, 10, 10,  100,100, 3, 150, new UnitHitBox(30, 64, 64), ImgId.OFFICER, OfficerAnim.POS_0),
    CHIEF(10, 10, 10, 100,100, 500, 0, new UnitHitBox(30, 64, 64), ImgId.DETECTIVE, DetectiveAnim.POS_0),
    BOSS(100, 10, 10, 100, 100, 0, 500, new UnitHitBox(30, 64, 64), ImgId.BOSS, BossAnim.POS_0),
    ELDERLY_MAN(10, 0, 0, 0, 10, 2, 0, new UnitHitBox(100, 64, 64), ImgId.ELDERLY, ElderAnim.POS_0)
    ;

    private int health, concentrationPoints, cpRegen;
    private int maxHealth, maxCP;
    private int speed, reach;
    private final UnitHitBox hitBox;
    private final ImgId imgId;
    private final GetAnimData animData;

    Units(int health, int concentrationPoints, int cpRegen, int maxCP, int maxHealth, int speed, int reach, UnitHitBox hitBox, ImgId imgId, GetAnimData state) {
        this.health = health;
        this.concentrationPoints = concentrationPoints;
        this.cpRegen = cpRegen;
        this.maxCP = maxCP;
        this.maxHealth = maxHealth;
        this.speed = speed;
        this.reach = reach;
        this.hitBox = hitBox;
        this.imgId = imgId;
        this.animData = state;
    }

    public ImgId getImgId() {
        return imgId;
    }

    public int getMaxCP() {
        return maxCP;
    }

    public void setMaxCP(int maxCP) {
        this.maxCP = maxCP;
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

    public GetAnimData getAnimData() {
        return animData;
    }
}