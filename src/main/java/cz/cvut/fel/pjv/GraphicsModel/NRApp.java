package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.GraphicsModel.view.GameView;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.Attacks;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.Dash;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import javafx.application.Application;
import javafx.stage.Stage;

public class NRApp extends Application {
    private final GameUnit main = new GameUnit(100, 100, true ,1, Units.DETECTIVE);
    private final GameUnit[] players = {main};

    private GameView gameView;
//    private MenuView menuView;
    private final EnemyAI ai = new EnemyAI(players);
    private final Model model = new Model(players, main, ai);

    @Override
    public void start(Stage stage) throws Exception {
        model.loadGame();
        main.setAttack(new Attack(main, Attacks.PUNCTURE));
        main.setSkill(new Dash(main, 200, 180));
        System.out.println("Levels loaded");
        gameView = new GameView(model, ai);
        stage.setTitle("Dino Jump!");
        gameView.show(stage);
        stage.show();

    }
}
