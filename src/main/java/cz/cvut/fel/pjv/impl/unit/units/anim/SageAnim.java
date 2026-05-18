package cz.cvut.fel.pjv.impl.unit.units.anim;

import cz.cvut.fel.pjv.impl.unit.units.GetAnimData;
import cz.cvut.fel.pjv.impl.unit.units.ImgSrcData;

/**
 * Animation source data for the Dr. Williams unit.
 * <p>
 * Each enum value represents one rectangle in the Dr. Williams sprite sheet.
 * The enum provides movement, shooting, hit and death frame data required
 * by the rendering system.
 */
public enum SageAnim implements GetAnimData {
    POS_0(0, 0, 100, 82),
    POS_1(100, 0, 100, 82),
    POS_2(200, 0, 100, 82),
    POS_3(0, 82, 100, 82),

    SHOT_0(100, 82, 100, 82),
    SHOT_1(200, 82, 100, 82),
    SHOT_2(0, 164, 100, 82),

    HIT_0(100, 164, 100, 82);

    final double srcX;
    final double srcY;
    final double width;
    final double height;

    private final int posCount = 4;
    private final int shootFrameCount = 3;
    private final int hitFrameCount = 1;

    private final long moveCoolDown = 150_000_000L;
    private final long shootCoolDown = 60_000_000L;
    private final long hitCoolDown = 300_000_000L;

    /**
     * Creates one animation frame source rectangle.
     *
     * @param srcX source x coordinate in the sprite sheet
     * @param srcY source y coordinate in the sprite sheet
     * @param width source rectangle width
     * @param height source rectangle height
     */
    SageAnim(double srcX, double srcY, double width, double height) {
        this.srcX = srcX;
        this.srcY = srcY;
        this.width = width;
        this.height = height;
    }

    /**
     * Returns movement animation frame data.
     *
     * @param state frame index
     * @return source data for the movement frame
     */
    @Override
    public ImgSrcData getData(int state) {
        SageAnim posData = SageAnim.valueOf("POS_" + state % posCount);
        return new ImgSrcData(posData.srcX, posData.srcY, 100, 82);
    }

    /**
     * Returns shooting animation frame data.
     *
     * @param state frame index
     * @return source data for the shooting frame
     */
    @Override
    public ImgSrcData getShootData(int state) {
        SageAnim posData = SageAnim.valueOf("SHOT_" + state % shootFrameCount);
        return new ImgSrcData(posData.srcX, posData.srcY, posData.width, posData.height);
    }

    /**
     * Returns hit animation frame data.
     *
     * @param state frame index
     * @return source data for the hit frame
     */
    @Override
    public ImgSrcData getHitData(int state) {
        SageAnim posData = SageAnim.valueOf("HIT_" + state % hitFrameCount);
        return new ImgSrcData(posData.srcX, posData.srcY, posData.width, posData.height);
    }

    /**
     * Returns death frame data.
     *
     * @return source data for the death frame
     */
    @Override
    public ImgSrcData getDeathFrame() {
        return new ImgSrcData(POS_0.srcX, POS_0.srcY, POS_0.width, POS_0.height);
    }

    /**
     * Returns movement animation cooldown.
     *
     * @return movement cooldown in nanoseconds
     */
    @Override
    public long getCoolDown() {
        return moveCoolDown;
    }

    /**
     * Returns shooting animation cooldown.
     *
     * @return shooting cooldown in nanoseconds
     */
    @Override
    public long getShootCoolDown() {
        return shootCoolDown;
    }

    /**
     * Returns hit animation cooldown.
     *
     * @return hit cooldown in nanoseconds
     */
    @Override
    public long getHitCoolDown() {
        return hitCoolDown;
    }

    /**
     * Returns shooting animation frame count.
     *
     * @return number of shooting frames
     */
    @Override
    public int getShootFrameCount() {
        return shootFrameCount;
    }

    /**
     * Returns hit animation frame count.
     *
     * @return number of hit frames
     */
    @Override
    public int getHitFrameCount() {
        return hitFrameCount;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }
}
