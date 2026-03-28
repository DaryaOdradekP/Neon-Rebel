package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;

public class Detective extends GameUnit {
  public double vy, vx;

  public Detective(ImgId imgId, double x, double y) {
    super(imgId, true, 1, 1, 1, 1, 1, 1, new Attack(10, 10, 10), null, null);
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

  }

  @Override
  public void onHit() {

  }
}