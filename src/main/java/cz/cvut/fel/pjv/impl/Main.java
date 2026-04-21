package cz.cvut.fel.pjv.impl;

import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemService;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.scrap.TestUnit;

public class Main {
    public static void main(String[] args) {
        TestUnit unit = new TestUnit(null, true, 10, 10, 5, 5, 5, null, 1);
        ItemService itemService = new ItemService();

        Item item1 = new Item(ItemType.NEON_EMITTER, 5);
        Item item2 = new Item(ItemType.NEON_EMITTER, 5);
        Item item3 = new Item(ItemType.DATA_PARASITE, 6);

        boolean firstObtain = itemService.tryObtainItem(unit, item1);
        boolean secondObtain = itemService.tryObtainItem(unit, item2);
        boolean thirdObtain = itemService.tryObtainItem(unit, item3);

        System.out.println("First NEON_EMITTER obtained: " + firstObtain);
        System.out.println("Second NEON_EMITTER obtained: " + secondObtain);
        System.out.println("DATA_PARASITE obtained: " + thirdObtain);

        System.out.println("Has NEON_EMITTER: " + unit.hasItem(ItemType.NEON_EMITTER));
        System.out.println("Has DATA_PARASITE: " + unit.hasItem(ItemType.DATA_PARASITE));
        System.out.println("Count NEON_EMITTER: " + unit.countItem(ItemType.NEON_EMITTER));
        System.out.println("Count DATA_PARASITE: " + unit.countItem(ItemType.DATA_PARASITE));

        System.out.println("Inventory:");
        for (Item item : unit.getInventory().getItems()) {
            System.out.println(item.getType());
        }
    }
}
