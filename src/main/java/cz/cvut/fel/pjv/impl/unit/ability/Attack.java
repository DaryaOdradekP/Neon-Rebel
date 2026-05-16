package cz.cvut.fel.pjv.impl.unit.ability;

import cz.cvut.fel.pjv.impl.items.ItemEffectManager;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.States;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;

public class Attack {
    protected final int damage,  width, CD;
    protected final GameUnit user;
    protected double CDTimer = 0;
    protected final UnitManager unitManager;

    protected final ItemEffectManager itemEffectManager;

    public Attack(GameUnit user, int damage, int width, int cd, UnitManager unitManager) {
        this(user, damage, width, cd, unitManager, new ItemEffectManager(unitManager));
    }

    public Attack(GameUnit user, int damage, int width, int cd, UnitManager unitManager, ItemEffectManager itemEffectManager) {
        this.user = user;
        this.damage = damage;
        this.width = width;
        this.CD = cd;
        this.unitManager = unitManager;
        this.itemEffectManager = itemEffectManager;
    }

    public Attack(GameUnit user, Attacks attackData, UnitManager unitManager) {
        this(user, attackData, unitManager, new ItemEffectManager(unitManager));
    }

    public Attack(GameUnit user, Attacks attackData, UnitManager unitManager, ItemEffectManager itemEffectManager) {
        this.user = user;
        this.damage = attackData.getDamage();
        this.width = attackData.getWidth();
        this.CD = attackData.getCd();
        this.unitManager = unitManager;
        this.itemEffectManager = itemEffectManager;
    }

    public int getDamage() {
        return damage;
    }


    public int getWidth() {
        return width;
    }

    public int getCD() {
        return CD;
    }

    public double getCDTimer() {
        return CDTimer;
    }

    public void onAttack() {
        if (CDTimer > 0) {
            return;
        }
        user.state.setState(States.SHOOTING);
        CDTimer = CD;
        user.state.setState(States.SHOOTING);
        GameUnit[] unitsHurt = unitManager.unitsOnAttackLine(user);
        int finalDamage = getFinalDamage();

        boolean hitEnemy = false;

        for (GameUnit target : unitsHurt) {
            if (target.isAlly() == user.isAlly()) {
                continue;
            }

            hitEnemy = true;

            target.incrementHealthBy(finalDamage);
            target.onHit();

            itemEffectManager.applyFragmentationEffect(user, target, finalDamage);
            itemEffectManager.applyOnHitEffects(user, target, finalDamage);
        }

        if (hitEnemy) {
            itemEffectManager.applyQuantumOverloadBonus(user);
            user.incrementAttackCounter();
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
