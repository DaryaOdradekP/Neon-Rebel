package cz.cvut.fel.pjv.impl.unit.units.anim;

import cz.cvut.fel.pjv.impl.unit.units.GetAnimData;
import cz.cvut.fel.pjv.impl.unit.units.ImgSrcData;

public enum SageAnim implements GetAnimData {
    POS_0(0, 0, 100, 82),
    POS_1(100, 0, 100, 82),
    POS_2(200, 0, 100, 82),
    POS_3(0, 82, 100, 82),
    SHOT_0(100, 82 ,100, 82),
    SHOT_1(200, 82, 100, 82),
    SHOT_2(0, 164, 100, 82),
    HIT_0(100, 164, 100, 82),
    ;

    final double srcX, srcY, width, height;
    private final int posCount = 4, shootFrameCount = 3, hitFrameCount = 1;
    private final long MoveCoolDown = 150_000_000L, shootCoolDown = 60_000_000L, hitCoolDown = 300_000_000L;

    SageAnim(double srcX, double srcY, double width, double height) {
        this.srcX = srcX;
        this.srcY = srcY;
        this.width = width;
        this.height = height;
    }

    @Override
    public ImgSrcData getData(int state) {
        SageAnim posData = SageAnim.valueOf("POS_" + state % posCount);
        return new ImgSrcData(posData.srcX, posData.srcY, 100, 82);
    }

    @Override
    public ImgSrcData getShootData(int state) {
        SageAnim posData = SageAnim.valueOf("SHOT_" + state % shootFrameCount);
        return new ImgSrcData(posData.srcX, posData.srcY, posData.width, posData.height);
    }

    public ImgSrcData getHitData(int state) {
        SageAnim posData = SageAnim.valueOf("HIT_" + state % hitFrameCount);
        return new ImgSrcData(posData.srcX, posData.srcY, posData.width, posData.height);
    }

    //@Override
    public ImgSrcData getDeathFrame() {
        return new ImgSrcData(POS_0.srcX, POS_0.srcY, POS_0.width, POS_0.height);
    }


    @Override
    public long getCoolDown() {
        return MoveCoolDown;
    }

    public long getShootCoolDown() {
        return shootCoolDown;
    }

    @Override
    public long getHitCoolDown() {
        return hitCoolDown;
    }

    @Override
    public int getShootFrameCount() {
        return shootFrameCount;
    }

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
