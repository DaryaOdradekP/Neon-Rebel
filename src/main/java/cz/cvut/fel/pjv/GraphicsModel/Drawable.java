package cz.cvut.fel.pjv.GraphicsModel;

public record Drawable(ImgId imgId, double x, double y) {
    @Override
    public ImgId imgId() {
        return imgId;
    }

    @Override
    public double x() {
        return x;
    }

    @Override
    public double y() {
        return y;
    }

}
