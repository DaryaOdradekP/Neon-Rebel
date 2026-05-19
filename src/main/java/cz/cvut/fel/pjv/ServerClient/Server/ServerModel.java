package cz.cvut.fel.pjv.ServerClient.Server;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.Interactables.EnergyDrinkMachine;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.Interactables.IntractableGameItem;
import cz.cvut.fel.pjv.impl.LevelObject.Room;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Server-side game model used in multiplayer mode.
 * <p>
 * This model is authoritative for enemy AI, player updates, room clearing
 * and room transitions. Server networking classes use this model to apply
 * client actions and broadcast the resulting state back to clients.
 */
public class ServerModel extends Model {
    private static final Logger log = LoggerFactory.getLogger(ServerModel.class);
    private final EnemyAI ai;
    private static final int REVIVE_COST = -1;
    private static final int REVIE_GIFT_HEALTH = 10;


    /**
     * Creates a server-side model.
     *
     * @param players player units managed by the server
     * @param unitManager unit manager containing active units
     * @param ai enemy AI used by the server model
     */
    public ServerModel(GameUnit[] players, UnitManager unitManager, EnemyAI ai) {
        super(players, unitManager, ai);
        this.ai = ai;
    }

    /**
     * Updates the authoritative server-side game state.
     * <p>
     * This updates enemy AI, players, enemies, attack cooldowns,
     * room clearing state and boss transformation state.
     */
    @Override
    public void update() {
        ai.update(System.nanoTime());


        if (getEnemyCount() <= 0) {
            currentLevel.getCurrentRoom().setCleared(true);
        }

        for (GameUnit enemy : unitManager.get()) {
            if (enemy.getHealth() <= 0) continue;
            enemy.update();

            if (enemy.getAttack() != null) {
                enemy.getAttack().updateCD();
            }
        }

        int lastId = currentLevel.getCurrentRoom().getLastId();
        currentLevel.getCurrentRoom().setLastId(lastId + ai.updateBossStatus(lastId));
    }

    /**
     * Handles server-side interaction for a player.
     * <p>
     * In multiplayer mode this method mainly handles door interaction, room
     * transition and teammate revival. After changing rooms, active units are reset and the new room
     * enemies are added if the room is not cleared.
     *
     * @param player player trying to interact
     * @return interacted door, or {@code null} if no interaction happened
     */
    @Override
    public Interactable interact(GameUnit player) {
        Room current = currentLevel.getCurrentRoom();
        char name;
        tryRevive(player);

        if (!currentLevel.getCurrentRoom().isCleared()) {
            return null;
        }

        for (Interactable interactable : current.getInteractables()) {
            if (interactable.canInteractWith(player)) {
                log.info("Server Interaction");
                if (interactable instanceof EnergyDrinkMachine energyDrinkMachine) {
                    energyDrinkMachine.onInteraction(player);
                    log.info("Server Interaction with EDM, player health {}, max {}", player.getHealth(), player.getMaxHealth());
                }
            }
        }
        for (Door door : current.getDoors()) {
            if (door.canInteractWith(player)) {
                name = door.getName();
                initRoom(name);
                door.onInteraction(player);

                unitManager.reset();
                unitManager.set(players);

                Room currentRoom = currentLevel.getCurrentRoom();

                if (!currentRoom.isCleared()) {
                    unitManager.set(currentRoom.getEnemies());
                }

                return door;
            }
        }

        return null;
    }

    /**
     * Handles server-side reviving for a player.
     * <p>
     *
     * @param unit player trying to revive a teammate.
     */
    public void tryRevive(GameUnit unit) {
        log.info("Trying to revive a teammate");
        GameUnit target = null;
        for (GameUnit player : players) {
            if (unit != player) {
                target = player;
                break;
            }
        }
        if (target == null) {
            log.info("No one to revive");
            return;
        }

        if (target.getHealth() <= 0) {
            log.info("Reviving");
            target.setHealth(REVIE_GIFT_HEALTH);
            unit.incrementHealthBy(REVIVE_COST);
            unitManager.addUnit(target);
        }
    }
}
