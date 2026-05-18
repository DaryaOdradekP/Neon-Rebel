package cz.cvut.fel.pjv.GraphicsModel.controller;

/**
 * Stores the current mouse cursor position inside the game room.
 * <p>
 * Coordinates are stored relative to the room, not necessarily relative to
 * the whole application window.
 */
public class Cursor {
    private static double cursorX;
    private static double cursorY;

    private Cursor() {
        // Utility class.
    }

    /**
     * Returns current cursor x coordinate.
     *
     * @return cursor x coordinate
     */
    public static double getCursorX() {
        return cursorX;
    }

    /**
     * Sets current cursor x coordinate.
     *
     * @param cursorX new cursor x coordinate
     */
    public static void setCursorX(double cursorX) {
        Cursor.cursorX = cursorX;
    }

    /**
     * Returns current cursor y coordinate.
     *
     * @return cursor y coordinate
     */
    public static double getCursorY() {
        return cursorY;
    }

    /**
     * Sets current cursor y coordinate.
     *
     * @param cursorY new cursor y coordinate
     */
    public static void setCursorY(double cursorY) {
        Cursor.cursorY = cursorY;
    }
}
