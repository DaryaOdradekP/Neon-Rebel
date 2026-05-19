package cz.cvut.fel.pjv.GraphicsModel;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import cz.cvut.fel.pjv.GraphicsModel.Graphics.Drawable;
import cz.cvut.fel.pjv.GraphicsModel.Graphics.ImgId;
import cz.cvut.fel.pjv.GraphicsModel.Graphics.UnitDrawable;
import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.Interactables.EnergyDrinkMachine;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.Interactables.SecretDoor;
import cz.cvut.fel.pjv.impl.Interactables.Trader;
import cz.cvut.fel.pjv.impl.LevelObject.GetLevelDataFromFile;
import cz.cvut.fel.pjv.impl.LevelObject.Level;
import cz.cvut.fel.pjv.impl.LevelObject.Room;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemPickup;
import cz.cvut.fel.pjv.impl.items.ItemService;
import cz.cvut.fel.pjv.impl.items.ItemType;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Base model for the game state and common game logic.
 * <p>
 * This class stores loaded levels, the current level and room, players,
 * unit manager, enemy AI, save/load logic, drawable data and interaction hints.
 * Specific game modes extend this class and implement their own update and
 * interaction behavior.
 */
public abstract class Model {

    protected static final String SAVE_FILE_PATH = "savegame.json";
    public final String LEVEL_SAVE_FILE_PATH = "savegame.txt";

    protected GetLevelDataFromFile levelSaver;
    protected Level[] levels;
    protected final GameUnit[] players;
    protected Level currentLevel;
    protected int currentLevelId = 0;
    protected final EnemyAI ai;
    protected final UnitManager unitManager;
    private boolean finalBossDefeated = false;
    private GameUnit[] inDeathState;
    private final Map<GameUnit, Long> deathAnimVis = new HashMap<>();

    private static final Logger logger = LoggerFactory.getLogger(Model.class);

    /**
     * Creates a base model with players, unit manager and enemy AI.
     *
     * @param players players participating in the current game session
     * @param unitManager manager storing active units
     * @param ai enemy AI used by the model
     */
    public Model(GameUnit[] players, UnitManager unitManager, EnemyAI ai) {
        this.players = players;
        this.unitManager = unitManager;
        this.ai = ai;
    }

    /**
     * Updates the game state for one game tick.
     */
    public abstract void update();

    /**
     * Handles interaction between a player and nearby interactable objects.
     *
     * @param player player performing the interaction
     * @return interactable object that was used, or {@code null} if no interaction happened
     */
    public abstract Interactable interact(GameUnit player);

    /**
     * Initializes a room by its name.
     * <p>
     * If the room exists in the current level, the model switches to that room.
     * Otherwise, the model tries to move to the next level and initializes its
     * start room. Enemies from a non-cleared room are added to the unit manager.
     *
     * @param name name of the room to initialize
     */
    public void initRoom(char name) {
        clearDeathVisuals();

        if (currentLevel.hasRoomName(name)) {
            currentLevel.initRoom(name, currentLevel.getCurrentRoom().getName());
        } else if (++currentLevelId < levels.length) {
            currentLevel = levels[currentLevelId];
            currentLevel.initRoom('Z', (char) 0);
        }

        Room currentRoom = currentLevel.getCurrentRoom();

        if (!currentRoom.isCleared()) {
            logger.info("Setting enemies {}", currentRoom.getEnemies().length);

            for (GameUnit unit : currentRoom.getEnemies()) {
                unitManager.addUnit(unit);
            }
        } else {
            logger.info("Room is cleared");
        }
    }

    /**
     * Saves current player and level state to the JSON save file.
     */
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

    /**
     * Loads level structure from a text file and initializes the first room.
     *
     * @param itemService service used for item creation and item ownership logic
     * @param fileName name of the level data file
     */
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

    /**
     * Returns all players in the current game session.
     *
     * @return player array
     */
    public GameUnit[] getPlayers() {
        return players;
    }

    /**
     * Returns the main player.
     *
     * @return first player from the player array
     * @throws IllegalStateException if the model does not contain any players
     */
    public GameUnit getMain() {
        if (players.length == 0) {
            throw new IllegalStateException("No players available in model");
        }

        return players[0];
    }

    /**
     * Counts all active enemy units.
     *
     * @return number of active non-ally units
     */
    public int getEnemyCount() {
        int count = 0;

        for (GameUnit unit : unitManager.get()) {
            if (!unit.isAlly()) {
                count++;
            }
        }

        return count;
    }

    public GameUnit findAmongPlayers(int id) {
        for (GameUnit player : this.getPlayers()) {
            if (player.getId() == id) {
                return player;
            }
        }
        return null;
    }

    /**
     * Creates drawable data for the current room background, doors and interactable objects.
     *
     * @return drawable objects for static room elements
     */
    public Drawable[] getDrawables() {
        LinkedList<Drawable> drawables = new LinkedList<>();

        drawables.add(new Drawable(
                currentLevel.getCurrentRoom().getBgr(),
                Constants.getRoomXmin(),
                Constants.getRoomYmin()
        ));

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

    /**
     * Creates drawable data for active units and death animation frames.
     *
     * @param now current animation timestamp
     * @return drawable objects for units
     */
    public UnitDrawable[] getUnitDrawables(long now) {
        LinkedList<UnitDrawable> drawables = new LinkedList<>();

        for (GameUnit unit : unitManager.get()) {
            drawables.add(new UnitDrawable(
                    unit.imgId,
                    unit.getPosX(),
                    unit.getPosY(),
                    Math.toDegrees(unit.getDirection()),
                    getSrcData(unit, now)
            ));
        }

        for (GameUnit item : deathAnimVis.keySet()) {
            drawables.add(new UnitDrawable(
                    item.imgId,
                    item.posX,
                    item.posY,
                    90,
                    item.state.animDat.getDeathFrame()
            ));
        }

        return drawables.toArray(new UnitDrawable[0]);
    }

    /**
     * Adds recently dead units to the death animation map.
     *
     * @param now current animation timestamp
     */
    public void updateDeathVisuals(long now) {
        for (GameUnit unit : inDeathState) {
            deathAnimVis.put(unit, now);
        }
    }

    /**
     * Clears stored death animations, usually after changing rooms.
     */
    public void clearDeathVisuals() {
        deathAnimVis.clear();
    }

    /**
     * Updates the list of units that recently entered the death state.
     */
    public void updateDeathState() {
        inDeathState = unitManager.updateUnitStatus();

        if (levels == null || levels.length == 0 || currentLevel == null) {
            return;
        }

        boolean isLastLevel = currentLevelId == levels.length - 1;

        if (!isLastLevel) {
            return;
        }

        for (GameUnit unit : inDeathState) {
            if (!unit.isAlly() && unit.imgId == ImgId.BOSS) {
                finalBossDefeated = true;
                logger.info("Final boss defeated");
                return;
            }
        }
    }
    /**
     * Updates animation state of a unit according to its current action.
     *
     * @param unit unit whose animation state is updated
     * @param now current animation timestamp
     */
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
        } else if (unit.state.state == States.SHOOTING) {
            change = (now - unit.state.prevAnimTick > unit.state.animDat.getShootCoolDown());

            if (change) {
                unit.state.StateId++;
            }

            if (unit.state.StateId >= unit.state.animDat.getShootFrameCount()) {
                unit.state.setState(States.IDLE);
                unit.state.prevState = States.SHOOTING;
            }
        } else if (unit.getVx() != 0 || unit.getVy() != 0) {
            change = (now - unit.state.prevAnimTick > unit.state.animDat.getCoolDown());

            if (change) {
                unit.state.StateId++;
            }

            if (unit.state.state != States.MOVING) {
                unit.state.setPrevState(unit.state.state);
                unit.state.setState(States.MOVING);
            }
        } else {
            unit.state.setPrevState(unit.state.state);
            unit.state.state = States.IDLE;
        }

        if (change) {
            unit.state.prevAnimTick = now;
        }
    }

    /**
     * Returns a nearby trader that can interact with the player.
     *
     * @param player player checked for trader interaction
     * @return available trader, or {@code null} if no trader is available
     */
    public Trader getAvailableTrader(GameUnit player) {
        Room current = currentLevel.getCurrentRoom();

        for (Interactable interactable : current.getInteractables()) {
            if (interactable instanceof Trader trader && trader.canInteractWith(player)) {
                return trader;
            }
        }

        return null;
    }

    /**
     * Returns an interaction hint for the player.
     * <p>
     * Interactable objects have priority over doors. Secret doors have special
     * hint logic because the player can stand near them even without a key.
     *
     * @param player player for whom the hint is checked
     * @return hint text, or {@code null} if no hint should be shown
     */
    public String getInteractionHint(GameUnit player) {
        if (player == null) {
            return null;
        }

        Room current = currentLevel.getCurrentRoom();

        for (Interactable interactable : current.getInteractables()) {
            if (!interactable.canInteractWith(player)) {
                continue;
            }

            switch (interactable) {
                case Trader trader -> {
                    return "Press E to trade";
                }
                case EnergyDrinkMachine energyDrinkMachine -> {
                    return "Press E to use machine";
                }
                case ItemPickup itemPickup -> {
                    if (itemPickup.getItem().getType() == ItemType.SECRET_KEY) {
                        return "Press E to pick up key";
                    }

                    return "Press E to pick up item";
                }
                default -> {
                }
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

    private ImgSrcData getSrcData(GameUnit unit, long now) {
        updateState(unit, now);
        return unit.state.getSrcData();
    }

    public EnemyAI getAi() {
        return ai;
    }

    /**
     * Checks whether the final boss has been defeated.
     *
     * @return {@code true} if the final boss was defeated
     */
    public boolean isFinalBossDefeated() {
        return finalBossDefeated;
    }
}
