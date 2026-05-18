package cz.cvut.fel.pjv.GraphicsModel.view;

import cz.cvut.fel.pjv.GraphicsModel.GameSettings;
import cz.cvut.fel.pjv.GraphicsModel.PlayerLoadout;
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

/**
 * Main menu view of the game.
 * <p>
 * This class creates the main menu, multiplayer menu and character creation menu.
 * It also stores the selected player loadout that is later used when creating
 * the main player unit.
 */
public class MenuView {
    private final Stage stage;
    private final Scene scene;
    private final Scene multiplayerScene;
    private final Scene characterCreationScene;
    private final ControlsView controlsView;
    private final SettingsView settingsView;
    private final PlayerLoadout playerLoadout = new PlayerLoadout();

    /**
     * Creates the main menu and all related menu scenes.
     *
     * @param stage primary JavaFX stage
     * @param onSinglePlayer action used to start a singleplayer game
     * @param onLoadGame action used to load saved game data
     * @param onHost action used to host a multiplayer game
     * @param onConnect action used to connect to a multiplayer game
     * @param gameSettings shared game settings
     */
    public MenuView(Stage stage,
                    Runnable onSinglePlayer,
                    Runnable onLoadGame,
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
        Button loadGameButton = UiButtonFactory.createBlueButton("Load Game");
        Button multiPlayerButton = UiButtonFactory.createBlueButton("Multiplayer");
        Button characterCreationButton = UiButtonFactory.createBlueButton("Character Creation");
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
        loadGameButton.setOnAction(event -> onLoadGame.run());
        multiPlayerButton.setOnAction(event -> showMultiplayerMenu());
        characterCreationButton.setOnAction(event -> showCharacterCreationMenu());
        controlsButton.setOnAction(event -> controlsView.show());
        settingsButton.setOnAction(event -> settingsView.show());
        exitButton.setOnAction(event -> stage.close());

        VBox root = new VBox(16);
        root.setAlignment(Pos.CENTER);
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #050510, #14001f, #001f2b);"
        );

        root.getChildren().addAll(
                title,
                subtitle,
                singlePlayerButton,
                loadGameButton,
                multiPlayerButton,
                characterCreationButton,
                controlsButton,
                settingsButton,
                exitButton
        );

        scene = new Scene(root, 800, 600);
        multiplayerScene = createMultiplayerScene(onHost, onConnect);
        characterCreationScene = createCharacterCreationScene();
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

    private Scene createCharacterCreationScene() {
        Label title = new Label("CHARACTER CREATION");
        title.setStyle(
                "-fx-text-fill: #00f5ff;" +
                        "-fx-font-size: 44px;" +
                        "-fx-font-weight: bold;"
        );

        Label characterLabel = createSectionLabel("Character");
        Label attackLabel = createSectionLabel("Attack");
        Label skillLabel = createSectionLabel("Skill");
        Label selectedLabel = createSectionLabel("");

        Button detectiveButton = UiButtonFactory.createWideBlueButton("Detective");
        Button doctorButton = UiButtonFactory.createWideBlueButton("Dr. Williams");

        Button attackOneButton = UiButtonFactory.createWideBlueButton("");
        Button attackTwoButton = UiButtonFactory.createWideBlueButton("");
        Button skillOneButton = UiButtonFactory.createWideBlueButton("");
        Button skillTwoButton = UiButtonFactory.createWideBlueButton("");
        Button backButton = UiButtonFactory.createWideBlueButton("Back");

        Runnable refreshOptions = () -> {
            if (playerLoadout.getCharacter() == PlayerLoadout.CharacterChoice.DETECTIVE) {
                attackOneButton.setText("PUNCTURE");
                attackTwoButton.setText("PISTOL_SHOT");
                skillOneButton.setText("Dash");
                skillTwoButton.setText("DoubleHold");
            } else {
                attackOneButton.setText("ChainLighting");
                attackTwoButton.setText("FireBall");
                skillOneButton.setText("Heal");
                skillTwoButton.setText("ReactiveShield");
            }

            selectedLabel.setText(
                    "Selected: " + getCharacterText() +
                            " / " + getAttackText() +
                            " / " + getSkillText()
            );
        };

        detectiveButton.setOnAction(event -> {
            playerLoadout.setCharacter(PlayerLoadout.CharacterChoice.DETECTIVE);
            refreshOptions.run();
        });

        doctorButton.setOnAction(event -> {
            playerLoadout.setCharacter(PlayerLoadout.CharacterChoice.DR_WILLIAMS);
            refreshOptions.run();
        });

        attackOneButton.setOnAction(event -> {
            if (playerLoadout.getCharacter() == PlayerLoadout.CharacterChoice.DETECTIVE) {
                playerLoadout.setAttack(PlayerLoadout.AttackChoice.PUNCTURE);
            } else {
                playerLoadout.setAttack(PlayerLoadout.AttackChoice.CHAIN_LIGHTNING);
            }

            refreshOptions.run();
        });

        attackTwoButton.setOnAction(event -> {
            if (playerLoadout.getCharacter() == PlayerLoadout.CharacterChoice.DETECTIVE) {
                playerLoadout.setAttack(PlayerLoadout.AttackChoice.PISTOL_SHOT);
            } else {
                playerLoadout.setAttack(PlayerLoadout.AttackChoice.FIRE_BALL);
            }

            refreshOptions.run();
        });

        skillOneButton.setOnAction(event -> {
            if (playerLoadout.getCharacter() == PlayerLoadout.CharacterChoice.DETECTIVE) {
                playerLoadout.setSkill(PlayerLoadout.SkillChoice.DASH);
            } else {
                playerLoadout.setSkill(PlayerLoadout.SkillChoice.HEAL);
            }

            refreshOptions.run();
        });

        skillTwoButton.setOnAction(event -> {
            if (playerLoadout.getCharacter() == PlayerLoadout.CharacterChoice.DETECTIVE) {
                playerLoadout.setSkill(PlayerLoadout.SkillChoice.DOUBLE_HOLD);
            } else {
                playerLoadout.setSkill(PlayerLoadout.SkillChoice.REACTIVE_SHIELD);
            }

            refreshOptions.run();
        });

        backButton.setOnAction(event -> show());
        refreshOptions.run();

        VBox root = new VBox(8);
        root.setAlignment(Pos.CENTER);
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #050510, #14001f, #001f2b);"
        );

        root.getChildren().addAll(
                title,
                selectedLabel,
                characterLabel,
                detectiveButton,
                doctorButton,
                attackLabel,
                attackOneButton,
                attackTwoButton,
                skillLabel,
                skillOneButton,
                skillTwoButton,
                backButton
        );

        return new Scene(root, 800, 600);
    }

    private Label createSectionLabel(String text) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 18px;"
        );

        return label;
    }

    private String getCharacterText() {
        return playerLoadout.getCharacter() == PlayerLoadout.CharacterChoice.DETECTIVE
                ? "Detective"
                : "Dr. Williams";
    }

    private String getAttackText() {
        return switch (playerLoadout.getAttack()) {
            case PUNCTURE -> "PUNCTURE";
            case PISTOL_SHOT -> "PISTOL_SHOT";
            case CHAIN_LIGHTNING -> "ChainLighting";
            case FIRE_BALL -> "FireBall";
        };
    }

    private String getSkillText() {
        return switch (playerLoadout.getSkill()) {
            case DASH -> "Dash";
            case DOUBLE_HOLD -> "DoubleHold";
            case HEAL -> "Heal";
            case REACTIVE_SHIELD -> "ReactiveShield";
        };
    }

    private void showCharacterCreationMenu() {
        stage.setScene(characterCreationScene);
        stage.show();
    }

    /**
     * Returns the currently selected player loadout.
     *
     * @return selected player loadout
     */
    public PlayerLoadout getPlayerLoadout() {
        return playerLoadout;
    }

    /**
     * Shows the main menu scene.
     */
    public void show() {
        stage.setScene(scene);
        stage.show();
    }
}
