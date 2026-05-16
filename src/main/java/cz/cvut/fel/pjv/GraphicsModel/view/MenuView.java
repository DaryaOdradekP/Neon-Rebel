package cz.cvut.fel.pjv.GraphicsModel.view;

import cz.cvut.fel.pjv.GraphicsModel.GameSettings;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.function.BiConsumer;

public class MenuView {
    private final Stage stage;
    private final Scene scene;
    private final Scene multiplayerScene;
    private final ControlsView controlsView;
    private final SettingsView settingsView;

    public MenuView(Stage stage,
                    Runnable onSinglePlayer,
                    BiConsumer<String, Integer> onHost,
                    BiConsumer<String, Integer> onConnect,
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

        multiPlayerButton.setOnAction(event -> showMultiplayerMenu());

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
        multiplayerScene = createMultiplayerScene(onHost, onConnect);
    }

    private Scene createMultiplayerScene(BiConsumer<String, Integer> onHost,
                                         BiConsumer<String, Integer> onConnect) {
        Label title = new Label("MULTIPLAYER");
        title.setStyle(
                "-fx-text-fill: #00f5ff;" +
                        "-fx-font-size: 44px;" +
                        "-fx-font-weight: bold;"
        );

        TextField serverAddressField = new TextField("localhost");
        serverAddressField.setPromptText("Server address");
        serverAddressField.setMaxWidth(320);
        serverAddressField.setStyle(createTextFieldStyle());

        TextField portField = new TextField("9876");
        portField.setPromptText("Port");
        portField.setMaxWidth(320);
        portField.setStyle(createTextFieldStyle());

        Label errorLabel = new Label();
        errorLabel.setStyle(
                "-fx-text-fill: #ff2f2f;" +
                        "-fx-font-size: 14px;"
        );

        Button hostButton = UiButtonFactory.createWideBlueButton("Host");
        Button connectButton = UiButtonFactory.createWideBlueButton("Connect");
        Button backButton = UiButtonFactory.createWideBlueButton("Back");

        hostButton.setOnAction(event -> handleMultiplayerAction(
                serverAddressField,
                portField,
                errorLabel,
                onHost
        ));

        connectButton.setOnAction(event -> handleMultiplayerAction(
                serverAddressField,
                portField,
                errorLabel,
                onConnect
        ));

        backButton.setOnAction(event -> show());

        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #050510, #14001f, #001f2b);"
        );

        root.getChildren().addAll(
                title,
                serverAddressField,
                portField,
                errorLabel,
                hostButton,
                connectButton,
                backButton
        );

        return new Scene(root, 800, 600);
    }

    private void handleMultiplayerAction(TextField serverAddressField,
                                         TextField portField,
                                         Label errorLabel,
                                         BiConsumer<String, Integer> action) {
        String serverAddress = serverAddressField.getText().trim();
        String portText = portField.getText().trim();

        if (serverAddress.isEmpty()) {
            errorLabel.setText("Server address is required");
            return;
        }

        int port;
        try {
            port = Integer.parseInt(portText);
        } catch (NumberFormatException e) {
            errorLabel.setText("Port must be a number");
            return;
        }

        if (port < 1 || port > 65535) {
            errorLabel.setText("Port must be between 1 and 65535");
            return;
        }

        errorLabel.setText("");
        action.accept(serverAddress, port);
    }

    private String createTextFieldStyle() {
        return "-fx-background-color: #111122;" +
                "-fx-text-fill: white;" +
                "-fx-prompt-text-fill: #7a8a9a;" +
                "-fx-font-size: 18px;" +
                "-fx-border-color: #00f5ff;" +
                "-fx-border-width: 2px;" +
                "-fx-pref-height: 45px;";
    }

    private void showMultiplayerMenu() {
        stage.setScene(multiplayerScene);
        stage.show();
    }

    public void show() {
        stage.setScene(scene);
        stage.show();
    }
}
