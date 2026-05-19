package cz.cvut.fel.pjv.GraphicsModel.view;

/**
 * Overlay view that displays gameplay controls during the game.
 * <p>
 * This overlay is opened from the pause menu and shows the basic keyboard
 * and mouse controls used by the player.
 */
public class ControlsOverlayView extends ControlsContentView {

    /**
     * Creates the controls overlay.
     *
     * @param onBack action used to return back to the pause menu
     */
    public ControlsOverlayView(Runnable onBack) {
        super(onBack);
        setStyle("-fx-background-color: rgba(0, 0, 0, 0.85);");
    }
}
