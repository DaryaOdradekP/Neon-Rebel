package cz.cvut.fel.pjv.GraphicsModel.controller;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.GraphicsModel.view.GameView;
import cz.cvut.fel.pjv.ServerClient.Client.ClientServerCom;
import cz.cvut.fel.pjv.ServerClient.Communication.ClientSkillUseData;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import javafx.event.EventHandler;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.util.HashSet;
import java.util.Set;

/**
 * Handles keyboard input for the game.
 * <p>
 * This controller processes movement keys, attacks, skills, interactions,
 * pause menu, inventory and debug game-over action. It also sends interaction
 * and skill events to the server in multiplayer mode.
 */
public class KbdController implements EventHandler<KeyEvent> {
    private final Model model;
    private final GameView gameView;
    private final GameUnit main;
    private final Set<KeyCode> activeKeys = new HashSet<>();

    private ClientServerCom com;

    /**
     * Creates a keyboard controller.
     *
     * @param model game model used for interactions
     * @param gameView game view used for UI actions
     * @param main main player controlled by keyboard input
     */
    public KbdController(Model model, GameView gameView, GameUnit main) {
        this.model = model;
        this.gameView = gameView;
        this.main = main;
    }

    /**
     * Handles JavaFX keyboard events.
     * <p>
     * Pressed keys are stored to support opposite movement key handling.
     * Most gameplay keys are ignored while blocking overlays are open.
     *
     * @param keyEvent keyboard event
     */
    @Override
    public void handle(KeyEvent keyEvent) {
        KeyCode code = keyEvent.getCode();

        if (keyEvent.getEventType() == KeyEvent.KEY_RELEASED) {
            activeKeys.remove(code);
            onKeyRelease(code);

            if (opposite(code) != null && activeKeys.contains(opposite(code))) {
                onKeyPress(opposite(code));
            }

            return;
        }

        if ((gameView.isPaused()
                || gameView.isInventoryOpen()
                || gameView.isTraderOpen()
                || gameView.isControlsOpen()
                || gameView.isSettingsOpen())
                && code != KeyCode.ESCAPE
                && code != KeyCode.TAB) {
            return;
        }

        if (keyEvent.getEventType() == KeyEvent.KEY_PRESSED && !activeKeys.contains(code)) {
            activeKeys.add(code);
            onKeyPress(code);
        }
    }

    /**
     * Sets multiplayer communication used for sending input-related requests.
     *
     * @param com client-server communication object
     */
    public void setCom(ClientServerCom com) {
        this.com = com;
    }

    private void onKeyPress(KeyCode code) {
        switch (code) {
            case W -> main.setVy(-main.getSpeed());
            case S -> main.setVy(main.getSpeed());
            case D -> main.setVx(main.getSpeed());
            case A -> main.setVx(-main.getSpeed());
            case E -> {
                if (gameView.openTraderIfAvailable()) {
                    return;
                }

                if (gameView.useEnergyDrinkMachineIfAvailable()) {
                    return;
                }

                model.interact(main);

                if (com != null) {
                    com.sendInterRequest();
                }
            }
            case Q -> {
                main.onSkill();

                if (com != null) {
                    addSkillToQ();
                }
            }
            case G -> gameView.showGameOver();
            case SPACE -> main.onAttack();
            case ESCAPE -> gameView.togglePause();
            case TAB -> gameView.toggleInventory();
        }
    }

    private void onKeyRelease(KeyCode code) {
        switch (code) {
            case W -> main.setVy(0);
            case S -> main.setVy(0);
            case D -> main.setVx(0);
            case A -> main.setVx(0);
        }
    }

    private KeyCode opposite(KeyCode keyCode) {
        if (keyCode == KeyCode.W || keyCode == KeyCode.S) {
            return keyCode == KeyCode.W ? KeyCode.S : KeyCode.W;
        }

        if (keyCode == KeyCode.A || keyCode == KeyCode.D) {
            return keyCode == KeyCode.A ? KeyCode.D : KeyCode.A;
        }

        return null;
    }

    private void addSkillToQ() {
        int targetId = main.getSkill().getSkillTargetId();
        ClientSkillUseData skillUseData = new ClientSkillUseData(targetId, main.getId());

        com.addToQueue(skillUseData);
    }
}
