package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.GraphicsModel.view.GameView;
import cz.cvut.fel.pjv.GraphicsModel.view.MenuView;
import cz.cvut.fel.pjv.impl.items.ItemService;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.Attacks;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.Dash;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import javafx.application.Application;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

public class NRApp extends Application {
    private GameView gameView;
    private MenuView menuView;
    private final GameSettings gameSettings = new GameSettings();
    private final UnitManager unitManager = new UnitManager();

    @Override
    public void start(Stage stage) {
        menuView = new MenuView(
                stage,
                () -> startSinglePlayer(stage),
                () -> startMultiPlayer(stage),
                gameSettings
        );

        stage.setTitle("Neon Rebel");

        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint("");

        menuView.show();
    }

    private void startGame(Stage stage, boolean multiplayer) {
        unitManager.reset();
        GameUnit main = new GameUnit(100, 100, true, 1, Units.DETECTIVE);

        GameUnit[] players;

        if (multiplayer) {
            GameUnit secondPlayer = new GameUnit(200, 100, true, 2, Units.DETECTIVE);
            players = new GameUnit[]{main, secondPlayer};
        } else {
            players = new GameUnit[]{main};
        }

        EnemyAI ai = new EnemyAI(players, unitManager);
        Model model = new SinglePlayerModel(main, unitManager, ai);

        model.loadGame();
        model.loadLevels(new ItemService(), "savegame.txt");

        main.setAttack(new Attack(main, Attacks.PUNCTURE, unitManager));
        main.setSkill(new Dash(main, 200, 180));

        System.out.println("Levels loaded");

        // TODO remove test coins before final version
        main.addCoins(100);

        gameView = new GameView(
                model,
                () -> startGame(stage, multiplayer),
                stage,
                gameSettings,
                main,
                unitManager
        );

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
