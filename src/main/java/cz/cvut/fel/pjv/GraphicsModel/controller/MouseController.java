package cz.cvut.fel.pjv.GraphicsModel.controller;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import javafx.event.EventHandler;
import javafx.event.EventType;
import javafx.scene.input.MouseEvent;

public class MouseController implements EventHandler<MouseEvent> {
    private final Model model;
    private final GameUnit main;

    public MouseController(Model model) {
        this.model = model;
        this.main = model.getMain();
    }

    @Override
    public void handle(MouseEvent mouseEvent) {
        if (mouseEvent.getEventType().equals(MouseEvent.MOUSE_DRAGGED)) {
            Cursor.setCursorX(mouseEvent.getSceneX());
            Cursor.setCursorY(mouseEvent.getSceneY());
        } else if (mouseEvent.getEventType().equals(MouseEvent.MOUSE_CLICKED)) {
            main.onAttack();
        }
    }
}
