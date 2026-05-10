package cz.cvut.fel.pjv.GraphicsModel.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class PauseView extends VBox {

    public PauseView(Runnable onResume, Runnable onControls, Runnable onMainMenu, Runnable onExit) {
        setSpacing(20);
        setAlignment(Pos.CENTER);

        setStyle(
                "-fx-background-color: rgba(0, 0, 0, 0.75);"
        );

        Label title = new Label("PAUSED");
        title.setStyle(
                "-fx-text-fill: #00f5ff;" +
                        "-fx-font-size: 44px;" +
                        "-fx-font-weight: bold;"
        );

        Button resumeButton = createPauseButton("Resume");
        Button controlsButton = createPauseButton("Controls");
        Button menuButton = createPauseButton("Main Menu");
        Button exitButton = createPauseButton("Exit");

        resumeButton.setOnAction(event -> onResume.run());
        controlsButton.setOnAction(event -> onControls.run());
        menuButton.setOnAction(event -> onMainMenu.run());
        exitButton.setOnAction(event -> onExit.run());

        getChildren().addAll(title, resumeButton, controlsButton, menuButton, exitButton);
    }

    private Button createPauseButton(String text) {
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
}
