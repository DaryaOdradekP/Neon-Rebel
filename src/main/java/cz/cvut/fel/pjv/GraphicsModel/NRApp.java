package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.GraphicsModel.view.GameView;
import cz.cvut.fel.pjv.GraphicsModel.view.MenuView;
import cz.cvut.fel.pjv.ServerClient.Client.ClientModel;
import cz.cvut.fel.pjv.ServerClient.Client.ClientServerCom;
import cz.cvut.fel.pjv.ServerClient.Server.ServerNetworking;
import cz.cvut.fel.pjv.impl.items.ItemService;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.*;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.Dash;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.DoubleHold;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.Heal;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.ReactiveShield;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

public class NRApp extends Application {
    private static final String LOCALHOST = "localhost";
    private static final String LEVEL_SAVE_FILE = "savegame.txt";
    private static final int CONNECTION_WAIT_MILLIS = 500;
    private static final int MAIN_PLAYER_X = 100;
    private static final int OTHER_PLAYER_X = 200;
    private static final int PLAYER_Y = 100;
    private static final int TEST_STARTING_COINS = 100;

    private GameView gameView;
    private MenuView menuView;
    private final GameSettings gameSettings = new GameSettings();
    private final UnitManager unitManager = new UnitManager();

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

        menuView.show();
    }

    private void startGame(Stage stage, GameSession session) {
        Model model = session.model();
        GameUnit main = session.main();
        ClientServerCom com = session.com();

        loadLevels(model, com);
        giveDebugStartingCoins(main);
        showGame(stage, session);
    }

    private GameSession createSinglePlayerSession() {
        unitManager.reset();

        GameUnit main = createMainUnit();
        GameUnit[] players = {main};
        EnemyAI ai = new EnemyAI(players, unitManager);
        Model model = new SinglePlayerModel(main, unitManager, ai);
        model.loadGame();

        return new GameSession(model, main, null, false);
    }

    private void loadLevels(Model model, ClientServerCom com) {
        model.loadLevels(new ItemService(com), LEVEL_SAVE_FILE);

        System.out.println("Levels loaded");
    }

    private void giveDebugStartingCoins(GameUnit main) {
        // TODO remove test coins before final version
        main.addCoins(TEST_STARTING_COINS);
    }

    private void showGame(Stage stage, GameSession session) {
        Model model = session.model();
        GameUnit main = session.main();

        gameView = new GameView(
                model,
                () -> startGame(stage, session),
                stage,
                gameSettings,
                main,
                unitManager
        );

        if (session.isMultiplayer()) {
            gameView.getKbdController().setCom(session.com());
        }

        gameView.setMenuView(menuView);
        gameView.show(stage);
    }

    private void startSinglePlayer(Stage stage) {
        startGame(stage, createSinglePlayerSession());
    }

    private void hostMultiPlayer(Stage stage, int port) {
        startServer(port);
        connectMultiplayer(stage, LOCALHOST, port);
    }

    private void connectMultiPlayer(Stage stage, String serverAddress, int port) {
        System.out.println("Connecting to " + serverAddress + ":" + port);
        connectMultiplayer(stage, serverAddress, port);
    }

    private void startServer(int port) {
        new ServerNetworking(port).host();
    }

    private void connectMultiplayer(Stage stage, String serverAddress, int port) {
        GameSession session = createMultiplayerSession(serverAddress, port);
        waitForConnectionThenStart(stage, session);
    }

    private GameSession createMultiplayerSession(String serverAddress, int port) {
        unitManager.reset();

        GameUnit main = createMainUnit();
        GameUnit secondPlayer = createSecondPlayer(main);
        GameUnit[] players = {main, secondPlayer};
        EnemyAI ai = new EnemyAI(players, unitManager);

        Model model = new ClientModel(players, unitManager, ai);
        model.loadGame();
        ClientServerCom com = new ClientServerCom(serverAddress, model, main, port, unitManager);
        com.start();

        return new GameSession(model, main, com, true);
    }

    private GameUnit createSecondPlayer(GameUnit main) {
        int secondPlayerId = main.getId() == 1 ? 2 : 1;
        Units secondPlayerUnit = main.getId() == 1 ? Units.DR_WILLIAMS : Units.DETECTIVE;

        return new GameUnit(OTHER_PLAYER_X, PLAYER_Y, true, secondPlayerId, secondPlayerUnit);
    }

    private void waitForConnectionThenStart(Stage stage, GameSession session) {
        Thread connectionWaiter = new Thread(() -> {
            waitUntilReady(session.com());
            Platform.runLater(() -> startGame(stage, session));
        });
        connectionWaiter.setDaemon(true);
        connectionWaiter.start();
    }

    private void waitUntilReady(ClientServerCom com) {
        while (!com.isReady()) {
            try {
                Thread.sleep(CONNECTION_WAIT_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        }
    }

    private GameUnit createMainUnit() {
        int id;
        Units selectedUnit;
        switch (menuView.getPlayerLoadout().getCharacter()) {
            case DETECTIVE -> {
                selectedUnit = Units.DETECTIVE;
                id = 1;
            }
            case DR_WILLIAMS -> {
                selectedUnit = Units.DR_WILLIAMS;
                id = 2;
            }
            default -> {
                selectedUnit = Units.ELDERLY_MAN;
                id = 0;
            }
        };

        GameUnit unit = new GameUnit(MAIN_PLAYER_X, PLAYER_Y, true, id, selectedUnit);
        unit.setAttack(createSelectedAttack(unit));
        unit.setSkill(createSelectedSkill(unit));
        return unit;
    }

    private Attack createSelectedAttack(GameUnit unit) {
        return switch (menuView.getPlayerLoadout().getAttack()) {
            case PUNCTURE -> new Attack(unit, Attacks.PUNCTURE, unitManager);
            case PISTOL_SHOT -> new Attack(unit, Attacks.PISTOL_SHOT, unitManager);
            case CHAIN_LIGHTNING -> new ChainLighting(unit, Attacks.CHAIN_LIGHTNING, unitManager);
            case FIRE_BALL -> new FireBall(unit, Attacks.FIRE_BALL, unitManager);
        };
    }

    private Skill createSelectedSkill(GameUnit unit) {
        return switch (menuView.getPlayerLoadout().getSkill()) {
            case DASH -> new Dash(unit, 200, 180);
            case DOUBLE_HOLD -> new DoubleHold(unit, 180, 180);
            case HEAL -> new Heal(unit, 10, 180, unitManager);
            case REACTIVE_SHIELD -> new ReactiveShield(180, 180, unit, unitManager);
        };
    }

    private record GameSession(Model model, GameUnit main, ClientServerCom com, boolean isMultiplayer) {
    }
}
