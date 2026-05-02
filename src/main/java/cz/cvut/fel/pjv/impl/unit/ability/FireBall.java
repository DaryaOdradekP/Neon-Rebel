package cz.cvut.fel.pjv.impl.unit.ability;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class FireBall extends Attack {
    private final int radius, radiusDamage;
    
    public FireBall(GameUnit user, int damage, int reach, int width, int cd, int radius, int radiusDamage) {
        super(user, damage, reach, width, cd);
        this.radius = radius;
        this.radiusDamage = radiusDamage;
    }

    public FireBall(GameUnit user, Attacks attackData) {
        super(user, attackData.getDamage(), attackData.getReach(), attackData.getWidth(), attackData.getCd());
        this.radius = attackData.getOption1();
        this.radiusDamage = attackData.getOption2();
    }

    @Override
    public void onAttack() {
        if (CDTimer > 0) return;
        else CDTimer = CD;

        GameUnit[] unitsHurt = LevelUnitPositions.unitsOnAttackLine(user);
        GameUnit hurtUnit = LevelUnitPositions.findClosestToFromList(user, unitsHurt);
        if (hurtUnit == null) return;

        GameUnit[] unitsHutBlast = LevelUnitPositions.findUnitsInRadius(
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
