package cz.cvut.fel.pjv.ServerClient.Client;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.LevelObject.Room;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClientModel extends Model {

    public ClientModel(GameUnit[] players) {
        super(players);
    }

    private final static Logger logger = LoggerFactory.getLogger(ClientModel.class);

    @Override
    public void update() {
//        EnemyAI.update();

        for (GameUnit player : players) {
//            player.update();
            if (player.getAttack() != null) {
                player.getAttack().updateCD();
            }
        }

        if (LevelUnitPositions.get().size() - players.length <= 0) currentLevel.getCurrentRoom().setCleared(true);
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
