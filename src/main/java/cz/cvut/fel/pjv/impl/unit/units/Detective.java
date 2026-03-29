package cz.cvut.fel.pjv.impl.unit.units;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.UnitHitBox;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.Dash;

public class Detective extends GameUnit {
  public double vy, vx;
  private boolean doubleHold = false;
  private boolean reactiveShield = false;

  public Detective(ImgId imgId, double x, double y) {
    super(imgId, true, 1, 1, 1, 1, 1, 1, new Attack(10, 1000, 10, 5), new Dash(70, 120), new UnitHitBox(30, 64, 64));
    this.vy = 0;
    this.vx = 0;
    this.setPosX(x);
    this.setPosY(y);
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
    this.getSkill().updateCD();
  }

  public double getVy() {
    return vy;
  }

  public void setVy(double vy) {
    this.vy = vy;
  }

  public double getVx() {
    return vx;
  }

  public void setVx(double vx) {
    this.vx = vx;
  }

  @Override
  public void onAttack() {
    this.getAttack().onAttack(this);
    if (doubleHold) {
      this.getAttack().onAttack(this);
    }
  }

  @Override
  public void onSkill() {
    this.getSkill().executeSkill(this);
  }

  @Override
  public void onHit() {
    this.setPosX(this.getPosX() - 50);
  }

  public boolean isDoubleHold() {
    return doubleHold;
  }

  public void setDoubleHold(boolean doubleHold) {
    this.doubleHold = doubleHold;
  }
}