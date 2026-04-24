package cz.cvut.fel.pjv.impl.unit.ability;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class ChainLighting extends Attack {
    private final int repeats;

    public ChainLighting(GameUnit user, int damage, int reach, int width, int repeats,  int cd) {
        super(user, damage, reach, width, cd);
        this.repeats = repeats;
    }
    public ChainLighting(GameUnit user, Attacks attackData) {
        super(user, attackData.getDamage(), attackData.getReach(), attackData.getWidth(), attackData.getCd());
        this.repeats = attackData.getOption1();
    }

    @Override
    public void onAttack() {
        if (CDTimer > 0) return;
        else CDTimer = CD;
        GameUnit target = LevelUnitPositions.findClosetAlignmentUnit(user, !user.isAlly());
        target.incrementHealthBy(damage);
        target.onHit();

        for (int i = 0; i < repeats; i++) {
            target = LevelUnitPositions.findClosetAlignmentUnit(target, !user.isAlly());
            target.incrementHealthBy(damage);
            target.onHit();
        }
//        LevelUnitPositions.updateUnitStatus();
    }
}
