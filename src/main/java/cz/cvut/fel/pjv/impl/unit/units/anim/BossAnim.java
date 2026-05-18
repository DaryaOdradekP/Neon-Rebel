package cz.cvut.fel.pjv.impl.unit.units.anim;

import cz.cvut.fel.pjv.impl.unit.units.GetAnimData;
import cz.cvut.fel.pjv.impl.unit.units.ImgSrcData;

/**
 * Animation source data for the boss unit.
 * <p>
 * Each enum value represents one rectangle in the boss sprite sheet.
 * The enum provides movement, shooting, hit and death frame data required
 * by the rendering system.
 */
public enum BossAnim implements GetAnimData {
    POS_0(0, 0, 261, 170),

    SHOT_0(261, 0, 261, 170),
    SHOT_1(0, 170, 261, 170),
    SHOT_2(261, 170, 261, 170),
    SHOT_3(0, 340, 261, 170),
    SHOT_4(0, 340, 261, 170),
    SHOT_5(0, 340, 261, 170),
    SHOT_6(0, 340, 261, 170),

    DEATH(261, 340, 261, 170);

    final double srcX;
    final double srcY;
    final double width;
    final double height;

    private final int posCount = 1;
    private final int shootFrameCount = 7;
    private final int hitFrameCount = 0;

    private final long moveCoolDown = 120_000_000L;
    private final long shootCoolDown = 120_000_000L;
    private final long hitCoolDown = 300_000_000L;

    /**
     * Creates one animation frame source rectangle.
     *
     * @param srcX source x coordinate in the sprite sheet
     * @param srcY source y coordinate in the sprite sheet
     * @param width source rectangle width
     * @param height source rectangle height
     */
    BossAnim(double srcX, double srcY, double width, double height) {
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
        BossAnim posData = BossAnim.valueOf("POS_" + state % posCount);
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
        BossAnim posData = BossAnim.valueOf("SHOT_" + state % shootFrameCount);
        return new ImgSrcData(posData.srcX, posData.srcY, posData.width, posData.height);
    }

    /**
     * Returns hit animation frame data.
     * <p>
     * Boss currently has no separate hit animation, so the first regular frame
     * is used as fallback.
     *
     * @param state frame index
     * @return source data for the hit frame fallback
     */
    @Override
    public ImgSrcData getHitData(int state) {
        return new ImgSrcData(POS_0.srcX, POS_0.srcY, POS_0.width, POS_0.height);
    }

    /**
     * Returns death frame data.
     *
     * @return source data for the death frame
     */
    @Override
    public ImgSrcData getDeathFrame() {
        return new ImgSrcData(DEATH.srcX, DEATH.srcY, DEATH.width, DEATH.height);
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
