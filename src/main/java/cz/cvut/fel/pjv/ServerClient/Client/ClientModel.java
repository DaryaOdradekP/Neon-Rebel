package cz.cvut.fel.pjv.ServerClient.Client;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;

public class ClientModel extends Model {

    public ClientModel(GameUnit[] players) {
        super(players);
    }

    @Override
    public void update() {
        EnemyAI.update();

        for (GameUnit player : players) {
//            player.update();
            if (player.getAttack() != null) {
                player.getAttack().updateCD();
            }
        }

//        if (LevelUnitPositions.get().size() - players.length <= 0) currentLevel.getCurrentRoom().setCleared(true);
    }
}
