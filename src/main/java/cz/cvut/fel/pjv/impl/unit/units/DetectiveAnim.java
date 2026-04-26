package cz.cvut.fel.pjv.impl.unit.units;

public enum DetectiveAnim implements GetAnimData{
    POS_0(256,128,128,128),
    POS_1(0,0,128,128),
    POS_2(128,0,128,128),
    POS_3(256,0,128,128),
    POS_4(0,128,128,128),
    POS_5(128,128,128,128),
    SHOT_0(0,256,128,128),
    SHOT_1(128,256,128, 128),
    SHOT_2(256,256,128,128),
    ;
    final double srcX, srcY, width, height;
    private final int posCount = 6, shootFrameCount = 3;
    private final long MoveCoolDown = 150_000_000L, shootCoolDown = 60_000_000L;

    DetectiveAnim(double srcX, double srcY, double width, double height) {
        this.srcX = srcX;
        this.srcY = srcY;
        this.width = width;
        this.height = height;
    }

    @Override
    public ImgSrcData getData(int state) {
        DetectiveAnim posData = DetectiveAnim.valueOf("POS_" + state % posCount);
        return new ImgSrcData(posData.srcX, posData.srcY, posData.width, posData.height);
    }

    @Override
    public ImgSrcData getShootData(int pos) {
        DetectiveAnim posData = DetectiveAnim.valueOf("SHOT_" + pos % shootFrameCount);
        return new ImgSrcData(posData.srcX, posData.srcY, posData.width, posData.height);
    }


    @Override
    public long getCoolDown() {
        return MoveCoolDown;
    }

    public long getShootCoolDown() {
        return shootCoolDown;
    }

    @Override
    public int getShootFrameCount() {
        return shootFrameCount;
    }


    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }
}
