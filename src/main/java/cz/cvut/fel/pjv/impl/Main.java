package cz.cvut.fel.pjv.impl;

import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemService;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.scrap.TestUnit;

public class Main {
    public static void main(String[] args) {
        TestUnit unit = new TestUnit(null, true, 3, 10, 5, 5, 5, null, 1);
        ItemService itemService = new ItemService();

        Item defibrillator = new Item(ItemType.AUTO_DEFIBRILLATOR, 8);
        boolean obtained = itemService.tryObtainItem(unit, defibrillator);

        System.out.println("Defibrillator obtained: " + obtained);
        System.out.println("Health before damage: " + unit.getHealth());
        System.out.println("Defibrillator used before damage: " + unit.isAutoDefibrillatorUsed());

        unit.incrementHealthBy(5);

        System.out.println("Health after lethal damage: " + unit.getHealth());
        System.out.println("Defibrillator used after damage: " + unit.isAutoDefibrillatorUsed());
        System.out.println("Is invulnerable: " + unit.isInvulnerable());
    }
}
