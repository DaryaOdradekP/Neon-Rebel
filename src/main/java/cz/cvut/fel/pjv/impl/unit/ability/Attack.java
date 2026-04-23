package cz.cvut.fel.pjv.impl.unit.ability;

import cz.cvut.fel.pjv.impl.items.ItemEffectManager;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class Attack {
    protected final int damage, reach, width, CD;
    protected final GameUnit user;
    protected double CDTimer = 0;

    protected final ItemEffectManager itemEffectManager = new ItemEffectManager();

    public Attack(GameUnit user, int damage, int reach, int width, int cd) {
        this.user = user;
        this.damage = damage;
        this.reach = reach;
        this.width = width;
        CD = cd;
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

    public double getCDTimer() {
        return CDTimer;
    }

    public void onAttack() {
        if (CDTimer > 0) return;
        else CDTimer = CD;

        System.out.println("launch");

        GameUnit[] unitsHurt = LevelUnitPositions.unitsOnAttackLine(user);
        int finalDamage = getFinalDamage();

        for (GameUnit target : unitsHurt) {
            if (target.isAlly() != user.isAlly()) {

                target.incrementHealthBy(finalDamage);
                target.onHit();

                itemEffectManager.applyFragmentationEffect(user, target, finalDamage);
                itemEffectManager.applyOnHitEffects(user, target, finalDamage);
            }
        }

        if (unitsHurt.length != 0) {
            itemEffectManager.applyQuantumOverloadBonus(user);
            user.incrementAttackCounter();
            System.out.println("hit!");
        }
    }

    protected int getFinalDamage() {
        int modifiedDamage = itemEffectManager.getModifiedAttackDamage(user);
        double condenserMultiplier = itemEffectManager.getEnergyCondenserMultiplier(user);
        return (int) Math.round(modifiedDamage * condenserMultiplier);
    }

    public void updateCD() {
        if (CDTimer > 0) {
            CDTimer -= itemEffectManager.getAttackSpeedMultiplier(user);
            if (CDTimer < 0) {
                CDTimer = 0;
            }
        }
    }
}
