package cz.cvut.fel.pjv.impl.LevelObject;

public class Wall {
    private final int x1, x2;
    private final int y1, y2;
    private final int width;
    private final String img;
    private final boolean orientation;

    public Wall(int x1, int x2, int y1, int y2, int width, String img) {
        this.x1 = x1;
        this.x2 = x2;
        this.y1 = y1;
        this.y2 = y2;
        this.width = width;
        this.img = img;
        orientation = (y1 - y2) == 0;
    }

    public int getX1() {
        return x1;
    }

    public int getX2() {
        return x2;
    }

    public int getY1() {
        return y1;
    }

    public int getY2() {
        return y2;
    }

    public int getWidth() {
        return width;
    }

    public String getImg() {
        return img;
    }

    public boolean isOrientation() {
        return orientation;
    }
}
