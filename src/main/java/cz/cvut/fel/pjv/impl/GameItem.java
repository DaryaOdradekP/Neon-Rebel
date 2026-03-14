package cz.cvut.fel.pjv.impl;

import java.nio.file.Path;
import java.nio.file.Paths;

public class GameItem {
    public int posX, posY;
    private final int width, height;
    private final String imgFolder;
    private String image;

    public GameItem(int width, int height, int posY, int posX, String imgFolder) {
        this.width = width;
        this.height = height;
        this.posY = posY;
        this.posX = posX;
        this.imgFolder = imgFolder;
        this.image = (Paths.get(imgFolder).resolve("Initial.png")).toString();
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
