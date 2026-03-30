package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.impl.GameItem;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

// EnergyDrinkMachine это объект, который позволяет юниту купить энергетик,
// если он находится рядом и у него достаточно монет.
// При взаимодействии восстанавливает здоровье и увеличивает максимальное здоровье.

public class EnergyDrinkMachine extends GameItem implements Interactable{
    public EnergyDrinkMachine(int width, int height, int posY, int posX, String imgFolder) {
        super(width, height, posY, posX, imgFolder);
    }

    private static final double INTERACTION_DISTANCE = 60.0;
    private static final int PRICE = 5;
    private static final int HEAL_AMOUNT = 4;
    private static final int MAX_HEALTH_BONUS = 1;

    public EnergyDrinkMachine(int width, int height, int posY, int posX, String imgFolder) {
        super(width, height, posY, posX, imgFolder);
    }

    @Override
    public boolean canInteractWith(GameUnit gameUnit) {
        double unitX = gameUnit.getPosX();
        double unitY = gameUnit.getPosY();

        double machineCenterX = this.posX + getWidth() / 2.0;
        double machineCenterY = this.posY + getHeight() / 2.0;

        double dx = unitX - machineCenterX;
        double dy = unitY - machineCenterY;

        double distance = Math.sqrt(dx * dx + dy * dy);
        return distance <= INTERACTION_DISTANCE;
    }

    @Override
    public boolean onInteraсtion(GameUnit gameUnit) {
        if (!canInteractWith(gameUnit)) {
            return false;
        }

        if (!gameUnit.hasEnoughCoins(PRICE)) {
            return false;
        }

        gameUnit.spendCoins(PRICE);
        // сначала увеличиваем макс здоровье чтобы не упереться в потолок
        gameUnit.increaseMaxHealth(MAX_HEALTH_BONUS);
        gameUnit.heal(HEAL_AMOUNT);

        return true;
    }
}
