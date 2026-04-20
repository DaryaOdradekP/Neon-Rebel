package cz.cvut.fel.pjv.impl.utils;

public class Constants {
    public static double WINDOW_WIDTH = 1080;
    public static double WINDOW_HEIGHT = 720;
    private static double roomWidth = 500;
    private static double roomHeight = 500;
    private static double roomXmin = 290;
    private static double roomXmax = 790;
    private static double roomYmin = 110;
    private static double roomYmax = 610;

    private static double defaultX = 10;
    public static double getRoomXmin() {
        return roomXmin;
    }

    public static double getRoomXmax() {
        return roomXmax;
    }

    public static double getRoomYmin() {
        return roomYmin;
    }

    public static double getRoomYmax() {
        return roomYmax;
    }

    public static double getWindowWidth() {
        return WINDOW_WIDTH;
    }

    public static double getWindowHeight() {
        return WINDOW_HEIGHT;
    }


    public static double getRoomWidth() {
        return roomWidth;
    }

    public static void setRoomWidth(double roomWidth) {
        Constants.roomWidth = roomWidth;
        roomXmin = WINDOW_WIDTH/2 - roomWidth/2;
        roomXmax = WINDOW_WIDTH/2 + roomWidth/2;
    }

    public static double getRoomHeight() {
        return roomHeight;
    }

    public static void setRoomHeight(double roomHeight) {
        Constants.roomHeight = roomHeight;
        roomYmin = WINDOW_HEIGHT/2 - roomHeight/2;
        roomYmax = WINDOW_HEIGHT/2 + roomHeight/2;
    }
}
