package cz.cvut.fel.pjv.impl.unit.units.anim;

import cz.cvut.fel.pjv.impl.unit.units.GetAnimData;
import cz.cvut.fel.pjv.impl.unit.units.ImgSrcData;

/**
 * Animation source data for the detective unit.
 * <p>
 * Each enum value represents one rectangle in the detective sprite sheet.
 * The enum also provides movement, shooting, hit and death frame data
 * required by the rendering system.
 */
public enum DetectiveAnim implements GetAnimData {
    POS_0(256, 128, 128, 128),
    POS_1(0, 0, 128, 128),
    POS_2(128, 0, 128, 128),
    POS_3(256, 0, 128, 128),
    POS_4(0, 128, 128, 128),
    POS_5(128, 128, 128, 128),

    SHOT_0(0, 256, 128, 128),
    SHOT_1(128, 256, 128, 128),
    SHOT_2(256, 256, 128, 128),

    HIT_0(0, 384, 128, 128),
    HIT_1(128, 384, 128, 128),
    HIT_2(256, 384, 128, 128);

    final double srcX;
    final double srcY;
    final double width;
    final double height;

    private final int posCount = 6;
    private final int shootFrameCount = 3;
    private final int hitFrameCount = 3;

    private final long moveCoolDown = 150_000_000L;
    private final long shootCoolDown = 120_000_000L;
    private final long hitCoolDown = 900_000_000L;

    /**
     * Creates one animation frame source rectangle.
     *
     * @param srcX source x coordinate in the sprite sheet
     * @param srcY source y coordinate in the sprite sheet
     * @param width source rectangle width
     * @param height source rectangle height
     */
    DetectiveAnim(double srcX, double srcY, double width, double height) {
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
        DetectiveAnim posData = DetectiveAnim.valueOf("POS_" + state % posCount);
        return new ImgSrcData(posData.srcX, posData.srcY, posData.width, posData.height);
    }

    /**
     * Returns shooting animation frame data.
     *
     * @param state frame index
     * @return source data for the shooting frame
     */
    @Override
    public ImgSrcData getShootData(int state) {
        DetectiveAnim posData = DetectiveAnim.valueOf("SHOT_" + state % shootFrameCount);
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
        DetectiveAnim posData = DetectiveAnim.valueOf("HIT_" + state % hitFrameCount);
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
