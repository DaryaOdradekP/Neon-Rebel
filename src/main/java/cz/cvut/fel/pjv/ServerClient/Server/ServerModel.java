package cz.cvut.fel.pjv.ServerClient.Server;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.LevelObject.Room;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

public class ServerModel extends Model {

    public ServerModel(GameUnit[] players) {
        super(players);
    }

    @Override
    public void update() {
        EnemyAI.update();

        for (GameUnit player : this.players) {
            player.update();
            if (player.getAttack() != null) {
                player.getAttack().updateCD();
            }
        }

        if (LevelUnitPositions.get().size() - players.length <= 0) currentLevel.getCurrentRoom().setCleared(true);
        for (GameUnit enemy : LevelUnitPositions.get()) {
            enemy.update();
            System.out.println(enemy.getVx());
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
                return door;
            }
        }
        return null;
    }
}
