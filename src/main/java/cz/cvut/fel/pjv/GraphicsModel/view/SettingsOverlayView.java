package cz.cvut.fel.pjv.GraphicsModel.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.function.Supplier;

/**
 * Overlay view for changing game settings during gameplay.
 * <p>
 * This overlay is opened from the pause menu. It allows the player to toggle
 * fullscreen mode and enable or disable interaction hints.
 */
public class SettingsOverlayView extends VBox {

    /**
     * Creates the in-game settings overlay.
     *
     * @param stage JavaFX stage used for fullscreen switching
     * @param onToggleHints action used to toggle interaction hints
     * @param hintsEnabledSupplier supplier returning the current interaction hints state
     * @param onBack action used to return back to the pause menu
     */
    public SettingsOverlayView(Stage stage,
                               Runnable onToggleHints,
                               Supplier<Boolean> hintsEnabledSupplier,
                               Runnable onBack) {
        setSpacing(25);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: rgba(0, 0, 0, 0.85);");

        Label title = new Label("SETTINGS");
        title.setStyle(
                "-fx-text-fill: #00f5ff;" +
                        "-fx-font-size: 44px;" +
                        "-fx-font-weight: bold;"
        );

        Button fullscreenButton = UiButtonFactory.createWideBlueButton("Toggle Fullscreen");
        Button hintsButton = UiButtonFactory.createWideBlueButton(
                getHintsButtonText(hintsEnabledSupplier.get())
        );
        Button backButton = UiButtonFactory.createWideBlueButton("Back");

        fullscreenButton.setOnAction(event -> stage.setFullScreen(!stage.isFullScreen()));

        hintsButton.setOnAction(event -> {
            onToggleHints.run();
            hintsButton.setText(getHintsButtonText(hintsEnabledSupplier.get()));
        });

        backButton.setOnAction(event -> onBack.run());

        getChildren().addAll(title, fullscreenButton, hintsButton, backButton);
    }

    private String getHintsButtonText(boolean enabled) {
        return enabled ? "Interaction Hints: ON" : "Interaction Hints: OFF";
    }
}
