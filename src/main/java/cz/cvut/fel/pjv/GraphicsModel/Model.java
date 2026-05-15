package cz.cvut.fel.pjv.GraphicsModel;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.Interactables.EnergyDrinkMachine;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.Interactables.Trader;
import cz.cvut.fel.pjv.impl.LevelObject.GetLevelDataFromFile;
import cz.cvut.fel.pjv.impl.LevelObject.Room;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemPickup;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.ImgSrcData;
import cz.cvut.fel.pjv.impl.unit.units.States;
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
    private final EnemyAI ai;

    private GameUnit[] inDeathState;
    private final LinkedList<GameItem> deathVisuals = new LinkedList<>();
    private final Map<GameUnit, Long> deathAnimVis = new HashMap<>();

    private static final Logger logger = LoggerFactory.getLogger(Model.class);

    public Model(GameUnit[] players, GameUnit main, EnemyAI ai) {
        this.players = players;
        this.main = main;
        this.ai = ai;
    }

    public void update() {
        main.setDirection(LevelUnitPositions.angleToCursor(main));

        ai.update(System.nanoTime());

        for (GameUnit player : players) {
            player.update();

            if (player.getAttack() != null) {
                player.getAttack().updateCD();
            }
        }

        if (LevelUnitPositions.get().size() - players.length <= 0) {
            currentLevel.getCurrentRoom().setCleared(true);
        }

        for (GameUnit enemy : LevelUnitPositions.get()) {
            enemy.update();

            if (enemy.getAttack() != null) {
                enemy.getAttack().updateCD();
            }
        }

        int lastId = currentLevel.getCurrentRoom().getLastId();
        currentLevel.getCurrentRoom().setLastId(lastId + ai.updateBossStatus(lastId));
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
                clearDeathVisuals();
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
            levelSaver = new GetLevelDataFromFile(LEVEL_SAVE_FILE_PATH, players, ai);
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
        unit.registerCollectedItem(itemType);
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
        for (GameUnit unit : LevelUnitPositions.get()) {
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
        inDeathState = LevelUnitPositions.updateUnitStatus();
    }

    private ImgSrcData getSrcData(GameUnit unit, long now) {
        ImgSrcData ret;
        boolean change = false;
        int state;
        if (unit.state.state == States.HIT) {
            if (unit.state.prevState != States.HIT) {
                int hitFrameCount = unit.state.animDat.getHitFrameCount();
                if (hitFrameCount > 0) {
                    Random rnd = new Random();
                    unit.state.StateId = rnd.nextInt(hitFrameCount);
                    ret = unit.state.animDat.getHitData(unit.state.StateId);
                } else {
                    // Some units do not define dedicated hit frames; fallback to base frame.
                    unit.state.StateId = 0;
                    ret = unit.state.animDat.getData(0);
                }
                unit.state.prevState = States.HIT;
                change = true;
            } else {
                ret = unit.state.animDat.getHitFrameCount() > 0
                        ? unit.state.animDat.getHitData(unit.state.StateId)
                        : unit.state.animDat.getData(0);
                if (now - unit.state.prevAnimTick > unit.state.animDat.getHitCoolDown()) {
                    unit.state.setState(States.IDLE);
                }
            }
        }
        else if (unit.state.state == States.SHOOTING) {
            change = (now - unit.state.prevAnimTick > unit.state.animDat.getShootCoolDown());
            state = change ? ++unit.state.StateId : unit.state.StateId;
            ret = unit.state.animDat.getShootData(state);
            if (unit.state.StateId >= unit.state.animDat.getShootFrameCount())  {
                unit.state.setState(States.IDLE);
                unit.state.prevState = States.SHOOTING;
            }
        }
        else if (unit.getVx() != 0 || unit.getVy() != 0) {
            change = (now - unit.state.prevAnimTick > unit.state.animDat.getCoolDown());
            state = change ? ++unit.state.StateId : unit.state.StateId;
            ret = unit.state.animDat.getData(state);
            if (unit.state.state != States.MOVING) {
                unit.state.setPrevState(unit.state.state);
                unit.state.setState(States.MOVING);
            }
        } else {
            ret = unit.state.animDat.getData(0);
            unit.state.setPrevState(unit.state.state);
            unit.state.state = States.IDLE;
        }

        if (change) unit.state.prevAnimTick = now;
        return ret;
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
