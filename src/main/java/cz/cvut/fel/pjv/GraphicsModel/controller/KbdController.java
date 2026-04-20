package cz.cvut.fel.pjv.GraphicsModel.controller;

import cz.cvut.fel.pjv.GraphicsModel.view.GameView;
import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import javafx.event.EventHandler;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.util.HashSet;
import java.util.Set;

public class KbdController implements EventHandler<KeyEvent> {
    private final Model model;
    private final GameView gameView;
    private final GameUnit main;
    private final Set<KeyCode> activeKeys = new HashSet<>();

    public KbdController(Model model, GameView gameView) {
        this.model = model;
        this.gameView = gameView;
        this.main = model.getMain();
    }

    @Override
    public void handle(KeyEvent keyEvent) {
        KeyCode code = keyEvent.getCode();

        if (keyEvent.getEventType() == KeyEvent.KEY_PRESSED) {
            if (!activeKeys.contains(code)) {
                activeKeys.add(code);
                onKeyPress(code);
            }
        } else if (keyEvent.getEventType() == KeyEvent.KEY_RELEASED) {
            activeKeys.remove(code);
            onKeyRelease(code);
        }
    }

    private void onKeyPress(KeyCode code) {
        switch (code) {
            case W -> main.setVy(-main.getSpeed());
            case S -> main.setVy(main.getSpeed());
            case D -> main.setVx(main.getSpeed());
            case A -> main.setVx(-main.getSpeed());
            case E -> model.interact(main);
            case Q -> main.onSkill();
            case SPACE -> main.onAttack();
            case ESCAPE -> gameView.goToMenu();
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

}
