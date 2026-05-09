package cz.cvut.fel.pjv.ServerClient.Server;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.LevelObject.Room;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;

public class ServerModel extends Model {
    private final EnemyAI ai;
    public ServerModel(GameUnit[] players, UnitManager unitManager, EnemyAI ai) {
        this.ai = ai;
        super(players, unitManager);
    }

    @Override
    public void update() {
        ai.update();

        for (GameUnit player : this.players) {
            player.update();
            if (player.getAttack() != null) {
                player.getAttack().updateCD();
            }
        }

        if (unitManager.get().size() - players.length <= 0) currentLevel.getCurrentRoom().setCleared(true);
        for (GameUnit enemy : unitManager.get()) {
            enemy.update();
            if (enemy.getAttack() != null) {
                enemy.getAttack().updateCD();
            }
        }
    }

    @Override
    public Interactable interact(GameUnit player) {
        Room current = currentLevel.getCurrentRoom();
        char name;
        if (!currentLevel.getCurrentRoom().isCleared()) return null;
        for (Door door : current.getDoors()) {
            if (door.canInteractWith(player)) {
                name = door.getName();
                initRoom(name);

                unitManager.reset();
                unitManager.set(players);
                ai.reset();
                Room currentRoom = currentLevel.getCurrentRoom();
                if (!currentRoom.isCleared()) {
                    unitManager.set(currentRoom.getEnemies());
                }
                return door;
            }
        }
        return null;
    }
}
