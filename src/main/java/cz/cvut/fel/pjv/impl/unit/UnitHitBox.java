package cz.cvut.fel.pjv.impl.unit;

public class UnitHitBox {
    private final int radius, xOffset, yOffset;

    public UnitHitBox(int radius, int xOffset, int yOffset) {
        this.radius = radius;
        this.xOffset = xOffset;
        this.yOffset = yOffset;
    }

    public int getRadius() {
        return radius;
    }

    public int getxOffset() {
        return xOffset;
    }

    public int getyOffset() {
        return yOffset;
    }
}
