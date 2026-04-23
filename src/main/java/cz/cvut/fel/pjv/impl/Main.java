package cz.cvut.fel.pjv.impl;

import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.scrap.TestUnit;
import cz.cvut.fel.pjv.impl.unit.UnitHitBox;

public class Main {
    public static void main(String[] args) {
        UnitHitBox hitBox = new UnitHitBox(10, 0, 0);

        TestUnit normalUnit = new TestUnit(null, true, 20, 20, 4, 5, 100, hitBox, 1);
        normalUnit.setConcentrationPoints(0);

        TestUnit overclockUnit = new TestUnit(null, true, 20, 20, 4, 5, 100, hitBox, 2);
        overclockUnit.setConcentrationPoints(0);
        overclockUnit.addItemToInventory(new Item(ItemType.OVERCLOCK_CHIP, 0));

        System.out.println("=== START ===");
        System.out.println("Normal BK: " + normalUnit.getConcentrationPoints());
        System.out.println("Normal max BK: " + normalUnit.getMaxConcentrationPoints());
        System.out.println("Overclock BK: " + overclockUnit.getConcentrationPoints());
        System.out.println("Overclock max BK: " + overclockUnit.getMaxConcentrationPoints());

        for (int tick = 1; tick <= 5000; tick++) {
            normalUnit.update();
            overclockUnit.update();

            if (tick % 500 == 0) {
                System.out.println("=== TICK " + tick + " ===");
                System.out.println("Normal BK: " + normalUnit.getConcentrationPoints());
                System.out.println("Overclock BK: " + overclockUnit.getConcentrationPoints());
            }
        }

        System.out.println("=== FINAL ===");
        System.out.println("Normal BK: " + normalUnit.getConcentrationPoints());
        System.out.println("Overclock BK: " + overclockUnit.getConcentrationPoints());
    }
}
