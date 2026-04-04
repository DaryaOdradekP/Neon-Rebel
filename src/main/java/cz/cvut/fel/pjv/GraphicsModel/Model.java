package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.Detective;
import cz.cvut.fel.pjv.impl.unit.units.Officer;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class Model {
    private final Level level;
    private final Detective detective;
    private final GameUnit[] enemies;
    private final double accY = 1;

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
        Drawable[] ret = new Drawable[enemies.length + 2];
        ret[0] = new Drawable(level.imgId, level.x, level.y);
        ret[1] = new Drawable(detective.imgId, detective.getPosX(), detective.getPosY());
        for (int i = 0; i < enemies.length; i++) {
            ret[i + 2] = new Drawable(enemies[i].imgId, enemies[i].getPosX(), enemies[i].getPosY());
        }
        return ret;
    }
}
