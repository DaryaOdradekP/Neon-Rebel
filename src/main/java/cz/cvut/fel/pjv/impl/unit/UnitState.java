package cz.cvut.fel.pjv.impl.unit;

import cz.cvut.fel.pjv.impl.unit.units.GetAnimData;
import cz.cvut.fel.pjv.impl.unit.units.ImgSrcData;
import cz.cvut.fel.pjv.impl.unit.units.States;

public class UnitState {
    public int StateId = 0;
    public final GetAnimData animDat;
    public long prevAnimTick = 0;
    public States state = States.IDLE;
    public States prevState = States.IDLE;

    public UnitState(GetAnimData animDat) {
        this.animDat = animDat;
    }

    public void setState(States state) {
        if (state != this.state) {
            StateId = 0;
        }
        this.state = state;
    }

    public ImgSrcData getSrcData() {
        ImgSrcData ret;
        switch (state) {
            case States.MOVING -> ret = animDat.getMoveData(StateId);
            case States.SHOOTING -> ret = animDat.getShootData(StateId);
            case States.HIT -> ret = animDat.getHitData(StateId);
            default -> ret = animDat.getMoveData(0);
        }
        return ret;
    }

    public void setPrevState(States prevState) {
        this.prevState = prevState;
    }
}
