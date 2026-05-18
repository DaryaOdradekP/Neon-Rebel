package cz.cvut.fel.pjv.GraphicsModel.controller;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.GraphicsModel.view.GameView;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.utils.Constants;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

/**
 * Handles mouse input during gameplay.
 * <p>
 * This controller updates the global cursor position when the mouse moves
 * and triggers the main player's attack when the mouse is clicked.
 * Mouse input is ignored while blocking overlays are open.
 */
public class MouseController implements EventHandler<MouseEvent> {
    private final Model model;
    private final GameUnit main;
    private final GameView gameView;

    /**
     * Creates a mouse controller.
     *
     * @param model game model connected to this controller
     * @param main main player controlled by mouse input
     * @param gameView game view used to check current UI state
     */
    public MouseController(Model model, GameUnit main, GameView gameView) {
        this.model = model;
        this.main = main;
        this.gameView = gameView;
    }

    /**
     * Handles JavaFX mouse events.
     * <p>
     * Mouse movement updates cursor coordinates relative to the current room.
     * Mouse clicks trigger the main player's attack.
     *
     * @param mouseEvent mouse event
     */
    @Override
    public void handle(MouseEvent mouseEvent) {
        if (gameView.isPaused()
                || gameView.isInventoryOpen()
                || gameView.isTraderOpen()
                || gameView.isControlsOpen()
                || gameView.isSettingsOpen()) {
            return;
        }

        double offsetX = (Constants.WINDOW_WIDTH - Constants.getRoomWidth()) / 2.0;
        double offsetY = (Constants.WINDOW_HEIGHT - Constants.getRoomHeight()) / 2.0;

        if (mouseEvent.getEventType().equals(MouseEvent.MOUSE_MOVED)) {
            Cursor.setCursorX(mouseEvent.getSceneX() - offsetX);
            Cursor.setCursorY(mouseEvent.getSceneY() - offsetY);
        } else if (mouseEvent.getEventType().equals(MouseEvent.MOUSE_CLICKED)) {
            main.onAttack();
        }
    }
}
