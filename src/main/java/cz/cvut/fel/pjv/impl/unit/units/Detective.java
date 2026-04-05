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

  public Detective(ImgId imgId, double x, double y, int id) {
    super(imgId, true,  1, 1, 5, 1,  1, new UnitHitBox(30, 64, 64), id);
    this.vy = 0;
    this.vx = 0;
    this.setPosX(x);
    this.setPosY(y);
  }

  public void update() {
    if ((this.getPosY() >= 0 || vy >= 0) && (this.getPosY() <= 720 - imgId.getHeight() || vy <= 0)) {
      this.setPosY(this.getPosY() + (Math.abs(vx*vy) > this.getSpeed() ? vy/1.41 : vy));
    }
    if ((this.getPosX() >= 0 || vx >= 0) && (this.getPosX() <= 1010 - imgId.getWidth() || vx <= 0)) {
      this.setPosX(this.getPosX() + (Math.abs(vx*vy) > this.getSpeed() ? vx/1.41 : vx));
    }
    this.getSkill().updateCD();
    this.getAttack().updateCD();
    if (this.getReactiveShieldAttack() != null) {
      this.getReactiveShieldAttack().updateCD();
    }
  }

  @Override
  public void onAttack() {
    this.getAttack().onAttack();
    if (doubleHold) {
      this.getAttack().onAttack();
    }
  }

  @Override
  public void onSkill() {
    this.getSkill().executeSkill();
  }

  @Override
  public void onHit() {
    this.setPosX(this.getPosX() - 50);
    if (isReactiveShield()) {
      this.getReactiveShieldAttack().onAttack();
    }
  }

  public boolean isDoubleHold() {
    return doubleHold;
  }

  public void setDoubleHold(boolean doubleHold) {
    this.doubleHold = doubleHold;
  }
}