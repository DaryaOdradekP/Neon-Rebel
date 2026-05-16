package cz.cvut.fel.pjv.GraphicsModel.controller;


import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.GraphicsModel.view.GameView;
import javafx.animation.AnimationTimer;

public class TimerController extends AnimationTimer {
    private final Model model;
    private final GameView gameView;
    private long prevTick;
    private long prev30thTick;
    private long maxTickTime = 0;

    public TimerController(Model model, GameView gameView) {
        this.model = model;
        this.gameView = gameView;
    }

    @Override
    public void handle(long now) {
        if (now - prev30thTick > 450_000_000) {
            prev30thTick = now;

            if (gameView.shouldUpdateGame()) {
                model.updateDeathState();
                model.updateDeathVisuals(now);
            }

            maxTickTime = 0;
        }

        if (now - prevTick > 15_000_000) {
            prevTick = now;

            if (gameView.shouldUpdateGame()) {
                model.update();
            }

            gameView.render(now);
        }

    }

}