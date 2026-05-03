package cz.cvut.fel.pjv.impl.unit.units;

public enum States {
    IDLE(0),
    MOVING(1),
    SHOOTING(2),
    HIT(3),
    DYING(4),
    ;

    private final int state;

    States(int state) {
        this.state = state;
    }

    public int getCode() {
        return state;
    }

    public static States fromCode(int code) {
        for (States s : values()) {
            if (s.state == code) {
                return s;
            }
        }
        throw new IllegalArgumentException("Unknown States code: " + code);
    }
}
