package cz.cvut.fel.pjv.GraphicsModel;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.Interactables.*;
import cz.cvut.fel.pjv.impl.LevelObject.GetLevelDataFromFile;
import cz.cvut.fel.pjv.impl.LevelObject.Room;
import cz.cvut.fel.pjv.impl.items.*;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.ImgSrcData;
import cz.cvut.fel.pjv.impl.unit.units.States;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import cz.cvut.fel.pjv.impl.utils.Constants;
import cz.cvut.fel.pjv.save.GameData;
import cz.cvut.fel.pjv.save.ItemData;
import cz.cvut.fel.pjv.save.PlayerData;
import cz.cvut.fel.pjv.save.StatsData;
import cz.cvut.fel.pjv.impl.LevelObject.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;

public abstract class Model {

    protected static final String SAVE_FILE_PATH = "savegame.json";
    public final String LEVEL_SAVE_FILE_PATH = "savegame.txt";
    protected GetLevelDataFromFile levelSaver;
    protected Level[] levels;
    protected final GameUnit[] players;
    protected Level currentLevel;
    protected int currentLevelId = 0;
    protected final EnemyAI ai;

    private GameUnit[] inDeathState;
    private final LinkedList<GameItem> deathVisuals = new LinkedList<>();
    private final Map<GameUnit, Long> deathAnimVis = new HashMap<>();

    protected final UnitManager unitManager;

    private static final Logger logger = LoggerFactory.getLogger(Model.class);

    public Model(GameUnit[] players, UnitManager unitManager, EnemyAI ai) {
        this.players = players;
        this.unitManager = unitManager;
        this.ai = ai;
    }

    public abstract void update();

    public abstract Interactable interact(GameUnit player);

    public void initRoom(char name) {
        clearDeathVisuals();
        if (currentLevel.hasRoomName(name)) {
            currentLevel.initRoom(name, currentLevel.getCurrentRoom().getName());
        } else if (++currentLevelId < levels.length) {
            currentLevel = levels[currentLevelId];
            currentLevel.initRoom('Z', (char) 0); // init start room of the next level
        }
        Room currentRoom = currentLevel.getCurrentRoom();
        if (!currentRoom.isCleared()) {
            logger.info("Setting enemies {}", currentRoom.getEnemies().length);
            for (GameUnit unit : currentRoom.getEnemies()) {
                unitManager.addUnit(unit);
            }
        }
        else {
            logger.info("Room is cleared");
        }
    }

    public void saveGame() {
        GameData gameData = createGameData();
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

        try {
            objectMapper.writeValue(new File(SAVE_FILE_PATH), gameData);
            logger.info("Game saved to {}", SAVE_FILE_PATH);
        } catch (IOException e) {
            logger.error("Failed to save game to {}", SAVE_FILE_PATH, e);
        }
    }

    public void loadGame() {
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            GameData gameData = objectMapper.readValue(new File(SAVE_FILE_PATH), GameData.class);

            if (levels == null || levels.length == 0) {
                logger.error("Cannot load game save because levels are not loaded");
                return;
            }

            currentLevelId = gameData.getCurrentLevelId();

            if (currentLevelId < 0 || currentLevelId >= levels.length) {
                logger.warn("Saved level id {} is invalid, using level 0", currentLevelId);
                currentLevelId = 0;
            }

            currentLevel = levels[currentLevelId];

            char roomName = gameData.getCurrentRoomName();
            if (roomName == 0) {
                logger.warn("Saved room name is empty, using start room Z");
                roomName = 'Z';
            }

            currentLevel.initRoom(roomName, (char) 0);
            applyGameData(gameData);

            logger.info("Game loaded from {}, level {}, room {}", SAVE_FILE_PATH, currentLevelId, roomName);
        } catch (IOException e) {
            logger.error("Failed to load game from {}", SAVE_FILE_PATH, e);
        }
    }

    public void loadLevels(ItemService itemService, String fileName) {
        try {
            levelSaver = new GetLevelDataFromFile(fileName, players, ai, itemService, unitManager);
            levels = levelSaver.initLevels();
        } catch (FileNotFoundException e) {
            logger.error("Level file {} was not found", fileName, e);
            throw new RuntimeException(e);
        }

        if (levels == null || levels.length == 0) {
            logger.error("Could not load levels from {}", fileName);
            return;
        }
        currentLevel = levels[0];
        currentLevelId = 0;
        currentLevel.initRoom('Z', (char) 0);
        for (GameUnit unit : currentLevel.getCurrentRoom().getEnemies()) {
            unitManager.addUnit(unit);
        }
        for (GameUnit player : players) {
            unitManager.addUnit(player);
        }
        logger.info("Loaded {} levels from {}", levels.length, fileName);
    }

    private GameData createGameData() {
        GameData gameData = new GameData();
        List<PlayerData> playerDataList = new ArrayList<>();

        for (GameUnit player : players) {
            playerDataList.add(createPlayerData(player));
        }

        gameData.setPlayers(playerDataList);
        gameData.setCurrentLevelId(currentLevelId);

        if (currentLevel != null && currentLevel.getCurrentRoom() != null) {
            gameData.setCurrentRoomName(currentLevel.getCurrentRoom().getName());
        } else {
            gameData.setCurrentRoomName('Z');
        }

        return gameData;
    }

    private void applyGameData(GameData gameData) {
        if (gameData == null || gameData.getPlayers() == null) {
            return;
        }

        for (int i = 0; i < players.length && i < gameData.getPlayers().size(); i++) {
            applyPlayerData(gameData.getPlayers().get(i), players[i]);
        }
    }

    private PlayerData createPlayerData(GameUnit unit) {
        PlayerData playerData = new PlayerData();

        int unitId = unit.getId();

        playerData.setId(unitId);
        playerData.setUnitType(unit.getClass().getSimpleName());
        playerData.setOwnerId(unitId);
        playerData.setPosX(unit.getPosX());
        playerData.setPosY(unit.getPosY());
        playerData.setStats(createStatsData(unit));
        playerData.setItems(createItemDataList(unit));

        return playerData;
    }

    private StatsData createStatsData(GameUnit unit) {
        StatsData statsData = new StatsData();

        statsData.setHealth(unit.getHealth());
        statsData.setMaxHealth(unit.getMaxHealth());
        statsData.setConcentrationPoints(unit.getConcentrationPoints());
        statsData.setMaxConcentrationPoints(unit.getMaxConcentrationPoints());
        statsData.setCoins(unit.getCoins());

        statsData.setDamageDealt(unit.getDamageDealt());
        statsData.setRange(unit.getReach());
        statsData.setUnitOfSpeed(unit.getSpeed());
        statsData.setManaAccumulated(unit.getManaAccumulated());
        statsData.setTotalGoldCollected(unit.getTotalGoldCollected());

        return statsData;
    }

    private List<ItemData> createItemDataList(GameUnit unit) {
        List<ItemData> itemDataList = new ArrayList<>();

        for (Item item : unit.getInventory().getItems()) {
            itemDataList.add(createItemData(item, unit.getId()));
        }

        return itemDataList;
    }

    private ItemData createItemData(Item item, int ownerId) {
        ItemData itemData = new ItemData();

        itemData.setCodeName(item.getCodeName());
        itemData.setCount(1);
        itemData.setOwner(ownerId);

        return itemData;
    }

    private void applyPlayerData(PlayerData playerData, GameUnit unit) {
        if (playerData == null || unit == null) {
            return;
        }

        unit.setPosX(playerData.getPosX());
        unit.setPosY(playerData.getPosY());
        applyStatsData(playerData.getStats(), unit);
        applyItemDataList(playerData.getItems(), unit);
    }

    private void applyStatsData(StatsData statsData, GameUnit unit) {
        if (statsData == null || unit == null) {
            return;
        }

        unit.setMaxHealth(statsData.getMaxHealth());
        unit.setHealth(statsData.getHealth());

        unit.setMaxConcentrationPoints(statsData.getMaxConcentrationPoints());
        unit.setConcentrationPoints(statsData.getConcentrationPoints());

        unit.setCoins(statsData.getCoins());

        unit.setDamageDealt(statsData.getDamageDealt());
        unit.setReach(statsData.getRange());
        unit.setSpeed(statsData.getUnitOfSpeed());
        unit.setManaAccumulated(statsData.getManaAccumulated());
        unit.setTotalGoldCollected(statsData.getTotalGoldCollected());
    }

    private void applyItemDataList(List<ItemData> itemDataList, GameUnit unit) {
        if (itemDataList == null || unit == null) {
            return;
        }

        unit.clearInventory();

        for (ItemData itemData : itemDataList) {
            restoreItem(itemData, unit);
        }
    }

    private void restoreItem(ItemData itemData, GameUnit unit) {
        if (itemData == null || unit == null) {
            return;
        }

        ItemType itemType = ItemType.fromCodeName(itemData.getCodeName());
        if (itemType == null) {
            return;
        }

        Item item = new Item(itemType, 0);
        unit.addItemToInventory(item);
        unit.registerCollectedItem(itemType);
    }

    public Level[] getLevels() {
        return levels;
    }

    public GameUnit[] getPlayers() {
        return players;
    }

    public Drawable[] getDrawables() {
        LinkedList<Drawable> drawables = new LinkedList<>();
        // room bgr
        drawables.add(new Drawable(currentLevel.getCurrentRoom().getBgr(), Constants.getRoomXmin(), Constants.getRoomYmin()));

        for (Door door : currentLevel.getCurrentRoom().getDoors()) {
            drawables.add(new Drawable(door.imgId, door.getPosX(), door.getPosY()));
        }
        for (GameItem interactable : currentLevel.getCurrentRoom().getInteractables()) {
            if (interactable instanceof ItemPickup itemPickup && itemPickup.isCollected()) {
                continue;
            }

            drawables.add(new Drawable(interactable.imgId, interactable.getPosX(), interactable.getPosY()));
        }

        return drawables.toArray(new Drawable[0]);
    }

    public UnitDrawable[] getUnitDrawables(long now) {
        LinkedList<UnitDrawable> drawables = new LinkedList<>();
        boolean change = false, moving = false;
        int state = 0;
        for (GameUnit unit : unitManager.get()) {
            drawables.add(new UnitDrawable(unit.imgId, unit.getPosX(), unit.getPosY(), Math.toDegrees(unit.getDirection()), getSrcData(unit, now)));
        }
        for (GameUnit item : deathAnimVis.keySet()) {
            drawables.add(new UnitDrawable(item.imgId, item.posX, item.posY, 90, item.state.animDat.getDeathFrame()));
        }

        return drawables.toArray(new UnitDrawable[0]);
    }

    public void updateDeathVisuals(long now) {
//        for (GameUnit unit : inDeathState) {
//            deathVisuals.add(new GameItem(unit.posX, unit.posY, unit.imgId));
//        }
        for (GameUnit unit : inDeathState) {
            deathAnimVis.put(unit, now);
        }
    }

    public void clearDeathVisuals() {
//        deathVisuals.clear();
        deathAnimVis.clear();
    }

    public void updateDeathState() {
        inDeathState = unitManager.updateUnitStatus();
    }

    private ImgSrcData getSrcData(GameUnit unit, long now) {
        ImgSrcData ret;
        updateState(unit, now);
        ret = unit.state.getSrcData();
        return ret;

    }

    public void updateState(GameUnit unit, long now) {
        boolean change = false;
        if (unit.state.state == States.HIT) {
            if (unit.state.prevState != States.HIT) {
                int hitFrameCount = unit.state.animDat.getHitFrameCount();
                if (hitFrameCount > 0) {
                    Random rnd = new Random();
                    unit.state.StateId = rnd.nextInt(hitFrameCount);
                } else {
                    // Some units do not define dedicated hit frames; fallback to base frame.
                    unit.state.StateId = 0;
                }
                unit.state.prevState = States.HIT;
                logger.debug("Unit {} entered HIT state", unit.getId());
            } else {
                if (now - unit.state.prevAnimTick > unit.state.animDat.getHitCoolDown()) {
                    unit.state.setState(States.IDLE);
                }
            }
        }
        else if (unit.state.state == States.SHOOTING) {
            change = (now - unit.state.prevAnimTick > unit.state.animDat.getShootCoolDown());
            if (change) unit.state.StateId++;
            if (unit.state.StateId >= unit.state.animDat.getShootFrameCount())  {
                unit.state.setState(States.IDLE);
                unit.state.prevState = States.SHOOTING;
            }
        }
        else if (unit.getVx() != 0 || unit.getVy() != 0) {
            change = (now - unit.state.prevAnimTick > unit.state.animDat.getCoolDown());
            if (change) unit.state.StateId++;
            if (unit.state.state != States.MOVING) {
                unit.state.setPrevState(unit.state.state);
                unit.state.setState(States.MOVING);
            }
        } else {
            unit.state.setPrevState(unit.state.state);
            unit.state.state = States.IDLE;
        }

        if (change) unit.state.prevAnimTick = now;
    }

    public Trader getAvailableTrader(GameUnit player) {
        Room current = currentLevel.getCurrentRoom();

        for (Interactable interactable : current.getInteractables()) {
            if (interactable instanceof Trader trader && trader.canInteractWith(player)) {
                return trader;
            }
        }

        return null;
    }

    public GameUnit getMain() {
        if (players.length == 0) {
            throw new IllegalStateException("No players available in model");
        }

        return players[0];
    }

    public EnergyDrinkMachine getAvailableEnergyDrinkMachine(GameUnit player) {
        Room current = currentLevel.getCurrentRoom();

        for (Interactable interactable : current.getInteractables()) {
            if (interactable instanceof EnergyDrinkMachine machine && machine.canInteractWith(player)) {
                return machine;
            }
        }

        return null;
    }

    public String getInteractionHint(GameUnit player) {
        if (player == null) {
            return null;
        }

        Room current = currentLevel.getCurrentRoom();

        for (Interactable interactable : current.getInteractables()) {
            if (!interactable.canInteractWith(player)) {
                continue;
            }

            if (interactable instanceof Trader) {
                return "Press E to trade";
            }

            if (interactable instanceof EnergyDrinkMachine) {
                return "Press E to use machine";
            }

            if (interactable instanceof ItemPickup itemPickup) {
                if (itemPickup.getItem().getType() == ItemType.SECRET_KEY) {
                    return "Press E to pick up key";
                }

                return "Press E to pick up item";
            }

            return "Press E to interact";
        }

        for (Door door : current.getDoors()) {
            if (door instanceof SecretDoor secretDoor) {
                if (!secretDoor.isPlayerInRange(player)) {
                    continue;
                }

                if (!player.hasItem(ItemType.SECRET_KEY)) {
                    return "Secret room requires a key";
                }

                if (!current.isCleared()) {
                    return "Clear the room first";
                }

                return "Press E to enter secret room";
            }

            if (!door.canInteractWith(player)) {
                continue;
            }

            if (!current.isCleared()) {
                return "Clear the room first";
            }

            return "Press E to enter";
        }

        return null;
    }

}
