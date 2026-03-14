package cz.cvut.fel.pjv.impl.unit.ability.Skills;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class Dash implements Skill {
    private final int dashDistance;

    public Dash(int dashDistance) {
        this.dashDistance = dashDistance;
    }


    @Override
    public void executeSkill(GameUnit unit) {
        //Move in the unit direction by dashDistance
    }
}
