package cz.cvut.fel.pjv.impl.unit.units;

/**
 * Provides sprite source data and animation timing for a unit.
 * <p>
 * Implementations define frame data for movement, shooting, hit and death
 * animations together with cooldowns and frame counts used by rendering logic.
 */
public interface GetAnimData {

    /**
     * Returns source data for a regular animation frame.
     *
     * @param state animation frame index
     * @return sprite source data
     */
    ImgSrcData getData(int state);

    /**
     * Returns source data for a shooting animation frame.
     *
     * @param state animation frame index
     * @return shooting sprite source data
     */
    ImgSrcData getShootData(int state);

    /**
     * Returns source data for a hit animation frame.
     *
     * @param state animation frame index
     * @return hit sprite source data
     */
    ImgSrcData getHitData(int state);

    /**
     * Returns source data for the death animation frame.
     *
     * @return death frame source data
     */
    ImgSrcData getDeathFrame();

    /**
     * Returns cooldown between regular animation frames.
     *
     * @return movement animation cooldown
     */
    long getCoolDown();

    /**
     * Returns cooldown between shooting animation frames.
     *
     * @return shooting animation cooldown
     */
    long getShootCoolDown();

    /**
     * Returns cooldown between hit animation frames.
     *
     * @return hit animation cooldown
     */
    long getHitCoolDown();

    /**
     * Returns number of shooting animation frames.
     *
     * @return shooting frame count
     */
    int getShootFrameCount();

    /**
     * Returns number of hit animation frames.
     *
     * @return hit frame count
     */
    int getHitFrameCount();
}
