package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.impl.unit.GameUnit;

/**
 * Represents an object that can interact with a game unit.
 * <p>
 * Implementations decide whether interaction is possible and perform the
 * interaction action when requested.
 */
public interface Interactable {

    /**
     * Checks whether the given unit can interact with this object.
     *
     * @param unit unit trying to interact
     * @return {@code true} if interaction is possible
     */
    boolean canInteractWith(GameUnit unit);

    /**
     * Performs interaction with the given unit.
     *
     * @param unit unit interacting with this object
     * @return result of the interaction
     */
    InteractionResult onInteraction(GameUnit unit);
}
