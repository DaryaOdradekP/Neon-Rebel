package cz.cvut.fel.pjv.impl;

import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.unit.TestUnit;
import cz.cvut.fel.pjv.impl.Interactables.Trader;
import cz.cvut.fel.pjv.impl.Interactables.TraderItem;
import cz.cvut.fel.pjv.impl.Interactables.EnergyDrinkMachine;

public class Main {
    public static void main(String[] args) {
        Trader trader = new Trader(50, 50, 100, 100, "trader.png");

        TestUnit buyer = new TestUnit(true, 3, 10, 10, 5, 5, 5, 20, null, null, null);
        buyer.setPosX(110);
        buyer.setPosY(110);

        System.out.println("Trader interaction: " + trader.onInteraction(buyer));

        System.out.println("Trader items before purchase:");
        for (int i = 0; i < trader.getItemsForSale().size(); i++) {
            TraderItem item = trader.getItemsForSale().get(i);
            System.out.println(i + ": " + item.getName() + " - " + item.getPrice());
        }

        System.out.println("Buyer coins before: " + buyer.getCoins());
        System.out.println("Buy item result: " + trader.buyItem(buyer, 1));
        System.out.println("Buyer coins after: " + buyer.getCoins());

        System.out.println("Trader items after purchase:");
        for (int i = 0; i < trader.getItemsForSale().size(); i++) {
            TraderItem item = trader.getItemsForSale().get(i);
            System.out.println(i + ": " + item.getName() + " - " + item.getPrice());
        }
    }
}
