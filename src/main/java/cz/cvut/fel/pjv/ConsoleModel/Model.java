package cz.cvut.fel.pjv.ConsoleModel;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.UnitHitBox;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

import java.util.Scanner;

public class Model {
     public static GameUnit charakter = new GameUnit(ImgId.DETECTIVE, true, 1, 5,
             5, 5, 1, null, 1 ) {

        @Override
        public void onAttack() {
        }

        @Override
        public void onHit() {
            return;
        }

         @Override
         public void update() {

         }

         @Override
        public void onSkill(){

        }
     };
    private static int lastId = 1;



    public static void main() {


        add0EnemyToLevel();
        Scanner scn = new Scanner(System.in);
        int opt = 0;

        while (true) {
            System.out.printf("option: ");
            opt = scn.nextInt();
            scn.nextLine();
            switch (opt) {
                case 1:
                    // set unitPosDirById
                    System.out.print("Input posX posY direction Id: ");

                    setPosDirById(scn.nextInt(), scn.nextInt(), scn.nextDouble(), scn.nextInt());
                    break;
                case 2:
                    // Char attack
                    charakter.onAttack();
                    break;

                case 3:
                    // set char data
                    System.out.print("Input posX posY direction: ");
                    setCharPosDir(scn.nextInt(), scn.nextInt(), scn.nextDouble());

                    break;
                case 4:

                    break;


            }
            if (opt == 4) break;
        }


    }

    public static void add0EnemyToLevel() {
        GameUnit unit = new GameUnit(ImgId.DETECTIVE, false, ++lastId, 5, 5, 1, 5, null, 1) {
            @Override
            public void onAttack() {
                this.getAttack().onAttack();
            }

            @Override
            public void onHit() {
                return;
            }

            @Override
            public void update() {

            }

            @Override
            public void onSkill(){

            }
        };

        LevelUnitPositions.addUnit(unit);
        System.out.printf("Unit with ID: %d has been added%n", lastId);
    }

    public static void clearLevel() {
        LevelUnitPositions.reset();
    }

    public static void setPosDirById(int posX, int posY, double direction, int id) {
        GameUnit unit = LevelUnitPositions.findById(id);
        if (unit == null) {
            System.out.printf("No unit with id %d%n", id);
        }
        unit.setPosX(posX);
        unit.setPosY(posY);
        unit.direction = direction;

        System.out.printf("Position X: %d Y: %d Direction: %f    Set to unit ID %d: %n", posX, posY, direction, id);
    }

    public static void setCharPosDir(int posX, int posY, double direction) {
        charakter.setPosX(posX);
        charakter.setPosY(posY);
        charakter.direction = direction;
    }
}
