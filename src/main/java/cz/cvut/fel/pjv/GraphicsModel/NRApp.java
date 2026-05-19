package cz.cvut.fel.pjv.GraphicsModel;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.cvut.fel.pjv.GraphicsModel.view.GameView;
import cz.cvut.fel.pjv.GraphicsModel.view.MenuView;
import cz.cvut.fel.pjv.ServerClient.Client.ClientModel;
import cz.cvut.fel.pjv.ServerClient.Client.ClientServerCom;
import cz.cvut.fel.pjv.ServerClient.Server.ServerNetworking;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemService;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.Attacks;
import cz.cvut.fel.pjv.impl.unit.ability.ChainLighting;
import cz.cvut.fel.pjv.impl.unit.ability.FireBall;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.Dash;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.DoubleHold;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.Heal;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.ReactiveShield;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import cz.cvut.fel.pjv.impl.utils.Constants;
import cz.cvut.fel.pjv.save.GameData;
import cz.cvut.fel.pjv.save.ItemData;
import cz.cvut.fel.pjv.save.PlayerData;
import cz.cvut.fel.pjv.save.StatsData;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;

/**
 * Main JavaFX application class for Neon Rebel.
 * <p>
 * This class initializes the application window, creates the main menu,
 * starts singleplayer and multiplayer sessions, creates player units according
 * to the selected loadout, loads level data and opens the main game view.
 */
public class NRApp extends Application {
    private static final Logger logger = LoggerFactory.getLogger(NRApp.class);

    private static final String LOCALHOST = "localhost";
    private static final String LEVEL_SAVE_FILE = "savegame.txt";
    private static final String SAVE_FILE = "savegame.json";

    private static final int CONNECTION_WAIT_MILLIS = 500;
    private static final int MAIN_PLAYER_X = 100;
    private static final int OTHER_PLAYER_X = 200;
    private static final int PLAYER_Y = 100;

    private GameView gameView;
    private MenuView menuView;
    private GameSession session;
    private ServerNetworking server;

    private final GameSettings gameSettings = new GameSettings();
    private final UnitManager unitManager = new UnitManager();

    /**
     * Player data loaded from save file.
     * <p>
     * It is applied only when the next singleplayer game is started.
     */
    private PlayerData loadedPlayerData = null;

    /**
     * Initializes the primary JavaFX stage and shows the main menu.
     *
     * @param stage primary stage provided by the JavaFX runtime
     */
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

    private void startSinglePlayer(Stage stage) {
        logger.info("Starting singleplayer game");
        startGame(stage, createSinglePlayerSession());
    }

    /**
     * Loads saved player data without starting the game.
     * <p>
     * Only player stats and inventory are later applied. Saved position, room
     * and level are intentionally ignored.
     */
    private void loadSinglePlayer(Stage stage) {
        logger.info("Loading player data from save file");
        loadedPlayerData = loadSavedPlayerDataForSelectedCharacter();
    }

    private void hostMultiPlayer(Stage stage, int port) {
        logger.info("Hosting multiplayer game on port {}", port);
        startServer(port);
        connectMultiplayer(stage, LOCALHOST, port);
    }

    private void connectMultiPlayer(Stage stage, String serverAddress, int port) {
        logger.info("Connecting to server {}:{}", serverAddress, port);
        connectMultiplayer(stage, serverAddress, port);
    }

    private void startGame(Stage stage, GameSession session) {
        managePrevSession(this.session);

        this.session = session;

        loadLevels(session.model(), session.com());
        showGame(stage, session);
    }

    private GameSession createSinglePlayerSession() {
        unitManager.reset();
        logger.debug("Unit manager reset");

        GameUnit main = createMainUnit(true);
        GameUnit[] players = {main};

        EnemyAI ai = new EnemyAI(players, unitManager);
        Model model = new SinglePlayerModel(main, unitManager, ai);

        logger.debug("Singleplayer model created");

        return new GameSession(model, main, null, false);
    }

    private void startServer(int port) {
        if (server != null) {
            server.stop();
        }

        server = new ServerNetworking(port);
        server.host();
    }

    private void connectMultiplayer(Stage stage, String serverAddress, int port) {
        GameSession session = createMultiplayerSession(serverAddress, port);
        waitForConnectionThenStart(stage, session);
    }

    private GameSession createMultiplayerSession(String serverAddress, int port) {
        unitManager.reset();
        logger.debug("Unit manager reset");

        GameUnit main = createMainUnit(false);
        GameUnit secondPlayer = createSecondPlayer(main);
        GameUnit[] players = {main, secondPlayer};

        EnemyAI ai = new EnemyAI(players, unitManager);
        Model model = new ClientModel(players, unitManager, ai);

        ClientServerCom com = new ClientServerCom(serverAddress, model, main, port, unitManager);
        com.start();

        return new GameSession(model, main, com, true);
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
                logger.error("Interrupted while waiting for client connection", e);
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        }
    }

    private void loadLevels(Model model, ClientServerCom com) {
        model.loadLevels(new ItemService(com), LEVEL_SAVE_FILE);
        logger.info("Levels loaded");
    }

    private void showGame(Stage stage, GameSession session) {
        gameView = new GameView(
                session.model(),
                stage,
                gameSettings,
                session.main(),
                unitManager
        );

        if (session.isMultiplayer()) {
            gameView.getKbdController().setCom(session.com());
        }

        gameView.setMenuView(menuView);
        gameView.show(stage);
    }

    private GameUnit createMainUnit(boolean applyLoadedData) {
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

        GameUnit unit = new GameUnit(MAIN_PLAYER_X, PLAYER_Y, true, id, selectedUnit);
        unit.setAttack(createSelectedAttack(unit));
        unit.setSkill(createSelectedSkill(unit));

        if (applyLoadedData && loadedPlayerData != null) {
            applyLoadedPlayerData(unit);
            loadedPlayerData = null;
        } else {
            unit.setCoins(Constants.STARTING_COINS);
        }

        return unit;
    }

    private GameUnit createSecondPlayer(GameUnit main) {
        int secondPlayerId = main.getId() == 1 ? 2 : 1;
        Units secondPlayerUnit = main.getId() == 1 ? Units.DR_WILLIAMS : Units.DETECTIVE;

        return new GameUnit(OTHER_PLAYER_X, PLAYER_Y, true, secondPlayerId, secondPlayerUnit);
    }

    private PlayerData loadSavedPlayerDataForSelectedCharacter() {
        try {
            GameData gameData = new ObjectMapper().readValue(new File(SAVE_FILE), GameData.class);
            PlayerData playerData = findSelectedPlayerData(gameData);

            if (playerData == null) {
                logger.warn("No saved data found for selected character");
                return null;
            }

            logger.info("Loaded player data from {}", SAVE_FILE);
            return playerData;
        } catch (IOException e) {
            logger.error("Failed to load player data from {}", SAVE_FILE, e);
            return null;
        }
    }

    private PlayerData findSelectedPlayerData(GameData gameData) {
        if (gameData == null || gameData.getPlayers() == null) {
            return null;
        }

        int selectedPlayerId = selectedCharacterId();

        for (PlayerData playerData : gameData.getPlayers()) {
            if (playerData.getId() == selectedPlayerId) {
                return playerData;
            }
        }

        return null;
    }

    private int selectedCharacterId() {
        return switch (menuView.getPlayerLoadout().getCharacter()) {
            case DETECTIVE -> 1;
            case DR_WILLIAMS -> 2;
        };
    }

    private void applyLoadedPlayerData(GameUnit unit) {
        applyLoadedStats(unit);
        applyLoadedItems(unit);
    }

    private void applyLoadedStats(GameUnit unit) {
        StatsData stats = loadedPlayerData.getStats();

        if (stats == null) {
            return;
        }

        unit.setMaxHealth(stats.getMaxHealth());
        unit.setHealth(stats.getHealth());

        unit.setMaxConcentrationPoints(stats.getMaxConcentrationPoints());
        unit.setConcentrationPoints(stats.getConcentrationPoints());

        unit.setCoins(stats.getCoins());

        unit.setDamageDealt(stats.getDamageDealt());
        unit.setReach(stats.getRange());
        unit.setSpeed(stats.getUnitOfSpeed());
        unit.setManaAccumulated(stats.getManaAccumulated());
        unit.setTotalGoldCollected(stats.getTotalGoldCollected());

        logger.info(
                "Applied loaded stats: hp={}/{}, cp={}/{}, coins={}",
                unit.getHealth(),
                unit.getMaxHealth(),
                unit.getConcentrationPoints(),
                unit.getMaxConcentrationPoints(),
                unit.getCoins()
        );
    }

    private void applyLoadedItems(GameUnit unit) {
        if (loadedPlayerData.getItems() == null) {
            return;
        }

        unit.clearInventory();

        for (ItemData itemData : loadedPlayerData.getItems()) {
            restoreLoadedItem(unit, itemData);
        }

        logger.info("Applied {} loaded items", loadedPlayerData.getItems().size());
    }

    private void restoreLoadedItem(GameUnit unit, ItemData itemData) {
        if (itemData == null) {
            return;
        }

        ItemType itemType = ItemType.fromCodeName(itemData.getCodeName());

        if (itemType == null) {
            logger.warn("Saved inventory item {} is unknown", itemData.getCodeName());
            return;
        }

        Item item = new Item(itemType, 0);

        if (unit.addItemToInventory(item)) {
            unit.registerCollectedItem(itemType);
        }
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

    /**
     * Groups all objects needed to start and display one game session.
     *
     * @param model game model used by the session
     * @param main player controlled by this application instance
     * @param com network communication object, or {@code null} in singleplayer
     * @param isMultiplayer whether this session uses multiplayer networking
     */
    private record GameSession(
            Model model,
            GameUnit main,
            ClientServerCom com,
            boolean isMultiplayer
    ) {
    }

    private void managePrevSession(GameSession session) {
        if (session != null && session.com != null) {
            session.com().stop();
        }
    }
}
