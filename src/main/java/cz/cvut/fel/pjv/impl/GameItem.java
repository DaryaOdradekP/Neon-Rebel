package cz.cvut.fel.pjv.impl;

import cz.cvut.fel.pjv.GraphicsModel.Graphics.ImgId;

/**
 * Base class for drawable game objects.
 * <p>
 * This class stores object position and image id. Width and height are taken
 * from the assigned {@link ImgId}.
 */
public class GameItem {
    public double posX;
    public double posY;
    public ImgId imgId;

    /**
     * Creates a game item at the given position.
     *
     * @param posX initial x position
     * @param posY initial y position
     * @param imgId image id used for rendering this item
     */
    public GameItem(double posX, double posY, ImgId imgId) {
        this.posX = posX;
        this.posY = posY;
        this.imgId = imgId;
    }

    public double getPosX() {
        return posX;
    }

    public void setPosX(double posX) {
        this.posX = posX;
    }

    public double getPosY() {
        return posY;
    }

    public void setPosY(double posY) {
        this.posY = posY;
    }

    /**
     * Moves the item along the x axis.
     *
     * @param x x coordinate increment
     */
    public void incrementX(double x) {
        this.posX += x;
    }

    /**
     * Moves the item along the y axis.
     *
     * @param y y coordinate increment
     */
    public void incrementY(double y) {
        this.posY += y;
    }

    public double getWidth() {
        return imgId.getWidth();
    }

    public double getHeight() {
        return imgId.getHeight();
    }
}
