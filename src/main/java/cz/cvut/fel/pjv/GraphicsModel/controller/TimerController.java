package cz.cvut.fel.pjv.GraphicsModel.controller;


import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.GraphicsModel.view.GameView;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import javafx.animation.AnimationTimer;

public class TimerController extends AnimationTimer {
    private final Model model;
    private final GameView gameView;
    private long prevTick;
    private long prev30thTick;
    private long maxTickTime = 0;
    private final EnemyAI ai;

    public TimerController(Model model, GameView gameView, EnemyAI ai) {
        this.model = model;
        this.gameView = gameView;
        this.ai = ai;
    }

    @Override
    public void handle(long now) {
        if (now - prev30thTick > 450_000_000) {
            prev30thTick = now;
            model.updateDeathState();
            model.updateDeathVisuals(now);
            maxTickTime = 0;
        }
        if (now - prevTick > 15_000_000) {
//            System.out.println(now - prevTick);
            prevTick = now;
            model.update();
            gameView.render(now);
            ai.update(now);

        }

    }

}