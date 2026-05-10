package cz.cvut.fel.pjv.GraphicsModel.view;

import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

public class MenuView {
    private final Stage stage;
    private final Scene scene;
    private ControlsView controlsView;

    public MenuView(Stage stage,
                    Runnable onSinglePlayer,
                    Runnable onMultiPlayer) {
        this.stage = stage;

        Label title = new Label("NEON REBEL");
        title.setStyle(
                "-fx-text-fill: #ff2fd6;" +
                        "-fx-font-size: 48px;" +
                        "-fx-font-weight: bold;"
        );

        ScaleTransition pulse = new ScaleTransition(Duration.seconds(1.5), title);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.05);
        pulse.setToY(1.05);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(ScaleTransition.INDEFINITE);
        pulse.play();

        Label subtitle = new Label("Top-down roguelike");
        subtitle.setStyle(
                "-fx-text-fill: #00f5ff;" +
                        "-fx-font-size: 18px;"
        );

        Button singlePlayerButton = createMenuButton("Singleplayer");
        Button multiPlayerButton = createMenuButton("Multiplayer");
        Button controlsButton = createMenuButton("Controls");
        Button exitButton = createMenuButton("Exit");

        controlsView = new ControlsView(stage, this::show);

        singlePlayerButton.setOnAction(event -> onSinglePlayer.run());

        multiPlayerButton.setOnAction(event -> onMultiPlayer.run());

        controlsButton.setOnAction(event -> controlsView.show());

        multiPlayerButton.setOnAction(event -> {
            System.out.println("Multiplayer selected");
        });

        exitButton.setOnAction(event -> stage.close());

        VBox root = new VBox(25);
        root.setAlignment(Pos.CENTER);
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #050510, #14001f, #001f2b);"
        );
        root.getChildren().addAll(title, subtitle, singlePlayerButton, multiPlayerButton, controlsButton, exitButton);

        scene = new Scene(root, 800, 600);
    }

    private Button createMenuButton(String text) {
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

        button.setOnMouseEntered(e -> button.setStyle(hoverStyle));
        button.setOnMouseExited(e -> button.setStyle(normalStyle));

        return button;
    }

    public void show() {
        stage.setScene(scene);
        stage.show();
    }
}
