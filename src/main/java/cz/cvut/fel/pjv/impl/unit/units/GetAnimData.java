package cz.cvut.fel.pjv.impl.unit.units;

public interface GetAnimData {
    public ImgSrcData getData(int state);
    ImgSrcData getShootData(int pos);
    long getCoolDown();
    long getShootCoolDown();
    int getShootFrameCount();
}
