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

    @Override
    public void onAttack() {
        System.out.println("launch");
        GameUnit[] unitsHurt = LevelUnitPositions.unitsOnAttackLine(user);
        GameUnit hurtUnit = LevelUnitPositions.findClosestToFromList(user, unitsHurt);
        hurtUnit.incrementHealthBy(damage);
        GameUnit[] unitsHutBlast = LevelUnitPositions.findUnitsInRadius(user.getPosX(), user.getPosY(), this.radius);
        for (GameUnit unit : unitsHutBlast) {
            unit.incrementHealthBy(radiusDamage);
        }
    }
}
