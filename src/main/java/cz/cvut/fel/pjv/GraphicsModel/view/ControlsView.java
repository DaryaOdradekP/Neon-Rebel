package cz.cvut.fel.pjv.GraphicsModel.view;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ControlsView {
    private final Stage stage;
    private final Scene scene;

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

        Button backButton = createButton("Back");
        backButton.setOnAction(event -> onBack.run());

        VBox root = new VBox(30);
        root.setAlignment(Pos.CENTER);
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #050510, #14001f, #001f2b);"
        );

        root.getChildren().addAll(title, controlsText, backButton);

        scene = new Scene(root, 800, 600);
    }

    private Button createButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(220);
        button.setPrefHeight(45);

        String normalStyle =
                "-fx-background-color: #111122;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 18px;" +
                        "-fx-border-color: #00f5ff;" +
                        "-fx-border-width: 2px;";

        String hoverStyle =
                "-fx-background-color: #00f5ff;" +
                        "-fx-text-fill: black;" +
                        "-fx-font-size: 18px;" +
                        "-fx-border-color: #00f5ff;" +
                        "-fx-border-width: 2px;";

        button.setStyle(normalStyle);

        button.setOnMouseEntered(event -> button.setStyle(hoverStyle));
        button.setOnMouseExited(event -> button.setStyle(normalStyle));

        return button;
    }

    public void show() {
        stage.setScene(scene);
        stage.show();
    }
}
