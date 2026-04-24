package cz.cvut.fel.pjv.impl.unit.ability;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class   Attack {
    protected final int damage, reach, width, CD;
    protected final GameUnit user;
    protected int CDTimer = 0;
    private static final Logger logger = LoggerFactory.getLogger(Attack.class);

    public Attack(GameUnit user, int damage, int reach, int width, int cd) {
        this.user = user;
        this.damage = damage;
        this.reach = reach;
        this.width = width;
        this.CD = cd;
    }

    public Attack(GameUnit user, Attacks attackData) {
        this.user = user;
        this.damage = attackData.getDamage();
        this.reach = attackData.getReach();
        this.width = attackData.getWidth();
        this.CD = attackData.getCd();
    }

    public int getDamage() {
        return damage;
    }

    public int getReach() {
        return reach;
    }

    public int getWidth() {
        return width;
    }

    public void onAttack() {
        if (CDTimer > 0) return;
        else CDTimer = CD;
        GameUnit[] unitsHurt = LevelUnitPositions.unitsOnAttackLine(user);
        for (GameUnit target : unitsHurt) {
            if (target.isAlly() != user.isAlly()) {
                target.incrementHealthBy(damage);
                target.onHit();
                logger.info("Unit with id: {} was hit a now his position is {} {}", target.getId(), target.posX, target.posY);
            }
        }
        logger.info("{} units hit", unitsHurt.length);
//        LevelUnitPositions.updateUnitStatus();
    }

    public void updateCD() {
        if (CDTimer > 0) this.CDTimer--;
    }
}
