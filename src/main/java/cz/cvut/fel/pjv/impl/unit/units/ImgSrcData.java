package cz.cvut.fel.pjv.impl.unit.units;

/**
 * Stores source rectangle data for one sprite sheet frame.
 * <p>
 * This record defines the position and size of a frame inside a sprite sheet.
 * Rendering code uses these values to draw the correct part of the image.
 *
 * @param srcX source x coordinate in the sprite sheet
 * @param srcY source y coordinate in the sprite sheet
 * @param width source rectangle width
 * @param height source rectangle height
 */
public record ImgSrcData(double srcX, double srcY, double width, double height) {
    @Override
    public double srcX() {
        return srcX;
    }

    @Override
    public double srcY() {
        return srcY;
    }

    @Override
    public double width() {
        return width;
    }

    @Override
    public double height() {
        return height;
    }
}
