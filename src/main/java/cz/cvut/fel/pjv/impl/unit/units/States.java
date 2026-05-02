package cz.cvut.fel.pjv.impl.unit.units;

public enum States {
    IDLE(0),
    MOVING(1),
    SHOOTING(2),
    HIT(3),
    DYING(4),
    ;

    final int state;

    States(int state) {
        this.state = state;
    }
}
