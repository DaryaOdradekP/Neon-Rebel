package cz.cvut.fel.pjv.GraphicsModel.view;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SettingsView {
    private final Stage stage;
    private final Scene scene;

    public SettingsView(Stage stage, Runnable onBack) {
        this.stage = stage;

        Label title = new Label("SETTINGS");
        title.setStyle(
                "-fx-text-fill: #00f5ff;" +
                        "-fx-font-size: 44px;" +
                        "-fx-font-weight: bold;"
        );

        Button fullscreenButton = UiButtonFactory.createBlueButton("Toggle Fullscreen");
        Button backButton = UiButtonFactory.createBlueButton("Back");

        fullscreenButton.setOnAction(event -> stage.setFullScreen(!stage.isFullScreen()));
        backButton.setOnAction(event -> onBack.run());

        VBox root = new VBox(25);
        root.setAlignment(Pos.CENTER);
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #050510, #14001f, #001f2b);"
        );

        root.getChildren().addAll(title, fullscreenButton, backButton);

        scene = new Scene(root, 800, 600);
    }

    public void show() {
        stage.setScene(scene);
        stage.show();
    }
}
