package cz.cvut.fel.pjv.impl;

import java.nio.file.Path;
import java.nio.file.Paths;
import cz.cvut.fel.pjv.GraphicsModel.ImgId;

public class GameItem {
    public double posX, posY;
    public ImgId imgId;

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

    public void incrementX(double X) {
        this.posX += X;
    }

    public void incrementY(double Y) {
        this.posY += Y;
    }

    public double getWidth() {
        return imgId.getWidth();
    }

    public double getHeight() {
        return imgId.getHeight();
    }
}
