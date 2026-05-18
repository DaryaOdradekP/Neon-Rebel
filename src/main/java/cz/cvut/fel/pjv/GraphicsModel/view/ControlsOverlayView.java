package cz.cvut.fel.pjv.GraphicsModel.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Overlay view that displays gameplay controls during the game.
 * <p>
 * This overlay is opened from the pause menu and shows the basic keyboard
 * and mouse controls used by the player.
 */
public class ControlsOverlayView extends VBox {

    /**
     * Creates the controls overlay.
     *
     * @param onBack action used to return back to the pause menu
     */
    public ControlsOverlayView(Runnable onBack) {
        setSpacing(25);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: rgba(0, 0, 0, 0.85);");

        Label title = new Label("CONTROLS");
        title.setStyle(
                "-fx-text-fill: #00f5ff;" +
                        "-fx-font-size: 44px;" +
                        "-fx-font-weight: bold;"
        );

        Label controlsText = new Label(
                "WASD - Move\n" +
                        "Mouse - Aim\n" +
                        "Space - Attack\n" +
                        "Q - Skill\n" +
                        "E - Interact\n" +
                        "TAB - Inventory\n" +
                        "ESC - Pause"
        );

        controlsText.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 20px;" +
                        "-fx-line-spacing: 8px;"
        );

        Button backButton = UiButtonFactory.createBlueButton("Back");
        backButton.setOnAction(event -> onBack.run());

        getChildren().addAll(title, controlsText, backButton);
    }
}
