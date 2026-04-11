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

    public Model(Level[] levels, GameUnit[] players) {
        this.levels = levels;
        this.currentLevel = levels[0];
        this.players = players;
    }

    public void init() {}

    public void update() {}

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
                if (!currentLevel.hasRoomName(name)) continue;
                nextRoom = currentLevel.getRoomByName(name);
            }
        }
        if (nextRoom == null) return;

        nextRoom.init(players);
    }


}
