package cz.cvut.fel.pjv.GraphicsModel.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Shared content for controls screens.
 * <p>
 * This component is used both by the standalone controls scene and by the
 * in-game controls overlay.
 */
public class ControlsContentView extends VBox {

    /**
     * Creates shared controls content.
     *
     * @param onBack action used to return back
     */
    public ControlsContentView(Runnable onBack) {
        setSpacing(25);
        setAlignment(Pos.CENTER);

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
