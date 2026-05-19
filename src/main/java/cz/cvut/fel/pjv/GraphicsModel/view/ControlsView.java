package cz.cvut.fel.pjv.GraphicsModel.view;

import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Controls view shown from the main menu.
 * <p>
 * This view displays the basic keyboard and mouse controls used during gameplay
 * and provides a button for returning back to the previous menu.
 */
public class ControlsView {
    private final Stage stage;
    private final Scene scene;

    /**
     * Creates the controls view.
     *
     * @param stage JavaFX stage where this view is displayed
     * @param onBack action used to return back to the previous menu
     */
    public ControlsView(Stage stage, Runnable onBack) {
        this.stage = stage;

        ControlsContentView root = new ControlsContentView(onBack);
        root.setSpacing(30);
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #050510, #14001f, #001f2b);"
        );

        scene = new Scene(root, 800, 600);
    }

    /**
     * Shows the controls scene on the stage.
     */
    public void show() {
        stage.setScene(scene);
        stage.show();
    }
}
