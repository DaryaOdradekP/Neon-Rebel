package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.Detective;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;
import cz.cvut.fel.pjv.save.GameData;
import cz.cvut.fel.pjv.save.PlayerData;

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

        PlayerData detectiveData = createPlayerData(detective, 0);
        gameData.setDetective(detectiveData);

        // TODO save other players / enemies if needed

        return gameData;
    }

    private void applyGameData(GameData gameData) {
        if (gameData == null) {
            return;
        }

        applyPlayerData(gameData.getDetective(), detective);

        // TODO load other players / enemies if needed
    }

    private PlayerData createPlayerData(GameUnit unit, int ownerId) {
        PlayerData playerData = new PlayerData();

        // TODO fill stats
        // TODO fill inventory items
        // TODO fill owner / type / id if needed

        return playerData;
    }

    private void applyPlayerData(PlayerData playerData, GameUnit unit) {
        if (playerData == null || unit == null) {
            return;
        }

        // TODO apply stats to unit
        // TODO restore inventory items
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
