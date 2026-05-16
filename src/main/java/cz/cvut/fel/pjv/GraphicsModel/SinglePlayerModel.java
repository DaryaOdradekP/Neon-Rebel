package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.LevelObject.Room;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SinglePlayerModel extends Model{

    private static final Logger logger = LoggerFactory.getLogger(SinglePlayerModel.class);

    public SinglePlayerModel(GameUnit main, UnitManager unitManager, EnemyAI ai) {
        super(new GameUnit[]{main}, unitManager, ai);
    }

    @Override
    public void update() {
        ai.update(System.nanoTime());

        for (GameUnit player : players) {
            player.update();

            if (player.getAttack() != null) {
                player.getAttack().updateCD();
            }
        }

        if (getEnemyCount() <= 0) {
            currentLevel.getCurrentRoom().setCleared(true);
        }

        for (GameUnit enemy : unitManager.get()) {
            enemy.update();

            if (enemy.getAttack() != null) {
                enemy.getAttack().updateCD();
            }
        }

        int lastId = currentLevel.getCurrentRoom().getLastId();
        currentLevel.getCurrentRoom().setLastId(lastId + ai.updateBossStatus(lastId));
    }

    @Override
    public Interactable interact(GameUnit player) {
        Room current = currentLevel.getCurrentRoom();
        for (Interactable interactable : current.getInteractables()) {
            if (interactable.canInteractWith(player)) {
                interactable.onInteraction(player);
                return interactable;
            }
        }

        if (!currentLevel.getCurrentRoom().isCleared()) {
            logger.info("Cannot interact with doors, the current room is not cleared. Enemies left {}", unitManager.get().size());
            return null;
        }
        char name;
        for (Door door : current.getDoors()) {
            if (door.canInteractWith(player)) {
                name = door.getName();
                clearDeathVisuals();
                this.initRoom(name);
                return door;
            }
        }
        return null;
    }

    public int getEnemyCount() {
        int count = 0;
        for (GameUnit unit : unitManager.get()) if (! unit.isAlly()) count++;
        return count;
    }
}
