package cz.cvut.fel.pjv.impl.unit.ability;

import cz.cvut.fel.pjv.impl.items.ItemEffectManager;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.States;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;

public class FireBall extends Attack {
    private final int radius, radiusDamage;
    
    public FireBall(GameUnit user, int damage, int width, int cd, int radius, int radiusDamage, UnitManager unitManager) {
        super(user, damage, width, cd, unitManager);
        this.radius = radius;
        this.radiusDamage = radiusDamage;
    }

    public FireBall(GameUnit user, int damage, int width, int cd, int radius, int radiusDamage, UnitManager unitManager, ItemEffectManager itemEffectManager) {
        super(user, damage, width, cd, unitManager, itemEffectManager);
        this.radius = radius;
        this.radiusDamage = radiusDamage;
    }

    public FireBall(GameUnit user, Attacks attackData, UnitManager unitManager) {
        super(user, attackData.getDamage(), attackData.getWidth(), attackData.getCd(), unitManager);
        this.radius = attackData.getOption1();
        this.radiusDamage = attackData.getOption2();
    }

    public FireBall(GameUnit user, Attacks attackData, UnitManager unitManager, ItemEffectManager itemEffectManager) {
        super(user, attackData.getDamage(), attackData.getWidth(), attackData.getCd(), unitManager, itemEffectManager);
        this.radius = attackData.getOption1();
        this.radiusDamage = attackData.getOption2();
    }

    public int getRadius() {
        return radius;
    }

    public int getRadiusDamage() {
        return radiusDamage;
    }

    @Override
    public void onAttack() {
        if (CDTimer > 0) return;
        else CDTimer = CD;
        user.state.setState(States.SHOOTING);
        GameUnit[] unitsHurt = unitManager.unitsOnAttackLine(user);
        GameUnit hurtUnit = unitManager.findClosestToFromList(user, unitsHurt);
        if (hurtUnit == null) return;

        GameUnit[] unitsHutBlast = unitManager.findUnitsInRadius(
                hurtUnit.getPosX(),
                hurtUnit.getPosY(),
                this.radius
        );

        for (GameUnit unit : unitsHutBlast) {
            if (unit == hurtUnit) continue;
            if (unit.isAlly() == user.isAlly()) continue;

            unit.incrementHealthBy(radiusDamage);
            unit.onHit();
        }

        if (hurtUnit.isAlly() != user.isAlly()) {
            int finalDamage = getFinalDamage();

            hurtUnit.incrementHealthBy(finalDamage);
            hurtUnit.onHit();

            itemEffectManager.applyFragmentationEffect(user, hurtUnit, finalDamage);
            itemEffectManager.applyOnHitEffects(user, hurtUnit, finalDamage);
            itemEffectManager.applyQuantumOverloadBonus(user);

            user.incrementAttackCounter();
        }
    }
}
