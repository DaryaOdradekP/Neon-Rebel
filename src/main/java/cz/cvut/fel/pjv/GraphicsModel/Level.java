package cz.cvut.fel.pjv.GraphicsModel;

public class Level extends Sprite {

  public Level(ImgId imgId, double x, double y) {
    super(imgId, x, y);
  }

  public void update() {
    x += vx;
    if (x <= - imgId.getWidth() / 2) {
      x = 0;
    }
  }
}
