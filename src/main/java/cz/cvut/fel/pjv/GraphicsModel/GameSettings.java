package cz.cvut.fel.pjv.GraphicsModel;

/**
 * Stores user-configurable game settings.
 * <p>
 * Currently this class controls whether interaction hints are displayed
 * during gameplay.
 */
public class GameSettings {
    private boolean interactionHintsEnabled = true;

    /**
     * Returns whether interaction hints are enabled.
     *
     * @return {@code true} if interaction hints should be shown
     */
    public boolean areInteractionHintsEnabled() {
        return interactionHintsEnabled;
    }

    /**
     * Switches interaction hints on or off.
     */
    public void toggleInteractionHints() {
        interactionHintsEnabled = !interactionHintsEnabled;
    }
}
