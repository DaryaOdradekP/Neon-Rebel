package cz.cvut.fel.pjv.GraphicsModel;

public class Bgr extends Sprite {

  public Bgr(ImgId imgId, double x, double y) {
    super(imgId, x, y);
  }

  public void update() {
    x += vx;
    if (x <= - imgId.getWidth() / 2) {
      x = 0;
    }
  }
}
