package cz.cvut.fel.pjv.GraphicsModel.view;

import cz.cvut.fel.pjv.GraphicsModel.GameSettings;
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
    private final ControlsView controlsView;
    private final SettingsView settingsView;

    public MenuView(Stage stage,
                    Runnable onSinglePlayer,
                    Runnable onMultiPlayer,
                    GameSettings gameSettings) {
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

        Button singlePlayerButton = UiButtonFactory.createBlueButton("Singleplayer");
        Button multiPlayerButton = UiButtonFactory.createBlueButton("Multiplayer");
        Button controlsButton = UiButtonFactory.createBlueButton("Controls");
        Button settingsButton = UiButtonFactory.createBlueButton("Settings");
        Button exitButton = UiButtonFactory.createBlueButton("Exit");

        controlsView = new ControlsView(stage, this::show);
        settingsView = new SettingsView(
                stage,
                gameSettings::toggleInteractionHints,
                gameSettings::areInteractionHintsEnabled,
                this::show
        );

        singlePlayerButton.setOnAction(event -> onSinglePlayer.run());

        multiPlayerButton.setOnAction(event -> onMultiPlayer.run());

        controlsButton.setOnAction(event -> controlsView.show());

        settingsButton.setOnAction(event -> settingsView.show());

        exitButton.setOnAction(event -> stage.close());

        VBox root = new VBox(25);
        root.setAlignment(Pos.CENTER);
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #050510, #14001f, #001f2b);"
        );

        root.getChildren().addAll(
                title,
                subtitle,
                singlePlayerButton,
                multiPlayerButton,
                controlsButton,
                settingsButton,
                exitButton
        );

        scene = new Scene(root, 800, 600);
    }

    public void show() {
        stage.setScene(scene);
        stage.show();
    }
}
