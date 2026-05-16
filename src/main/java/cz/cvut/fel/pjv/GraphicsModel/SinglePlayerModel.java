package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;

public class SinglePlayerModel extends Model{

    private final EnemyAI ai;
    public SinglePlayerModel(GameUnit[] players, UnitManager unitManager, EnemyAI ai) {
        super(players, unitManager);
        this.ai = ai;
    }

    @Override
    public void update() {
        ai.update();

        for (GameUnit player : players) {
            player.update();

            if (player.getAttack() != null) {
                player.getAttack().updateCD();
            }
        }

        if (unitManager.get().size() - players.length <= 0) {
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
        return null;
    }
}
