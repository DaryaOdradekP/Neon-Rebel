package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.impl.unit.units.Detective;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class Model {
    private final Level level;
    private final Detective detective;
    private final Officer officer;
    private final double accY = 1;

    public Model(Level level, Detective detective, Officer officer) {
        this.level = level;
        this.detective = detective;
        this.officer = officer;
    }

    public void update() {
        level.update();

        detective.direction = LevelUnitPositions.angleToCursor(detective);
        detective.update();

        officer.update();
    }

    public Drawable[] getDrawables() {
        return new Drawable[] {
                new Drawable(level.imgId, level.x, level.y),
                new Drawable(detective.imgId, detective.getPosX(), detective.getPosY()),
                new Drawable(officer.imgId, officer.getPosX(), officer.getPosY())
        };
    }
}
