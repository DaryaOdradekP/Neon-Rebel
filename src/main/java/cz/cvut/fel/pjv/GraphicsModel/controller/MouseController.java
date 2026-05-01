package cz.cvut.fel.pjv.GraphicsModel.controller;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;
import javafx.event.EventHandler;
import javafx.event.EventType;
import javafx.scene.input.MouseEvent;

public class MouseController implements EventHandler<MouseEvent> {
    private final Model model;
    private final GameUnit main;

    public MouseController(Model model, GameUnit main) {
        this.model = model;
        this.main = main;
    }

    @Override
    public void handle(MouseEvent mouseEvent) {
        if (mouseEvent.getEventType().equals(MouseEvent.MOUSE_MOVED)) {
            Cursor.setCursorX(mouseEvent.getSceneX());
            Cursor.setCursorY(mouseEvent.getSceneY());
        } else if (mouseEvent.getEventType().equals(MouseEvent.MOUSE_CLICKED)) {
            main.onAttack();
        }
    }
}
