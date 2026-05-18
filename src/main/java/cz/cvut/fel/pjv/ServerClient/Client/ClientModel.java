package cz.cvut.fel.pjv.ServerClient.Client;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.LevelObject.Room;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client-side game model used in multiplayer mode.
 * <p>
 * This model updates only local cooldowns and client-side room state.
 * Most authoritative game state is received from the server through
 * networking classes.
 */
public class ClientModel extends Model {
    private static final Logger logger = LoggerFactory.getLogger(ClientModel.class);

    /**
     * Creates a client-side model.
     *
     * @param players player units known by this client
     * @param unitManager unit manager containing active units
     * @param ai enemy AI used by the shared model logic
     */
    public ClientModel(GameUnit[] players, UnitManager unitManager, EnemyAI ai) {
        super(players, unitManager, ai);
    }

    /**
     * Updates client-side model state.
     * <p>
     * The client updates player cooldowns, marks the room as cleared when
     * no enemies remain and updates boss transformation state.
     */
    @Override
    public void update() {
        for (GameUnit player : players) {
            player.updateCd();
        }

        if (getEnemyCount() <= 0) {
            currentLevel.getCurrentRoom().setCleared(true);
        }

        int lastId = currentLevel.getCurrentRoom().getLastId();
        currentLevel.getCurrentRoom().setLastId(lastId + ai.updateBossStatus(lastId));
    }

    /**
     * Handles local interaction with interactable objects.
     * <p>
     * In multiplayer mode the interaction itself is also sent to the server,
     * so this method only applies local interactable behavior.
     *
     * @param player player trying to interact
     * @return currently always {@code null}
     */
    @Override
    public Interactable interact(GameUnit player) {
        Room current = currentLevel.getCurrentRoom();
        if (!current.isCleared()) {
            logger.info(
                    "Cannot interact, the current room is not cleared. Enemies left {}",
                    getEnemyCount()
            );
            return null;
        }

        for (Interactable interactable : current.getInteractables()) {
            if (interactable.canInteractWith(player)) {
                interactable.onInteraction(player);
            }
        }

        return null;
    }
}
