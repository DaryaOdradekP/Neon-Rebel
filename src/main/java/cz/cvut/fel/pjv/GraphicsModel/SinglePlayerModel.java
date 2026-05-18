package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.LevelObject.Room;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Game model implementation for singleplayer mode.
 * <p>
 * This model updates the single local player, enemy AI, room clearing logic,
 * enemy units and boss status. It also handles direct interactions with
 * interactable objects and doors in the current room.
 */
public class SinglePlayerModel extends Model {

    private static final Logger logger = LoggerFactory.getLogger(SinglePlayerModel.class);

    /**
     * Creates a singleplayer model with one main player.
     *
     * @param main main player controlled by the user
     * @param unitManager manager that stores active units in the current game
     * @param ai enemy AI used in singleplayer mode
     */
    public SinglePlayerModel(GameUnit main, UnitManager unitManager, EnemyAI ai) {
        super(new GameUnit[]{main}, unitManager, ai);
    }

    /**
     * Updates one game tick in singleplayer mode.
     * <p>
     * The method updates enemy AI, player units, room clearing status,
     * enemy units and possible boss phase changes.
     */
    @Override
    public void update() {
        ai.update(System.nanoTime());

        for (GameUnit player : players) {
            player.update();
        }

        if (getEnemyCount() <= 0) {
            currentLevel.getCurrentRoom().setCleared(true);
        }

        for (GameUnit enemy : unitManager.get()) {
            if (enemy.isAlly()) {
                continue;
            }

            enemy.update();
        }

        int lastId = currentLevel.getCurrentRoom().getLastId();
        currentLevel.getCurrentRoom().setLastId(lastId + ai.updateBossStatus(lastId));
    }

    /**
     * Handles player interaction with interactable objects and doors.
     * <p>
     * Interactable objects are checked first. Doors can be used only after
     * the current room has been cleared.
     *
     * @param player player performing the interaction
     * @return object that was interacted with, or {@code null} if no interaction happened
     */
    @Override
    public Interactable interact(GameUnit player) {
        Room current = currentLevel.getCurrentRoom();

        for (Interactable interactable : current.getInteractables()) {
            if (interactable.canInteractWith(player)) {
                interactable.onInteraction(player);
                return interactable;
            }
        }

        if (!current.isCleared()) {
            logger.info(
                    "Cannot interact with doors, the current room is not cleared. Enemies left {}",
                    getEnemyCount()
            );
            return null;
        }

        for (Door door : current.getDoors()) {
            if (door.canInteractWith(player)) {
                char name = door.getName();

                clearDeathVisuals();
                initRoom(name);

                return door;
            }
        }

        return null;
    }

    /**
     * Counts all active enemy units.
     *
     * @return number of active non-ally units
     */
    public int getEnemyCount() {
        int count = 0;

        for (GameUnit unit : unitManager.get()) {
            if (!unit.isAlly()) {
                count++;
            }
        }

        return count;
    }
}
