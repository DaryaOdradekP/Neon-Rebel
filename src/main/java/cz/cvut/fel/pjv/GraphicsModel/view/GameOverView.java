package cz.cvut.fel.pjv.GraphicsModel.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class GameOverView extends VBox {

    private final Label statsLabel;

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

        statsLabel = new Label();
        statsLabel.setStyle(
                "-fx-text-fill: #ffd700;" +
                        "-fx-font-size: 18px;" +
                        "-fx-line-spacing: 6px;"
        );

        Button restartButton = UiButtonFactory.createRedButton("Restart");
        Button menuButton = UiButtonFactory.createRedButton("Main Menu");
        Button exitButton = UiButtonFactory.createRedButton("Exit");

        restartButton.setOnAction(event -> onRestart.run());
        menuButton.setOnAction(event -> onMainMenu.run());
        exitButton.setOnAction(event -> onExit.run());

        getChildren().addAll(title, subtitle, statsLabel, restartButton, menuButton, exitButton);
    }

    public void updateStats(int gold, int itemsCount) {
        statsLabel.setText(
                "Gold: " + gold + "\n" +
                        "Items: " + itemsCount
        );
    }
}
