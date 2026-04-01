package cz.cvut.fel.pjv.impl;

import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.unit.TestUnit;
import cz.cvut.fel.pjv.impl.Interactables.Trader;
import cz.cvut.fel.pjv.impl.Interactables.TraderItem;
import cz.cvut.fel.pjv.impl.Interactables.EnergyDrinkMachine;

public class Main {
    public static void main(String[] args) {
        /*Door door = new Door(50, 50, 100, 100, "door.png");

        TestUnit unitNear = new TestUnit(true, 1, 10, 10, 5, 5, 5, 20, null, null, null);
        unitNear.setPosX(110);
        unitNear.setPosY(110);

        TestUnit unitFar = new TestUnit(true, 2, 10, 10, 5, 5, 5, 20, null, null, null);
        unitFar.setPosX(500);
        unitFar.setPosY(500);

        System.out.println("Door near: " + door.canInteractWith(unitNear));
        System.out.println("Door far: " + door.canInteractWith(unitFar));
        System.out.println("Door interaction near: " + door.onInteraction(unitNear));
        System.out.println("Door interaction far: " + door.onInteraction(unitFar));*/

        /*Trader trader = new Trader(50, 50, 100, 100, "trader.png");

        System.out.println("Trader items before purchase:");
        for (TraderItem item : trader.getItemsForSale()) {
            System.out.println(item.getName() + " - " + item.getPrice());
        }

        TestUnit buyer = new TestUnit(true, 3, 10, 10, 5, 5, 5, 20, null, null, null);
        buyer.setPosX(110);
        buyer.setPosY(110);

        System.out.println("Buyer coins before: " + buyer.getCoins());
        System.out.println("Trader interaction: " + trader.onInteraction(buyer));
        System.out.println("Buyer coins after: " + buyer.getCoins());

        System.out.println("Trader items after purchase:");
        for (TraderItem item : trader.getItemsForSale()) {
            System.out.println(item.getName() + " - " + item.getPrice());
        }*/

        EnergyDrinkMachine machine = new EnergyDrinkMachine(50, 50, 100, 100, "machine.png");

        TestUnit drinkBuyer = new TestUnit(true, 4, 10, 10, 5, 5, 5, 20, null, null, null);
        drinkBuyer.setPosX(110);
        drinkBuyer.setPosY(110);

        System.out.println("Machine buyer coins before: " + drinkBuyer.getCoins());
        System.out.println("Machine buyer max health before: " + drinkBuyer.getMaxHealth());
        System.out.println("Machine buyer health before: " + drinkBuyer.getHealth());

        System.out.println("Machine interaction: " + machine.onInteraction(drinkBuyer));

        System.out.println("Machine buyer coins after: " + drinkBuyer.getCoins());
        System.out.println("Machine buyer max health after: " + drinkBuyer.getMaxHealth());
        System.out.println("Machine buyer health after: " + drinkBuyer.getHealth());

    }
}
