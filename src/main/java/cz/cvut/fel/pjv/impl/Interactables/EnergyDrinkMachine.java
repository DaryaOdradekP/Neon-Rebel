package cz.cvut.fel.pjv.impl.Interactables;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.unit.GameUnit;

/**
 * Interactable energy drink machine.
 * <p>
 * The machine can be used by a nearby player. If the player has enough coins,
 * it charges the player, increases maximum health and heals the player.
 */
public class EnergyDrinkMachine extends IntractableGameItem {

    private static final double INTERACTION_DISTANCE = 60.0;
    private static final int PRICE = 5;
    private static final int HEAL_AMOUNT = 4;
    private static final int MAX_HEALTH_BONUS = 1;

    /**
     * Creates an energy drink machine at the given position.
     *
     * @param posX machine x position
     * @param posY machine y position
     */
    public EnergyDrinkMachine(double posX, double posY) {
        super(posX, posY, ImgId.ENERGY_DRINK_MACHINE);
    }

    /**
     * Checks whether the given unit is close enough to use the machine.
     *
     * @param gameUnit unit checked for interaction
     * @return {@code true} if the unit is close enough
     */
    @Override
    public boolean canInteractWith(GameUnit gameUnit) {
        if (gameUnit == null) {
            return false;
        }

        double unitCenterX = gameUnit.getPosX() + gameUnit.getWidth() / 2.0;
        double unitCenterY = gameUnit.getPosY() + gameUnit.getHeight() / 2.0;

        double dx = unitCenterX - getCenterX();
        double dy = unitCenterY - getCenterY();

        double distance = Math.sqrt(dx * dx + dy * dy);

        return distance <= INTERACTION_DISTANCE;
    }

    /**
     * Uses the machine if the player can interact with it and has enough coins.
     *
     * @param gameUnit unit using the machine
     * @return result of the interaction
     */
    @Override
    public InteractionResult onInteraction(GameUnit gameUnit) {
        InteractionResult result = getInteractionAvailability(gameUnit);

        if (result != InteractionResult.SUCCESS) {
            return result;
        }

        chargePlayer(gameUnit);
        applyEffect(gameUnit);

        return InteractionResult.SUCCESS;
    }

    private InteractionResult getInteractionAvailability(GameUnit gameUnit) {
        if (gameUnit == null) {
            return InteractionResult.CANNOT_INTERACT;
        }

        if (!canInteractWith(gameUnit)) {
            return InteractionResult.TOO_FAR;
        }

        if (!gameUnit.hasEnoughCoins(PRICE)) {
            return InteractionResult.NOT_ENOUGH_COINS;
        }

        return InteractionResult.SUCCESS;
    }

    private void applyEffect(GameUnit gameUnit) {
        applyMaxHealthBonus(gameUnit);
        applyHeal(gameUnit);
    }

    private void applyHeal(GameUnit gameUnit) {
        gameUnit.heal(HEAL_AMOUNT);
    }

    private void applyMaxHealthBonus(GameUnit gameUnit) {
        gameUnit.increaseMaxHealth(MAX_HEALTH_BONUS);
    }

    private void chargePlayer(GameUnit gameUnit) {
        gameUnit.spendCoins(PRICE);
    }
}
