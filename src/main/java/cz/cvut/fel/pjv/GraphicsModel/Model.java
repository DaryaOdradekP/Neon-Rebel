package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.Detective;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;
import cz.cvut.fel.pjv.save.GameData;
import cz.cvut.fel.pjv.save.ItemData;
import cz.cvut.fel.pjv.save.PlayerData;
import cz.cvut.fel.pjv.save.StatsData;

import java.util.ArrayList;
import java.util.List;

public class Model {

    private final Level level;
    private final Detective detective;
    private final GameUnit[] enemies;

    public Model(Level level, Detective detective, GameUnit[] enemies) {
        this.level = level;
        this.detective = detective;
        this.enemies = enemies;
    }

    public void update() {
        level.update();
        EnemyAI.update();

        detective.direction = LevelUnitPositions.angleToCursor(detective);
        detective.update();

        for (GameUnit enemy : enemies) {
            enemy.update();
        }
    }

    public Drawable[] getDrawables() {
        Drawable[] drawables = new Drawable[enemies.length + 2];
        drawables[0] = new Drawable(level.imgId, level.x, level.y);
        drawables[1] = new Drawable(detective.imgId, detective.getPosX(), detective.getPosY());

        for (int i = 0; i < enemies.length; i++) {
            drawables[i + 2] = new Drawable(
                    enemies[i].imgId,
                    enemies[i].getPosX(),
                    enemies[i].getPosY()
            );
        }

        return drawables;
    }

    public void saveGame() {
        GameData gameData = createGameData();
        // TODO save GameData to JSON file
    }

    public void loadGame() {
        // TODO load GameData from JSON file
        // GameData gameData = ...
        // applyGameData(gameData);
    }

    private GameData createGameData() {
        GameData gameData = new GameData();
        gameData.setDetective(createPlayerData(detective, 0));
        return gameData;
    }

    private void applyGameData(GameData gameData) {
        if (gameData == null) {
            return;
        }

        applyPlayerData(gameData.getDetective(), detective);
    }

    private PlayerData createPlayerData(GameUnit unit, int ownerId) {
        PlayerData playerData = new PlayerData();

        playerData.setId(unit.getId());
        playerData.setUnitType(unit.getClass().getSimpleName());
        playerData.setOwnerId(ownerId);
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
            ItemData itemData = createItemData(item, ownerId);
            itemDataList.add(itemData);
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

        applyStatsData(playerData.getStats(), unit);
        // TODO restore inventory items
    }

    private void applyStatsData(StatsData statsData, GameUnit unit) {
        if (statsData == null || unit == null) {
            return;
        }

        unit.setDamageDealt(statsData.getDamageDealt());
        unit.setReach(statsData.getRange());
        unit.setManaAccumulated(statsData.getManaAccumulated());
        unit.setTotalGoldCollected(statsData.getTotalGoldCollected());
        unit.setSpeed(statsData.getUnitOfSpeed());
    }

    public Level getLevel() {
        return level;
    }

    public Detective getDetective() {
        return detective;
    }

    public GameUnit[] getEnemies() {
        return enemies;
    }
}
