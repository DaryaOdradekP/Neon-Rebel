package cz.cvut.fel.pjv.impl;

import java.nio.file.Path;
import java.nio.file.Paths;

public class GameItem {
    public double posX, posY;
    public double width, height;

    public GameItem(double posX, double posY, double width, double height) {
        this.posX = posX;
        this.posY = posY;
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

    public void incrementX(double X) {
        this.posX += X;
    }

    public void incrementY(double Y) {
        this.posY += Y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }
}
