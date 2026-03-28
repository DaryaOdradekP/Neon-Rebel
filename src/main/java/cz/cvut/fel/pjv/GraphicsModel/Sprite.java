package cz.cvut.fel.pjv.GraphicsModel;

public class Sprite {
    protected final ImgId imgId;
    protected double x, y;
    protected double vx, vy;

    public Sprite(ImgId imgId, double x, double y) {
        this.imgId = imgId;
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }
}