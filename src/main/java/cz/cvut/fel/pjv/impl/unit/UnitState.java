package cz.cvut.fel.pjv.impl.unit;

import cz.cvut.fel.pjv.impl.unit.units.GetAnimData;
import cz.cvut.fel.pjv.impl.unit.units.ImgSrcData;
import cz.cvut.fel.pjv.impl.unit.units.States;

/**
 * Stores current animation state of a game unit.
 * <p>
 * This class tracks the current state, previous state, current animation frame
 * and timestamp of the previous animation update. It also selects the correct
 * sprite source data for rendering.
 */
public class UnitState {
    public int StateId = 0;
    public final GetAnimData animDat;
    public long prevAnimTick = 0;
    public States state = States.IDLE;
    public States prevState = States.IDLE;

    /**
     * Creates unit state with animation data provider.
     *
     * @param animDat animation data provider for this unit
     */
    public UnitState(GetAnimData animDat) {
        this.animDat = animDat;
    }

    /**
     * Changes current unit state.
     * <p>
     * If the new state differs from the current one, animation frame index
     * is reset to the first frame.
     *
     * @param state new unit state
     */
    public void setState(States state) {
        if (state != this.state) {
            StateId = 0;
        }

        this.state = state;
    }

    /**
     * Returns sprite source data for the current animation state.
     *
     * @return source data used for rendering the current animation frame
     */
    public ImgSrcData getSrcData() {
        return switch (state) {
            case MOVING -> animDat.getData(StateId);
            case SHOOTING -> animDat.getShootData(StateId);
            case HIT -> animDat.getHitData(StateId);
            default -> animDat.getData(0);
        };
    }

    /**
     * Sets previous unit state.
     *
     * @param prevState previous unit state
     */
    public void setPrevState(States prevState) {
        this.prevState = prevState;
    }
}
