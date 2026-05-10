package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.GraphicsModel.view.GameView;
import cz.cvut.fel.pjv.GraphicsModel.view.MenuView;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.UnitStats;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import javafx.application.Application;
import javafx.stage.Stage;

public class NRApp extends Application {
    private GameView gameView;
    private MenuView menuView;
    private final GameSettings gameSettings = new GameSettings();

    @Override
    public void start(Stage stage) {
        menuView = new MenuView(
                stage,
                () -> startSinglePlayer(stage),
                () -> startMultiPlayer(stage),
                gameSettings
        );

        stage.setTitle("Neon Rebel");

        stage.setFullScreenExitKeyCombination(javafx.scene.input.KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint("");

        menuView.show();
    }

    private void startGame(Stage stage, boolean multiplayer) {
        GameUnit main = new GameUnit(100, 100, true, 1, Units.DETECTIVE);

        GameUnit[] players;

        if (multiplayer) {
            GameUnit secondPlayer = new GameUnit(200, 100, true, 2, Units.DETECTIVE);
            players = new GameUnit[]{main, secondPlayer};
        } else {
            players = new GameUnit[]{main};
        }

        Model model = new Model(players, main);

        model.loadGame();
        System.out.println("Levels loaded");

        main.addCoins(10);

        gameView = new GameView(model, () -> startGame(stage, multiplayer), stage, gameSettings);
        gameView.setMenuView(menuView);
        gameView.show(stage);
    }

    private void startSinglePlayer(Stage stage) {
        startGame(stage, false);
    }

    private void startMultiPlayer(Stage stage) {
        startGame(stage, true);
    }
}
