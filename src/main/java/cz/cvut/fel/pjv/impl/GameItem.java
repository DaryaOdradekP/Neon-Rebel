package cz.cvut.fel.pjv.impl;

public class GameItem {
    public int posX, posY;
    private final int width, height;

    public GameItem(int width, int height, int posY, int posX) {
        this.width = width;
        this.height = height;
        this.posY = posY;
        this.posX = posX;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
