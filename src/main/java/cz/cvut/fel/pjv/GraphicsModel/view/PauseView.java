package cz.cvut.fel.pjv.GraphicsModel.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class PauseView extends VBox {

    public PauseView(Runnable onResume,
                     Runnable onSave,
                     Runnable onControls,
                     Runnable onSettings,
                     Runnable onMainMenu,
                     Runnable onExit) {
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

        Button resumeButton = UiButtonFactory.createBlueButton("Resume");
        Button saveButton = UiButtonFactory.createBlueButton("Save Game");
        Button controlsButton = UiButtonFactory.createBlueButton("Controls");
        Button settingsButton = UiButtonFactory.createBlueButton("Settings");
        Button menuButton = UiButtonFactory.createBlueButton("Main Menu");
        Button exitButton = UiButtonFactory.createBlueButton("Exit");

        resumeButton.setOnAction(event -> onResume.run());
        saveButton.setOnAction(event -> onSave.run());
        controlsButton.setOnAction(event -> onControls.run());
        settingsButton.setOnAction(event -> onSettings.run());
        menuButton.setOnAction(event -> onMainMenu.run());
        exitButton.setOnAction(event -> onExit.run());

        getChildren().addAll(
                title,
                resumeButton,
                saveButton,
                controlsButton,
                settingsButton,
                menuButton,
                exitButton
        );
    }
}
