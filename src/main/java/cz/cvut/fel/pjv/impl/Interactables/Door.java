package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

// Door это объект, который проверяет рядом ли юнит и при взаимодействии возвращает тру
// когда появится загрузка уровней и переходы между комнатами это тру будет обозначать, что дверь активирована

public class Door extends GameItem implements Interactable {

    private static final double INTERACTION_DISTANCE = 60.0;

    public Door(int width, int height, int posY, int posX, String imgFolder) {
        super(width, height, posY, posX, imgFolder);
    }

    @Override
    public boolean canInteractWith(GameUnit gameUnit) {
        double unitX = gameUnit.getPosX();
        double unitY = gameUnit.getPosY();

        // позиция это угол, а корректнее будет считать от центра
        double doorCenterX = this.posX + getWidth() / 2.0;
        double doorCenterY = this.posY + getHeight() / 2.0;

        double dx = unitX - doorCenterX;
        double dy = unitY - doorCenterY;

        double distance = Math.sqrt(dx * dx + dy * dy);
        return distance <= INTERACTION_DISTANCE;
    }

    @Override
    public boolean onInteraсtion(GameUnit gameUnit) {
        return canInteractWith(gameUnit);
    }
}
