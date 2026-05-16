package cz.cvut.fel.pjv.impl.unit.units.anim;

import cz.cvut.fel.pjv.impl.unit.units.GetAnimData;
import cz.cvut.fel.pjv.impl.unit.units.ImgSrcData;

public enum DetectiveAnim implements GetAnimData {
    POS_0(256,128,128,128),
    POS_1(0,0,128,128),
    POS_2(128,0,128,128),
    POS_3(256,0,128,128),
    POS_4(0,128,128,128),
    POS_5(128,128,128,128),
    SHOT_0(0,256,128,128),
    SHOT_1(128,256,128, 128),
    SHOT_2(256,256,128,128),
    HIT_0(0, 384, 128, 128),
    HIT_1(128, 384, 128, 128),
    HIT_2(256, 384, 128, 128),
    ;
    final double srcX, srcY, width, height;
    private final int posCount = 6, shootFrameCount = 3, hitFrameCount = 3;
    private final long MoveCoolDown = 150_000_000L, shootCoolDown = 120_000_000L, hitCoolDown = 900_000_000L;

    DetectiveAnim(double srcX, double srcY, double width, double height) {
        this.srcX = srcX;
        this.srcY = srcY;
        this.width = width;
        this.height = height;
    }


    @Override
    public ImgSrcData getMoveData(int state) {
        DetectiveAnim posData = DetectiveAnim.valueOf("POS_" + state % posCount);
        return new ImgSrcData(posData.srcX, posData.srcY, posData.width, posData.height);
    }

    @Override
    public ImgSrcData getShootData(int state) {
        DetectiveAnim posData = DetectiveAnim.valueOf("SHOT_" + state % shootFrameCount);
        return new ImgSrcData(posData.srcX, posData.srcY, posData.width, posData.height);
    }

    public ImgSrcData getHitData(int state) {
        DetectiveAnim posData = DetectiveAnim.valueOf("HIT_" + state % 3);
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
