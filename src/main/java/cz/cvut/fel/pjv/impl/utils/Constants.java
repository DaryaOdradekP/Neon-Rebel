package cz.cvut.fel.pjv.impl.utils;

public class Constants {
    private static double windowWidth = 1080;
    private static double windowHeight = 720;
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
        return windowWidth;
    }

    public static double getWindowHeight() {
        return windowHeight;
    }


    public static double getRoomWidth() {
        return roomWidth;
    }

    public static void setRoomWidth(double roomWidth) {
        Constants.roomWidth = roomWidth;
        roomXmin = windowWidth/2 - roomWidth/2;
        roomXmax = windowWidth/2 + roomWidth/2;
    }

    public static double getRoomHeight() {
        return roomHeight;
    }

    public static void setRoomHeight(double roomHeight) {
        Constants.roomHeight = roomHeight;
        roomYmin = windowHeight/2 - roomHeight/2;
        roomYmax = windowHeight/2 + roomHeight/2;
    }
}
