package cz.cvut.fel.pjv.GraphicsModel.view;

import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.function.Supplier;

/**
 * Settings view shown from the main menu.
 * <p>
 * This view allows the player to enable or disable interaction hints before
 * starting or loading the game.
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

        SettingsContentView root = new SettingsContentView(
                onToggleHints,
                hintsEnabledSupplier,
                onBack
        );

        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #050510, #14001f, #001f2b);"
        );

        scene = new Scene(root, 800, 600);
    }

    /**
     * Shows the settings scene on the stage.
     */
    public void show() {
        stage.setScene(scene);
        stage.show();
    }
}
