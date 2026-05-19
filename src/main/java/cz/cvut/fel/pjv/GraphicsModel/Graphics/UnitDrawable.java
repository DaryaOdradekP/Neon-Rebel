package cz.cvut.fel.pjv.GraphicsModel.Graphics;

import cz.cvut.fel.pjv.impl.unit.units.ImgSrcData;

/**
 * Represents a drawable unit with animation source data.
 * <p>
 * This record stores image id, position, rotation and sprite source data
 * used for rendering animated units.
 *
 * @param imgId image id used for rendering
 * @param x x coordinate where the unit should be drawn
 * @param y y coordinate where the unit should be drawn
 * @param rotation unit rotation in degrees
 * @param srcData sprite source data for the current animation frame
 */
public record UnitDrawable(ImgId imgId, double x, double y, double rotation, ImgSrcData srcData) {

    /**
     * Returns x coordinate of the sprite source rectangle.
     *
     * @return source x coordinate
     */
    public double srcX() {
        return srcData.srcX();
    }

    /**
     * Returns y coordinate of the sprite source rectangle.
     *
     * @return source y coordinate
     */
    public double srcY() {
        return srcData.srcY();
    }

    /**
     * Returns width of the sprite source rectangle.
     *
     * @return source width
     */
    public double width() {
        return srcData.width();
    }

    /**
     * Returns height of the sprite source rectangle.
     *
     * @return source height
     */
    public double height() {
        return srcData.height();
    }
}
