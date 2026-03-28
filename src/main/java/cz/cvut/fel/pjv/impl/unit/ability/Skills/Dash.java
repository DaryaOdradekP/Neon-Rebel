package cz.cvut.fel.pjv.impl.unit.ability.Skills;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;

public class Dash implements Skill {
    private final int dashDistance;
    private double CoursorX, CoursorY;

    public Dash(int dashDistance) {
        this.dashDistance = dashDistance;
    }


    @Override
    public void executeSkill(GameUnit unit) {
//        unit.setPosY(unit.getPosY() + dashDistance * Math.atan(unit.getDirection()) * (LevelUnitPositions.DirCond(unit, CoursorX, CoursorY) ? 1 : -1));
    }
}
