package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.GraphicsModel.view.GameView;
import cz.cvut.fel.pjv.GraphicsModel.view.MenuView;
import cz.cvut.fel.pjv.ServerClient.Client.ClientModel;
import cz.cvut.fel.pjv.ServerClient.Client.ClientServerCom;
import cz.cvut.fel.pjv.ServerClient.Server.ServerNetworking;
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
    private final GameUnit main = new GameUnit(100, 100, true, 1, Units.DETECTIVE);
    private ClientServerCom com;

    private Model model;

    @Override
    public void start(Stage stage) {
        menuView = new MenuView(
                stage,
                () -> startSinglePlayer(stage),
                (serverAddress, port) -> hostMultiPlayer(stage, port),
                (serverAddress, port) -> connectMultiPlayer(stage, serverAddress, port),
                gameSettings
        );

        stage.setTitle("Neon Rebel");

        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint("");
        main.setAttack(new Attack(main, Attacks.PUNCTURE, unitManager));
        main.setSkill(new Dash(main, 200, 180));

        menuView.show();
    }

    private void startGame(Stage stage, boolean multiplayer) {
        unitManager.reset();

        if (multiplayer) {

        } else {
            GameUnit[] players = new GameUnit[]{main};
            EnemyAI ai = new EnemyAI(players, unitManager);
            model = new SinglePlayerModel(main, unitManager, ai);
            model.loadGame();
        }

        model.loadLevels(new ItemService(), "savegame.txt");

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

        if (multiplayer) {
            gameView.getKbdController().setCom(com);
        }

        gameView.setMenuView(menuView);
        gameView.show(stage);
    }

    private void startSinglePlayer(Stage stage) {
        startGame(stage, false);
    }

    private void hostMultiPlayer(Stage stage, int port) {
        new ServerNetworking(port).host();
        GameUnit[] players;

        GameUnit secondPlayer = new GameUnit(200, 100, true, 2, Units.DETECTIVE);
        players = new GameUnit[]{main, secondPlayer};
        EnemyAI ai = new EnemyAI(players, unitManager);

        model = new ClientModel(players, unitManager, ai);
        model.loadGame();
        com = new ClientServerCom("localhost", model, main, port, unitManager);
        com.start();

        startGame(stage, true);
    }

    private void connectMultiPlayer(Stage stage, String serverAddress, int port) {
        System.out.println("Connecting to " + serverAddress + ":" + port);
        GameUnit[] players;

        GameUnit secondPlayer = new GameUnit(200, 100, true, 2, Units.DETECTIVE);
        players = new GameUnit[]{main, secondPlayer};
        EnemyAI ai = new EnemyAI(players, unitManager);

        model = new ClientModel(players, unitManager, ai);
        model.loadGame();
        com = new ClientServerCom(serverAddress, model, main, port, unitManager);
        com.start();
        while (!com.isReady()) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        startGame(stage, true);
    }
}
