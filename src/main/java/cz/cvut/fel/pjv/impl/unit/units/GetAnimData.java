package cz.cvut.fel.pjv.impl.unit.units;

public interface GetAnimData {
    public ImgSrcData getMoveData(int state);
    ImgSrcData getShootData(int state);
    public ImgSrcData getHitData(int state);
    ImgSrcData getDeathFrame();
    long getCoolDown();
    long getShootCoolDown();
    long getHitCoolDown();
    int getShootFrameCount();
    int getHitFrameCount();
}
