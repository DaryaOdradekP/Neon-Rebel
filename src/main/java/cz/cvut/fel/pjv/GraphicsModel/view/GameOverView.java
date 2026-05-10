package cz.cvut.fel.pjv.GraphicsModel.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class GameOverView extends VBox {

    public GameOverView(Runnable onRestart, Runnable onMainMenu, Runnable onExit) {
        setSpacing(20);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: rgba(0, 0, 0, 0.85);");

        Label title = new Label("GAME OVER");
        title.setStyle(
                "-fx-text-fill: #ff2f2f;" +
                        "-fx-font-size: 48px;" +
                        "-fx-font-weight: bold;"
        );

        Label subtitle = new Label("You died");
        subtitle.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 20px;"
        );

        Button restartButton = createButton("Restart");
        Button menuButton = createButton("Main Menu");
        Button exitButton = createButton("Exit");

        restartButton.setOnAction(event -> onRestart.run());
        menuButton.setOnAction(event -> onMainMenu.run());
        exitButton.setOnAction(event -> onExit.run());

        getChildren().addAll(title, subtitle, restartButton, menuButton, exitButton);
    }

    private Button createButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(220);
        button.setPrefHeight(45);

        String normalStyle =
                "-fx-background-color: #111122;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 18px;" +
                        "-fx-border-color: #ff2f2f;" +
                        "-fx-border-width: 2px;";

        String hoverStyle =
                "-fx-background-color: #ff2f2f;" +
                        "-fx-text-fill: black;" +
                        "-fx-font-size: 18px;" +
                        "-fx-border-color: #ff2f2f;" +
                        "-fx-border-width: 2px;";

        button.setStyle(normalStyle);
        button.setOnMouseEntered(event -> button.setStyle(hoverStyle));
        button.setOnMouseExited(event -> button.setStyle(normalStyle));

        return button;
    }
}
