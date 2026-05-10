package cz.cvut.fel.pjv.impl.unit.ability.Skills;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Dash implements Skill {
    private static final Logger log = LoggerFactory.getLogger(Dash.class);
    private final int dashDistance;
    private final int cPointsNeed = 2;
    private double CoursorX, CoursorY;
    private final int CD;
    public int CDTimer = 0;
    private final GameUnit unit;

    public Dash(GameUnit user, int dashDistance, int cd) {
        this.unit = user;
        this.dashDistance = dashDistance;
        CD = cd;
    }


    @Override
    public void executeSkill() {
        if (CDTimer > 0 || unit.getConcentrationPoints() < cPointsNeed){
            log.info("CPoints: {}. CD: {}", unit.getConcentrationPoints(), CDTimer);
            return;
        }
        else CDTimer = CD;
        unit.setConcentrationPoints(unit.getConcentrationPoints() - cPointsNeed);

        double xIncrement = dashDistance * Math.cos(unit.getDirection());
        double yIncrement = dashDistance * Math.sin(unit.getDirection());

        unit.incrementX(xIncrement);
        unit.incrementY(yIncrement);
    }

    @Override
    public void updateCD() {
        if (CDTimer > 0) this.CDTimer--;
    }
}
