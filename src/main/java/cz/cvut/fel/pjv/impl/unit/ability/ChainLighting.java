package cz.cvut.fel.pjv.impl.unit.ability;

import cz.cvut.fel.pjv.impl.unit.GameUnit;

public class ChainLighting extends Attack {
    public ChainLighting(GameUnit user, int damage, int reach, int width, int cd) {
        super(user, damage, reach, width, cd);
    }

    @Override
    public void onAttack(GameUnit unit) {
        
    }
}
