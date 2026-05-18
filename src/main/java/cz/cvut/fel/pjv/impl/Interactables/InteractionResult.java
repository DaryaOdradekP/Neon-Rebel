package cz.cvut.fel.pjv.impl.Interactables;

/**
 * Represents the result of an interaction attempt.
 * <p>
 * Interaction results are used by interactable objects such as traders,
 * doors, item pickups and energy drink machines to describe whether the
 * interaction succeeded or why it failed.
 */
public enum InteractionResult {
    SUCCESS,
    NOT_ENOUGH_COINS,
    TOO_FAR,
    NO_ITEMS,
    INVALID_INDEX,
    ALREADY_OWNED,
    CANNOT_INTERACT
}
