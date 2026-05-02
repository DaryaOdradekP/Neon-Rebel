package cz.cvut.fel.pjv.GraphicsModel.controller;

public class Cursor {
    public static double X, Y;

    public static double getCursorX() {
        return X;
    }

    public static void setCursorX(double cursorX) {
        X = cursorX;
    }

    public static double getCursorY() {
        return Y;
    }

    public static void setCursorY(double cursorY) {
        Y = cursorY;
    }
}
