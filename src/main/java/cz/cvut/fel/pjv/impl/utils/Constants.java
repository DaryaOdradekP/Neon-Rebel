package cz.cvut.fel.pjv.impl.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Constants {
    public static double WINDOW_WIDTH = 1080;
    public static double WINDOW_HEIGHT = 700;
    private static double roomWidth = 500;
    private static double roomHeight = 500;
    private static double roomXmin = 290;
    private static double roomXmax = 790;
    private static double roomYmin = 110;
    private static double roomYmax = 610;
    public static final int OBJECT_SIZE = 64;
    private static final Logger logger = LoggerFactory.getLogger(Constants.class);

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
        logger.info("Room width was set to " + roomWidth + "Xmin and Xmax are now " + roomXmin + " " + roomXmax);
    }

    public static double getRoomHeight() {
        return roomHeight;
    }

    public static void setRoomHeight(double roomHeight) {
        Constants.roomHeight = roomHeight;
        roomYmin = WINDOW_HEIGHT/2 - roomHeight/2;
        roomYmax = WINDOW_HEIGHT/2 + roomHeight/2;
        logger.info("Room height was set to " + roomHeight + "Ymin and Ymax are now " + roomYmin + " " + roomYmax);
    }
}
