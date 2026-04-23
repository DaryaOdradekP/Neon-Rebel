package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.GraphicsModel.view.GameView;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import javafx.application.Application;
import javafx.stage.Stage;

public class NRApp extends Application {
    private final GameUnit main = new GameUnit(100, 100, false ,1, Units.DETECTIVE);
    private final Model model = new Model(new GameUnit[]{main}, main);
    private GameView gameView;
//    private MenuView menuView;


    @Override
    public void start(Stage stage) throws Exception {
        model.loadGame();
        System.out.println("Levels loaded");
        gameView = new GameView(model);
        stage.setTitle("Dino Jump!");
        gameView.show(stage);
        stage.show();

    }
}
