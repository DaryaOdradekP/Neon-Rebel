package cz.cvut.fel.pjv.GraphicsModel.Graphics;

/**
 * Represents a drawable object in the game world.
 * <p>
 * This record stores the image identifier and position where the image
 * should be rendered.
 *
 * @param imgId image id used for rendering
 * @param x x coordinate where the image should be drawn
 * @param y y coordinate where the image should be drawn
 */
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
