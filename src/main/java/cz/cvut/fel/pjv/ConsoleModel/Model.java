package cz.cvut.fel.pjv.ConsoleModel;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.LevelObject.Level;
import cz.cvut.fel.pjv.impl.LevelObject.Room;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.UnitHitBox;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

import java.util.Scanner;

public class Model {
    private final Level[] levels;
    private Level currentLevel;
    private final GameUnit[] players;
    private final GameUnit main;
    private int currentLevelId = 0;

    public Model(Level[] levels, GameUnit[] players, GameUnit main) {
        this.levels = levels;
        this.currentLevel = levels[0];
        this.players = players;
        this.main = main;
    }


    public void update() {}

    public void shoot() {};

    public void Interact(GameUnit player) {
        Room current = currentLevel.getCurrentRoom();
        for (Interactable interactable : current.getInteractables()) {
            if (interactable.canInteractWith(player)) {
                interactable.onInteraction(player);
            }
        }

        char name;
        Room nextRoom = null;
        for (Door door : current.getDoors()) {
            if (door.canInteractWith(player)) {
                name = door.getName();
                if (currentLevel.hasRoomName(name)) {
                    nextRoom = currentLevel.getRoomByName(name);
                } else {
                    nextRoom = levels[++currentLevelId].getStart();
                }
            }
        }
        if (nextRoom == null) return;

        nextRoom.init(players);
        currentLevel.setCurrentRoom(nextRoom);
    }


}
