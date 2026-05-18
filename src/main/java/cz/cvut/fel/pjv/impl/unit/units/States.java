package cz.cvut.fel.pjv.impl.unit.units;

/**
 * Represents possible animation and behavior states of a game unit.
 * <p>
 * Each state has a numeric code that can be used for serialization,
 * networking or restoring state from saved data.
 */
public enum States {
    IDLE(0),
    MOVING(1),
    SHOOTING(2),
    HIT(3),
    DYING(4);

    private final int state;

    /**
     * Creates a unit state with a numeric code.
     *
     * @param state numeric state code
     */
    States(int state) {
        this.state = state;
    }

    /**
     * Returns the numeric code of this state.
     *
     * @return state code
     */
    public int getCode() {
        return state;
    }

    /**
     * Finds a state by its numeric code.
     *
     * @param code numeric state code
     * @return matching state
     * @throws IllegalArgumentException if no state has the given code
     */
    public static States fromCode(int code) {
        for (States state : values()) {
            if (state.state == code) {
                return state;
            }
        }

        throw new IllegalArgumentException("Unknown States code: " + code);
    }
}
