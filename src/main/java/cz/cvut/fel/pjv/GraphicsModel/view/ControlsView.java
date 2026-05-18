package cz.cvut.fel.pjv.GraphicsModel.view;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Full-screen controls view shown from the main menu.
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

        VBox root = new VBox(30);
        root.setAlignment(Pos.CENTER);
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #050510, #14001f, #001f2b);"
        );

        root.getChildren().addAll(title, controlsText, backButton);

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
