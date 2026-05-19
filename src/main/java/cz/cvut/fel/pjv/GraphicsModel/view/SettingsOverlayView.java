package cz.cvut.fel.pjv.GraphicsModel.view;

import java.util.function.Supplier;

/**
 * Overlay view for changing game settings during gameplay.
 * <p>
 * This overlay is opened from the pause menu. It allows the player to enable
 * or disable interaction hints.
 */
public class SettingsOverlayView extends SettingsContentView {

    /**
     * Creates the in-game settings overlay.
     *
     * @param onToggleHints action used to toggle interaction hints
     * @param hintsEnabledSupplier supplier returning the current interaction hints state
     * @param onBack action used to return back to the pause menu
     */
    public SettingsOverlayView(Runnable onToggleHints,
                               Supplier<Boolean> hintsEnabledSupplier,
                               Runnable onBack) {
        super(onToggleHints, hintsEnabledSupplier, onBack);

        setStyle("-fx-background-color: rgba(0, 0, 0, 0.85);");
    }
}
