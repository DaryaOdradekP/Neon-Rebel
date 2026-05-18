package cz.cvut.fel.pjv.GraphicsModel.view;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.function.Supplier;

/**
 * Full-screen settings view shown from the main menu.
 * <p>
 * This view allows the player to toggle fullscreen mode and enable or disable
 * interaction hints before starting or loading the game.
 */
public class SettingsView {
    private final Stage stage;
    private final Scene scene;

    /**
     * Creates the settings view.
     *
     * @param stage JavaFX stage where this view is displayed
     * @param onToggleHints action used to toggle interaction hints
     * @param hintsEnabledSupplier supplier returning the current interaction hints state
     * @param onBack action used to return back to the previous menu
     */
    public SettingsView(Stage stage,
                        Runnable onToggleHints,
                        Supplier<Boolean> hintsEnabledSupplier,
                        Runnable onBack) {
        this.stage = stage;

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

        VBox root = new VBox(25);
        root.setAlignment(Pos.CENTER);
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #050510, #14001f, #001f2b);"
        );

        root.getChildren().addAll(title, fullscreenButton, hintsButton, backButton);

        scene = new Scene(root, 800, 600);
    }

    private String getHintsButtonText(boolean enabled) {
        return enabled ? "Interaction Hints: ON" : "Interaction Hints: OFF";
    }

    /**
     * Shows the settings scene on the stage.
     */
    public void show() {
        stage.setScene(scene);
        stage.show();
    }
}
