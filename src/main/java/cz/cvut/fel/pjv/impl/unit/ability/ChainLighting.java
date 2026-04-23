package cz.cvut.fel.pjv.impl.unit.ability;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class ChainLighting extends Attack {
    private final int repeats;

    public ChainLighting(GameUnit user, int damage, int reach, int width, int repeats, int cd) {
        super(user, damage, reach, width, cd);
        this.repeats = repeats;
    }

    @Override
    public void onAttack() {
        if (CDTimer > 0) return;
        else CDTimer = CD;

        int finalDamage = getFinalDamage();

        GameUnit target = LevelUnitPositions.findClosetAlignmentUnit(user, !user.isAlly());
        if (target == null) {
            return;
        }

        target.incrementHealthBy(finalDamage);
        target.onHit();
        itemEffectManager.applyFragmentationEffect(user, target, finalDamage);
        itemEffectManager.applyOnHitEffects(user, target, finalDamage);
        itemEffectManager.applyQuantumOverloadBonus(user);

        for (int i = 0; i < repeats; i++) {
            target = LevelUnitPositions.findClosetAlignmentUnit(target, !user.isAlly());
            if (target == null) {
                break;
            }

            target.incrementHealthBy(finalDamage);
            target.onHit();
            itemEffectManager.applyFragmentationEffect(user, target, finalDamage);
            itemEffectManager.applyOnHitEffects(user, target, finalDamage);
            itemEffectManager.applyQuantumOverloadBonus(user);
        }

        user.incrementAttackCounter();
    }
}
