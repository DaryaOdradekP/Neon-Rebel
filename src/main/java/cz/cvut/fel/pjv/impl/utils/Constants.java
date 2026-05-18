package cz.cvut.fel.pjv.impl.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Stores global game constants and current room boundaries.
 * <p>
 * The class keeps window size, object size and calculated room coordinates.
 * Room boundaries are recalculated whenever room width or height changes.
 */
public class Constants {
    public static double WINDOW_WIDTH = 1080;
    public static double WINDOW_HEIGHT = 700;
    public static final int OBJECT_SIZE = 64;

    public static final int STARTING_COINS = 7;
    public static final int ENEMY_KILL_REWARD = 3;
    public static final int BOSS_KILL_REWARD = 20;

    private static double roomWidth = 500;
    private static double roomHeight = 500;
    private static double roomXmin = 290;
    private static double roomXmax = 790;
    private static double roomYmin = 110;
    private static double roomYmax = 610;

    private static final Logger logger = LoggerFactory.getLogger(Constants.class);

    private Constants() {
        // Utility class.
    }

    /**
     * Returns the minimum x coordinate of the current room.
     *
     * @return room minimum x coordinate
     */
    public static double getRoomXmin() {
        return roomXmin;
    }

    /**
     * Returns the maximum x coordinate of the current room.
     *
     * @return room maximum x coordinate
     */
    public static double getRoomXmax() {
        return roomXmax;
    }

    /**
     * Returns the minimum y coordinate of the current room.
     *
     * @return room minimum y coordinate
     */
    public static double getRoomYmin() {
        return roomYmin;
    }

    /**
     * Returns the maximum y coordinate of the current room.
     *
     * @return room maximum y coordinate
     */
    public static double getRoomYmax() {
        return roomYmax;
    }

    /**
     * Returns current window width.
     *
     * @return window width
     */
    public static double getWindowWidth() {
        return WINDOW_WIDTH;
    }

    /**
     * Returns current window height.
     *
     * @return window height
     */
    public static double getWindowHeight() {
        return WINDOW_HEIGHT;
    }

    /**
     * Returns current room width.
     *
     * @return room width
     */
    public static double getRoomWidth() {
        return roomWidth;
    }

    /**
     * Sets room width and recalculates horizontal room boundaries.
     *
     * @param roomWidth new room width
     */
    public static void setRoomWidth(double roomWidth) {
        Constants.roomWidth = roomWidth;
        roomXmin = WINDOW_WIDTH / 2 - roomWidth / 2;
        roomXmax = WINDOW_WIDTH / 2 + roomWidth / 2;

        logger.info("Room width was set to {}. Xmin and Xmax are now {} {}", roomWidth, roomXmin, roomXmax);
    }

    /**
     * Returns current room height.
     *
     * @return room height
     */
    public static double getRoomHeight() {
        return roomHeight;
    }

    /**
     * Sets room height and recalculates vertical room boundaries.
     *
     * @param roomHeight new room height
     */
    public static void setRoomHeight(double roomHeight) {
        Constants.roomHeight = roomHeight;
        roomYmin = WINDOW_HEIGHT / 2 - roomHeight / 2;
        roomYmax = WINDOW_HEIGHT / 2 + roomHeight / 2;

        logger.info("Room height was set to {}. Ymin and Ymax are now {} {}", roomHeight, roomYmin, roomYmax);
    }
}
