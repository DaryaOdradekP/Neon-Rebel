package cz.cvut.fel.pjv.impl.unit;

import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;

public class TestUnit extends GameUnit {

    public TestUnit(boolean ally, int id, int health, int maxHealth, int concentrationPoints,
                    int speed, int reach, int coins, Attack attack, Skill skill, UnitHitBox hitBox) {
        super(ally, id, health, maxHealth, concentrationPoints, speed, reach, coins, attack, skill, hitBox);
    }

    @Override
    public void onHit() {
    }

    @Override
    public void onAttack() {
    }
}
