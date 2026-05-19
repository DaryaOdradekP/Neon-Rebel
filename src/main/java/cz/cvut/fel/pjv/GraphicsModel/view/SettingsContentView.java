package cz.cvut.fel.pjv.GraphicsModel.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.function.Supplier;

/**
 * Shared content for settings screens.
 * <p>
 * This component is used both by the standalone settings scene and by the
 * in-game settings overlay.
 */
public class SettingsContentView extends VBox {

    /**
     * Creates shared settings content.
     *
     * @param onToggleHints action used to toggle interaction hints
     * @param hintsEnabledSupplier supplier returning the current interaction hints state
     * @param onBack action used to return back
     */
    public SettingsContentView(Runnable onToggleHints,
                               Supplier<Boolean> hintsEnabledSupplier,
                               Runnable onBack) {
        setSpacing(25);
        setAlignment(Pos.CENTER);

        Label title = new Label("SETTINGS");
        title.setStyle(
                "-fx-text-fill: #00f5ff;" +
                        "-fx-font-size: 44px;" +
                        "-fx-font-weight: bold;"
        );

        Button hintsButton = UiButtonFactory.createWideBlueButton(
                getHintsButtonText(hintsEnabledSupplier.get())
        );

        Button backButton = UiButtonFactory.createWideBlueButton("Back");

        hintsButton.setOnAction(event -> {
            onToggleHints.run();
            hintsButton.setText(getHintsButtonText(hintsEnabledSupplier.get()));
        });

        backButton.setOnAction(event -> onBack.run());

        getChildren().addAll(title, hintsButton, backButton);
    }

    private String getHintsButtonText(boolean enabled) {
        return enabled ? "Interaction Hints: ON" : "Interaction Hints: OFF";
    }
}
