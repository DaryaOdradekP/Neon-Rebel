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
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NRApp extends Application {
    private static final Logger logger = LoggerFactory.getLogger(NRApp.class);

    private GameView gameView;
    private MenuView menuView;
    private final GameSettings gameSettings = new GameSettings();
    private final UnitManager unitManager = new UnitManager();
    private GameUnit main;
    private ClientServerCom com;

    private Model model;

    @Override
    public void start(Stage stage) {
        logger.info("Application started");
        menuView = new MenuView(
                stage,
                () -> startSinglePlayer(stage),
                () -> loadSinglePlayer(stage),
                (serverAddress, port) -> hostMultiPlayer(stage, port),
                (serverAddress, port) -> connectMultiPlayer(stage, serverAddress, port),
                gameSettings
        );

        stage.setTitle("Neon Rebel");

        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint("");

        menuView.show();
    }

    private void startGame(Stage stage, boolean multiplayer, boolean loadSave) {
        unitManager.reset();
        logger.debug("Unit manager reset");

        if (!multiplayer) {
            main = createMainUnit();

            GameUnit[] players = new GameUnit[]{main};
            EnemyAI ai = new EnemyAI(players, unitManager);

            model = new SinglePlayerModel(main, unitManager, ai);
            logger.debug("Singleplayer model created");

            if (loadSave) {
                model.loadGame();
                logger.info("Save file applied to singleplayer game");
            }
        }

        model.loadLevels(new ItemService(com), "savegame.txt");

        if (loadSave) {
            model.loadGame();
        }

        logger.info("Levels loaded");

        // TODO remove test coins before final version
        main.addCoins(100);

        gameView = new GameView(
                model,
                () -> startGame(stage, multiplayer, loadSave),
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
        logger.info("Starting new singleplayer game");
        startGame(stage, false, false);
    }

    private void loadSinglePlayer(Stage stage) {
        logger.info("Loading singleplayer game from save file");
        startGame(stage, false, true);
    }

    private void hostMultiPlayer(Stage stage, int port) {
        logger.info("Hosting multiplayer game on port {}", port);
        new ServerNetworking(port).host();

        main = createMainUnit();
        GameUnit secondPlayer = new GameUnit(
                200,
                100,
                true,
                main.getId() == 1 ? 2 : 1,
                main.getId() == 1 ? Units.DR_WILLIAMS : Units.DETECTIVE
        );

        GameUnit[] players = new GameUnit[]{main, secondPlayer};
        EnemyAI ai = new EnemyAI(players, unitManager);

        model = new ClientModel(players, unitManager, ai);
        model.loadGame();

        com = new ClientServerCom("localhost", model, main, port, unitManager);
        com.start();

        while (!com.isReady()) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        startGame(stage, true, false);
    }

    private void connectMultiPlayer(Stage stage, String serverAddress, int port) {
        logger.info("Connecting to server {}:{}", serverAddress, port);

        main = createMainUnit();
        GameUnit secondPlayer = new GameUnit(
                200,
                100,
                true,
                main.getId() == 1 ? 2 : 1,
                main.getId() == 1 ? Units.DR_WILLIAMS : Units.DETECTIVE
        );

        GameUnit[] players = new GameUnit[]{main, secondPlayer};
        EnemyAI ai = new EnemyAI(players, unitManager);

        model = new ClientModel(players, unitManager, ai);
        model.loadGame();

        com = new ClientServerCom(serverAddress, model, main, port, unitManager);
        com.start();

        while (!com.isReady()) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                logger.error("Interrupted while waiting for client connection", e);
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        }

        startGame(stage, true, false);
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
        }

        GameUnit unit = new GameUnit(100, 100, true, id, selectedUnit);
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
}
