package cz.cvut.fel.pjv.impl;

import cz.cvut.fel.pjv.GraphicsModel.Cursor;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.scrap.TestUnit;
import cz.cvut.fel.pjv.impl.unit.UnitHitBox;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class Main {
    public static void main(String[] args) {
        LevelUnitPositions.reset();

        UnitHitBox hitBox = new UnitHitBox(10, 0, 0);

        TestUnit unit = new TestUnit(null, true, 20, 20, 0, 5, 100, hitBox, 1);
        unit.setPosX(0);
        unit.setPosY(0);
        unit.setDirection(0);

        TestUnit enemy = new TestUnit(null, false, 200, 200, 5, 5, 5, hitBox, 2);
        enemy.setPosX(40);
        enemy.setPosY(0);

        LevelUnitPositions.addUnit(unit);
        LevelUnitPositions.addUnit(enemy);

        // Quantum Overload set:
        // Overclock Chip + Energy Condenser
        unit.addItemToInventory(new Item(ItemType.OVERCLOCK_CHIP, 0));
        unit.addItemToInventory(new Item(ItemType.ENERGY_CONDENSER, 0));

        Attack attack = new Attack(unit, 10, 100, 5, 0);
        unit.setAttack(attack);

        Cursor.setCursorX(100);
        Cursor.setCursorY(0);

        System.out.println("=== BEFORE TEST ===");
        System.out.println("Enemy HP: " + enemy.getHealth());
        System.out.println("Unit concentration: " + unit.getConcentrationPoints());
        System.out.println("Attack counter: " + unit.getAttackCounter());

        for (int i = 1; i <= 10; i++) {
            attack.onAttack();
            itemEffectManagerTick(unit); // optional helper if you need updates elsewhere

            System.out.println("=== AFTER ATTACK " + i + " ===");
            System.out.println("Enemy HP: " + enemy.getHealth());
            System.out.println("Unit concentration: " + unit.getConcentrationPoints());
            System.out.println("Attack counter: " + unit.getAttackCounter());
        }
    }

    // If you do not need anything extra per tick, you can delete this method and its call.
    private static void itemEffectManagerTick(TestUnit unit) {
        // intentionally empty
    }
}
