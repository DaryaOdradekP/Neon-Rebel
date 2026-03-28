package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class Model {
    private final Level level;
    private final Detective detective;
    private final double accY = 1;

    public Model(Level level, Detective detective) {
        this.level = level;
        this.detective = detective;
    }

    public void update() {
        level.update();

        detective.direction = LevelUnitPositions.angleToCursor(detective);
        detective.update();
    }

    public Drawable[] getDrawables() {
        return new Drawable[] {
                new Drawable(level.imgId, level.x, level.y),
                new Drawable(detective.imgId, detective.getPosX(), detective.getPosY())
        };
    }
}
