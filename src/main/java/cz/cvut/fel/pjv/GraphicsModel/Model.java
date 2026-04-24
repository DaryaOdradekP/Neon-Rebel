package cz.cvut.fel.pjv.GraphicsModel;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.LevelObject.GetLevelDataFromFile;
import cz.cvut.fel.pjv.impl.LevelObject.Room;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;
import cz.cvut.fel.pjv.impl.utils.Constants;
import cz.cvut.fel.pjv.save.GameData;
import cz.cvut.fel.pjv.save.ItemData;
import cz.cvut.fel.pjv.save.PlayerData;
import cz.cvut.fel.pjv.save.StatsData;
import cz.cvut.fel.pjv.impl.LevelObject.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class Model {

    private static final String SAVE_FILE_PATH = "savegame.json";
    private static final String LEVEL_SAVE_FILE_PATH = "savegame.txt";
    private GetLevelDataFromFile levelSaver;
    private Level[] levels;
    private final GameUnit[] players;
    private Level currentLevel;
    private final GameUnit main;
    private int currentLevelId = 0;

    private static final int afterDeathTick = 120;
    private GameUnit[] inDeathState;
    private final Map<GameItem, Long> deathVisuals = new HashMap<>();

    private static final Logger logger = LoggerFactory.getLogger(Model.class);

    public Model(GameUnit[] players, GameUnit main) {
        this.players = players;
        this.main = main;
    }

    public void update(long tick) {
        EnemyAI.update();
        for (GameUnit player : players) {
            player.update();
        }
        main.setDirection(LevelUnitPositions.angleToCursor(main));

        if (LevelUnitPositions.get().size() - players.length <= 0) currentLevel.getCurrentRoom().setCleared(true);
        for (GameUnit enemy : LevelUnitPositions.get()) {
            enemy.update();
        }

        if (tick % 30 == 0) {
            // on each 30th tick -> each half sec
            inDeathState = LevelUnitPositions.updateUnitStatus();
            updateDeathVisuals(tick);
        }
    }

    public void interact(GameUnit player) {
        Room current = currentLevel.getCurrentRoom();
        for (Interactable interactable : current.getInteractables()) {
            if (interactable.canInteractWith(player)) {
                interactable.onInteraction(player);
            }
        }

        if (!currentLevel.getCurrentRoom().isCleared()) {
            logger.info("Cannot interact with doors, the current room is not cleared. Enemies left {}", LevelUnitPositions.get().size());
            return;
        }
        char name;
        for (Door door : current.getDoors()) {
            if (door.canInteractWith(player)) {
                name = door.getName();
                if (currentLevel.hasRoomName(name)) {
                    currentLevel.initRoom(name);
                } else if (++currentLevelId < levels.length){
                    currentLevel = levels[currentLevelId];
                    currentLevel.initRoom('Z'); // init start room of the next level
                } else {
                    logger.info("All levels completed");
                }
            }
        }
    }

    public void saveGame() {
        GameData gameData = createGameData();
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

        try {
            levelSaver = new GetLevelDataFromFile(LEVEL_SAVE_FILE_PATH, players);
            levelSaver.saveData(currentLevelId);

            objectMapper.writeValue(new File(SAVE_FILE_PATH), gameData);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadGame() {
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            GameData gameData = objectMapper.readValue(new File(SAVE_FILE_PATH), GameData.class);
            applyGameData(gameData);
            levelSaver = new GetLevelDataFromFile(LEVEL_SAVE_FILE_PATH, players);
            levels = levelSaver.initLevels();
            if (levels == null || levels.length == 0) {
                System.err.println("ERROR: couldn't load levels");
                return;
            }
            currentLevel = levels[0];
            currentLevelId = 0;
            currentLevel.initRoom('Z');
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private GameData createGameData() {
        GameData gameData = new GameData();
        List<PlayerData> playerDataList = new ArrayList<>();

        for (int i = 0; i < players.length; i++) {
            playerDataList.add(createPlayerData(players[i], i));
        }

        gameData.setPlayers(playerDataList);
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

    private PlayerData createPlayerData(GameUnit unit, int ownerId) {
        PlayerData playerData = new PlayerData();

        playerData.setId(unit.getId());
        playerData.setUnitType(unit.getClass().getSimpleName());
        playerData.setOwnerId(ownerId);
        playerData.setPosX(unit.getPosX());
        playerData.setPosY(unit.getPosY());
        playerData.setStats(createStatsData(unit));
        playerData.setItems(createItemDataList(unit, ownerId));

        return playerData;
    }

    private StatsData createStatsData(GameUnit unit) {
        StatsData statsData = new StatsData();

        statsData.setDamageDealt(unit.getDamageDealt());
        statsData.setRange(unit.getReach());
        statsData.setUnitOfSpeed(unit.getSpeed());
        statsData.setManaAccumulated(unit.getManaAccumulated());
        statsData.setTotalGoldCollected(unit.getTotalGoldCollected());

        return statsData;
    }

    private List<ItemData> createItemDataList(GameUnit unit, int ownerId) {
        List<ItemData> itemDataList = new ArrayList<>();

        for (Item item : unit.getInventory().getItems()) {
            itemDataList.add(createItemData(item, ownerId));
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
    }

    public Level[] getLevels() {
        return levels;
    }

    public GameUnit[] getPlayers() {
        return players;
    }

    public GameUnit getMain() {
        return main;
    }

    public Drawable[] getDrawables() {
        LinkedList<Drawable> drawables = new LinkedList<>();
        // room bgr
        drawables.add(new Drawable(currentLevel.getCurrentRoom().getBgr(), Constants.getRoomXmin(), Constants.getRoomYmin()));

        for (Door door : currentLevel.getCurrentRoom().getDoors()) {
            drawables.add(new Drawable(door.imgId, door.getPosX(), door.getPosY()));
        }
        for (GameItem Interactable : currentLevel.getCurrentRoom().getInteractables()) {
            drawables.add(new Drawable(Interactable.imgId, Interactable.getPosX(), Interactable.getPosY()));
        }
        for (GameItem item : deathVisuals.keySet()) {
            drawables.add(new Drawable(item.imgId, item.posX, item.posY));
        }
        for (GameUnit unit : LevelUnitPositions.get()) {
            drawables.add(new Drawable(unit.imgId, unit.getPosX(), unit.getPosY()));
        }

        return drawables.toArray(new Drawable[0]);
    }

    public void updateDeathVisuals(long tick) {
        GameUnit unit;
        for (GameUnit gameUnit : inDeathState) {
            unit = gameUnit;
            deathVisuals.put(new GameItem(unit.posX, unit.posY, unit.imgId), tick);
        }
        if (deathVisuals.isEmpty()) return;
        for (Long time : deathVisuals.values()) {
            if (tick - time > afterDeathTick) deathVisuals.remove(time);
        }
    }
}
