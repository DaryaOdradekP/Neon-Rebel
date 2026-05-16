package cz.cvut.fel.pjv.impl.unit.ability;

import cz.cvut.fel.pjv.impl.items.ItemEffectManager;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.States;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;

public class ChainLighting extends Attack {
    private final int repeats;

    public ChainLighting(GameUnit user, int damage, int width, int repeats, int cd, UnitManager unitManager) {
        super(user, damage, width, cd, unitManager);
        this.repeats = repeats;
    }

    public ChainLighting(GameUnit user, int damage, int width, int repeats, int cd, UnitManager unitManager, ItemEffectManager itemEffectManager) {
        super(user, damage, width, cd, unitManager, itemEffectManager);
        this.repeats = repeats;
    }

    public ChainLighting(GameUnit user, Attacks attackData, UnitManager unitManager) {
        super(user, attackData.getDamage(), attackData.getWidth(), attackData.getCd(), unitManager);
        this.repeats = attackData.getOption1();
    }

    public ChainLighting(GameUnit user, Attacks attackData, UnitManager unitManager, ItemEffectManager itemEffectManager) {
        super(user, attackData.getDamage(), attackData.getWidth(), attackData.getCd(), unitManager, itemEffectManager);
        this.repeats = attackData.getOption1();
    }

    public int getRepeats() {
        return repeats;
    }

    @Override
    public void onAttack() {
        if (CDTimer > 0) return;
        else CDTimer = CD;
        user.state.setState(States.SHOOTING);
        int finalDamage = getFinalDamage();

        GameUnit target = unitManager.findClosetAlignmentUnit(user, !user.isAlly());
        if (target == null) {
            return;
        }

        // first target
        target.incrementHealthBy(finalDamage);
        target.onHit();

        itemEffectManager.applyFragmentationEffect(user, target, finalDamage);
        itemEffectManager.applyOnHitEffects(user, target, finalDamage);

        // chain targets
        for (int i = 0; i < repeats; i++) {
            target = unitManager.findClosetAlignmentUnit(target, !user.isAlly());

            if (target == null) {
                break;
            }

            target.incrementHealthBy(finalDamage);
            target.onHit();

            itemEffectManager.applyFragmentationEffect(user, target, finalDamage);
            itemEffectManager.applyOnHitEffects(user, target, finalDamage);
        }

        // apply once per cast
        itemEffectManager.applyQuantumOverloadBonus(user);
        user.incrementAttackCounter();
    }
}
