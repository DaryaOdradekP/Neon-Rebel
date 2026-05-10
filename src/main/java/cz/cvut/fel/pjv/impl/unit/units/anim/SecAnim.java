package cz.cvut.fel.pjv.impl.unit.units.anim;

import cz.cvut.fel.pjv.impl.unit.units.GetAnimData;
import cz.cvut.fel.pjv.impl.unit.units.ImgSrcData;

public enum SecAnim implements GetAnimData {
    POS_0(0,0,160,111),
    POS_1(160,0,160,111),
    POS_2(320,0,160,111),
    POS_3(0,111,160,111),
    POS_4(160,111,160,111),
    POS_5(320,111,160,111),
    POS_6(0,222,160,111),
    POS_7(160,222,160,111),
    SHOT_0(320,222,160,111),
    SHOT_1(0,333,160, 111),
    SHOT_2(160,333,160,111),
    SHOT_3(320,333,160,111),
    ;
    final double srcX, srcY, width, height;
    private final int posCount = 8, shootFrameCount = 4, hitFrameCount = 0;
    private final long MoveCoolDown = 120_000_000L, shootCoolDown = 120_000_000L, hitCoolDown = 300_000_000L;

    SecAnim(double srcX, double srcY, double width, double height) {
        this.srcX = srcX;
        this.srcY = srcY;
        this.width = width;
        this.height = height;
    }

    @Override
    public ImgSrcData getData(int state) {
        SecAnim posData = SecAnim.valueOf("POS_" + state % posCount);
        return new ImgSrcData(posData.srcX, posData.srcY, posData.width, posData.height);
    }

    @Override
    public ImgSrcData getShootData(int state) {
        SecAnim posData = SecAnim.valueOf("SHOT_" + state % shootFrameCount);
        return new ImgSrcData(posData.srcX, posData.srcY, posData.width, posData.height);
    }

    public ImgSrcData getHitData(int state) {
        return new ImgSrcData(POS_0.srcX, POS_0.srcY, POS_0.width, POS_0.height);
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
