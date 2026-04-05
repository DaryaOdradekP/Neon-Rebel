package cz.cvut.fel.pjv.impl.unit.units;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.UnitHitBox;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;

import java.nio.file.Path;

public class Officer extends GameUnit {

    public Officer(ImgId imgId, double x, double y, int id) {
        super(imgId, false, 10, 0, 3,  1,500, new UnitHitBox(30, 64, 64), id);
        this.setPosY(y);
        this.setPosX(x);
        this.vx = 0;
        this.vy = 0;
        this.setAttack(new Attack(this, 10, 500, 50, 3600));
    }

    @Override
    public void onAttack() {
        this.getAttack().onAttack();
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
        if ((this.getPosY() >= 0 || vy >= 0) && (this.getPosY() <= 720 - imgId.getHeight() || vy <= 0)) {
            this.setPosY(this.getPosY() + (Math.abs(vx*vy) > this.getSpeed() ? vy/1.41 : vy));
        }
        if ((this.getPosX() >= 0 || vx >= 0) && (this.getPosX() <= 1010 - imgId.getWidth() || vx <= 0)) {
            this.setPosX(this.getPosX() + (Math.abs(vx*vy) > this.getSpeed() ? vx/1.41 : vx));
        }
        this.getAttack().updateCD();
    }
}
