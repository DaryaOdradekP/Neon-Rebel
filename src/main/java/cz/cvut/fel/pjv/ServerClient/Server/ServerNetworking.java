package cz.cvut.fel.pjv.ServerClient.Server;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.ServerClient.Viewer;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ServerNetworking {
    private final GameUnit main = new GameUnit(100, 100, true ,1, Units.DETECTIVE);
    private final GameUnit pl = new GameUnit(200, 100, true ,2, Units.DETECTIVE);
    private final Model model = new ServerModel(new GameUnit[]{main, pl});
    private final int port;
    long lastSlowUpdate = 0;
    final long slowUpdateInterval = 500_000_000L;

    public ServerNetworking(int port) {
        this.port = port;
    }

    public void host() {
        model.loadLevels();
        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread t = new Thread(runnable);
            t.setDaemon(false);
            return t;
        });

        executor.scheduleAtFixedRate(() -> {
            long now = System.nanoTime();
            model.update();
            for (GameUnit unit : LevelUnitPositions.get()) {
                model.updateState(unit, now);
            }


            // 2. SLOW LOGIC (2 FPS)
            if (now - lastSlowUpdate >= slowUpdateInterval) {
                model.updateDeathState();
                lastSlowUpdate = now;
            }
        }, 0, 16, TimeUnit.MILLISECONDS);

        ServerClientCom com = new ServerClientCom(port, model);
        com.start();
    }
}
