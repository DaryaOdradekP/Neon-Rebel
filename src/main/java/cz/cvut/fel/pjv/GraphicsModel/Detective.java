package cz.cvut.fel.pjv.GraphicsModel;

public class Detective extends Sprite {
  public double vy, vx;

  public Detective(ImgId imgId, double x, double y) {
    super(imgId, x, y);
    this.vy = 0;
    this.vx = 0;
  }

  public void update() {
    if (Math.abs(vx*vy) == 25) {
      vy/=1.41;
      vx/=1.41;
    }
    if ((y >= 0 || vy >= 0) && (y <= 720 - imgId.getHeight() || vy <= 0)) {
      y += vy;
    }
    if ((x >= 0 || vx >= 0) && (x <= 1010 - imgId.getWidth() || vx <= 0)) {
      x += vx;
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
}