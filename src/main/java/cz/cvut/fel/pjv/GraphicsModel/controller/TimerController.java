package cz.cvut.fel.pjv.GraphicsModel.controller;


import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.GraphicsModel.view.GameView;
import javafx.animation.AnimationTimer;

public class TimerController extends AnimationTimer {
    private final Model model;
    private final GameView gameView;
    private long prevTick;
    private long tickcount = 0;

    public TimerController(Model model, GameView gameView) {
        this.model = model;
        this.gameView = gameView;
    }

    @Override
    public void handle(long now) {
        if (now - prevTick > 15_000_000) {
            tickcount++;
            prevTick = now;
            model.update(tickcount);
            gameView.render();
        }
    }

}