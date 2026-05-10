package cz.cvut.fel.pjv.GraphicsModel.controller;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.GraphicsModel.view.GameView;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import javafx.event.EventHandler;
import javafx.event.EventType;
import javafx.scene.input.MouseEvent;

public class MouseController implements EventHandler<MouseEvent> {
    private final Model model;
    private final GameUnit main;
    private final GameView gameView;

    public MouseController(Model model, GameView gameView) {
        this.model = model;
        this.main = model.getMain();
        this.gameView = gameView;
    }

    @Override
    public void handle(MouseEvent mouseEvent) {
        if (gameView.isPaused()
                || gameView.isInventoryOpen()
                || gameView.isTraderOpen()
                || gameView.isControlsOpen()
                || gameView.isSettingsOpen()) {
            return;
        }
        if (mouseEvent.getEventType().equals(MouseEvent.MOUSE_MOVED)) {
            Cursor.setCursorX(mouseEvent.getSceneX());
            Cursor.setCursorY(mouseEvent.getSceneY());
        } else if (mouseEvent.getEventType().equals(MouseEvent.MOUSE_CLICKED)) {
            main.onAttack();
        }
    }
}
