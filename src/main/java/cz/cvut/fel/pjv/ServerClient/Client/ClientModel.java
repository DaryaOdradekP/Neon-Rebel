package cz.cvut.fel.pjv.ServerClient.Client;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.LevelObject.Room;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClientModel extends Model {


    public ClientModel(GameUnit[] players, UnitManager unitManager, EnemyAI ai) {
        super(players, unitManager, ai);
    }

    private final static Logger logger = LoggerFactory.getLogger(ClientModel.class);

    @Override
    public void update() {

        for (GameUnit player : players) {
            if (player.getAttack() != null) {
                player.getAttack().updateCD();
            }
        }

        if (unitManager.get().size() - players.length <= 0) {
            currentLevel.getCurrentRoom().setCleared(true);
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
            }
        }
        return null;
    }


}
