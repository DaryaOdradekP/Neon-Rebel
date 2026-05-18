package cz.cvut.fel.pjv.impl.unit;

/**
 * Represents a circular hitbox of a game unit.
 * <p>
 * The hitbox is defined by its radius and offsets from the unit position.
 * It is used for collision, attack range and interaction calculations.
 */
public class UnitHitBox {
    private final int radius;
    private final int xOffset;
    private final int yOffset;

    /**
     * Creates a unit hitbox.
     *
     * @param radius hitbox radius
     * @param xOffset x offset from the unit position
     * @param yOffset y offset from the unit position
     */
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
