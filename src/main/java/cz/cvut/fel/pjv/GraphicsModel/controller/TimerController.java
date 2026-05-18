package cz.cvut.fel.pjv.GraphicsModel.controller;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.GraphicsModel.view.GameView;
import javafx.animation.AnimationTimer;

/**
 * Main game loop timer.
 * <p>
 * This controller periodically updates the game model, updates death animation
 * data and renders the current frame. Model updates are skipped when the game
 * view reports that a blocking overlay is open.
 */
public class TimerController extends AnimationTimer {
    private static final long DEATH_UPDATE_INTERVAL_NANOS = 450_000_000;
    private static final long FRAME_UPDATE_INTERVAL_NANOS = 15_000_000;

    private final Model model;
    private final GameView gameView;

    private long prevTick;
    private long prev30thTick;

    /**
     * Creates a timer controller for the given model and view.
     *
     * @param model game model updated by this timer
     * @param gameView game view rendered by this timer
     */
    public TimerController(Model model, GameView gameView) {
        this.model = model;
        this.gameView = gameView;
    }

    /**
     * Handles one JavaFX animation timer tick.
     * <p>
     * Death visuals are updated less frequently than the main game update.
     * Rendering happens every frame interval, even if the model update is paused.
     *
     * @param now current timestamp in nanoseconds
     */
    @Override
    public void handle(long now) {
        if (now - prev30thTick > DEATH_UPDATE_INTERVAL_NANOS) {
            prev30thTick = now;

            if (gameView.shouldUpdateGame()) {
                model.updateDeathState();
                model.updateDeathVisuals(now);
            }
        }

        if (now - prevTick > FRAME_UPDATE_INTERVAL_NANOS) {
            prevTick = now;

            if (gameView.shouldUpdateGame()) {
                model.update();
            }

            gameView.render(now);
        }
    }
}
