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
    private final GameUnit user;

    public Dash(GameUnit user, int dashDistance, int cd) {
        this.user = user;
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
        user.setConcentrationPoints(user.getConcentrationPoints() - cPointsNeed);

        double xIncrement = dashDistance * Math.cos(user.getDirection());
        double yIncrement = dashDistance * Math.sin(user.getDirection());

        user.incrementX(xIncrement);
        user.incrementY(yIncrement);
    }

    @Override
    public int getSkillTargetId() {
        return this.user.getId();
    }

    @Override
    public void updateCD() {
        if (CDTimer > 0) this.CDTimer--;
    }

    public int getDashDistance() {
        return dashDistance;
    }

    public int getCD() {
        return CD;
    }
}
