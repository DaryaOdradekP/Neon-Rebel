package cz.cvut.fel.pjv.impl.unit.units.anim;

import cz.cvut.fel.pjv.impl.unit.units.GetAnimData;
import cz.cvut.fel.pjv.impl.unit.units.ImgSrcData;

public enum BossAnim implements GetAnimData {
    POS_0(0,0,261,170),
    SHOT_0(261,0,261,170),
    SHOT_1(0,170,261,170),
    SHOT_2(261,170,261,170),
    SHOT_3(0,340,261,170),
    SHOT_4(0,340,261,170),
    SHOT_5(0,340,261,170),
    SHOT_6(0,340,261,170),
    DEATH(261,340,261,170)
    ;
    final double srcX, srcY, width, height;
    private final int posCount = 3, shootFrameCount = 7, hitFrameCount = 0;
    private final long MoveCoolDown = 120_000_000L, shootCoolDown = 120_000_000L, hitCoolDown = 300_000_000L;

    BossAnim(double srcX, double srcY, double width, double height) {
        this.srcX = srcX;
        this.srcY = srcY;
        this.width = width;
        this.height = height;
    }

    @Override
    public ImgSrcData getData(int state) {
        BossAnim posData = BossAnim.valueOf("POS_" + state % posCount);
        return new ImgSrcData(posData.srcX, posData.srcY, posData.width, posData.height);
    }

    @Override
    public ImgSrcData getShootData(int state) {
        BossAnim posData = BossAnim.valueOf("SHOT_" + state % shootFrameCount);
        return new ImgSrcData(posData.srcX, posData.srcY, posData.width, posData.height);
    }

    public ImgSrcData getHitData(int state) {
        return new ImgSrcData(POS_0.srcX, POS_0.srcY, POS_0.width, POS_0.height);
    }

    //@Override
    public ImgSrcData getDeathFrame() {
        return new ImgSrcData(DEATH.srcX, DEATH.srcY, DEATH.width, DEATH.height);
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
