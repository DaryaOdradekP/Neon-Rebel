package cz.cvut.fel.pjv.GraphicsModel.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SettingsOverlayView extends VBox {

    public SettingsOverlayView(Stage stage, Runnable onBack) {
        setSpacing(25);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: rgba(0, 0, 0, 0.85);");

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

        getChildren().addAll(title, fullscreenButton, backButton);
    }
}
