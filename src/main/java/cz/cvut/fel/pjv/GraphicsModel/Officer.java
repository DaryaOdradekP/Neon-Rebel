package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.UnitHitBox;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;

public class Officer extends GameUnit {

    public Officer(ImgId imgId, double x, double y, int id) {
        super(imgId, false, id, 10, 0, 0, 0, 0, null, null, new UnitHitBox(30, 64, 64));
        this.setPosY(y);
        this.setPosX(x);
        this.vx = 0;
        this.vy = 0;
    }

    @Override
    public void onAttack() {

    }

    @Override
    public void onSkill() {

    }

    @Override
    public void onHit() {
        System.out.println("GGGGG");
        this.setPosX(this.getPosX() - 50);
    }


    public void update() {
        if (Math.abs(vx*vy) == 25) {
            vy/=1.41;
            vx/=1.41;
        }
        if ((this.getPosY() >= 0 || vy >= 0) && (this.getPosY() <= 720 - imgId.getHeight() || vy <= 0)) {
            this.setPosY(this.getPosY() + vy);
        }
        if ((this.getPosX() >= 0 || vx >= 0) && (this.getPosX() <= 1010 - imgId.getWidth() || vx <= 0)) {
            this.setPosX(this.getPosX() + vx);
        }
    }
}
