package cz.cvut.fel.pjv.GraphicsModel;

public class Model {
    private final Bgr bgr;
    private final Detective detective;
    private final double accY = 1;

    public Model(Bgr bgr, Detective detective) {
        this.bgr = bgr;
        this.detective = detective;
    }

    public void update() {
        bgr.update();
        detective.update();
    }

    public Drawable[] getDrawables() {
        return new Drawable[] {
                new Drawable(bgr.imgId,bgr.x,bgr.y),
                new Drawable(detective.imgId, detective.x, detective.y)
        };
    }
}
