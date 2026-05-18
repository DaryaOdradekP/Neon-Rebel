package cz.cvut.fel.pjv.ServerClient.Server;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.impl.items.ItemEffectManager;
import cz.cvut.fel.pjv.impl.items.ItemService;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Starts and controls multiplayer server networking.
 * <p>
 * This class creates the server-side model, units, item service and networking
 * communication. It also runs the server update loop that updates the model
 * and unit animation states.
 */
public class ServerNetworking {
    private final UnitManager unitManager = new UnitManager();
    private final ItemEffectManager itemEffectManager = new ItemEffectManager(unitManager);
    private final GameUnit main = new GameUnit(100, 100, true, 1, Units.DETECTIVE, itemEffectManager);
    private final GameUnit pl = new GameUnit(200, 100, true, 2, Units.DETECTIVE, itemEffectManager);
    private final EnemyAI ai = new EnemyAI(new GameUnit[]{main, pl}, unitManager);
    private final Model model = new ServerModel(new GameUnit[]{main, pl}, unitManager, ai);
    private final int port;

    long lastSlowUpdate = 0;
    final long slowUpdateInterval = 500_000_000L;

    private final ItemService itemService = new ItemService();
    private ScheduledExecutorService executor;
    private ServerClientCom com;

    /**
     * Creates server networking on the given port.
     *
     * @param port port used by server communication
     */
    public ServerNetworking(int port) {
        this.port = port;
    }

    /**
     * Starts hosting a multiplayer game.
     * <p>
     * This method loads server levels, starts the server update loop and starts
     * server communication with clients.
     */
    public void host() {
        if (executor != null) {
            executor.close();
        }

        if (com != null) {
            com.stop();
        }

        model.loadLevels(itemService, "serverlevels.txt");

        executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread t = new Thread(runnable);
            t.setDaemon(true);
            return t;
        });

        executor.scheduleAtFixedRate(() -> {
            long now = System.nanoTime();

            model.update();

            for (GameUnit unit : unitManager.get()) {
                model.updateState(unit, now);
            }

            if (now - lastSlowUpdate >= slowUpdateInterval) {
                model.updateDeathState();
                lastSlowUpdate = now;
            }
        }, 0, 16, TimeUnit.MILLISECONDS);

        com = new ServerClientCom(port, model, unitManager, itemService);
        com.start();
    }

    /**
     * Stops server networking and the server update loop.
     */
    public void stop() {
        executor.close();

        if (com != null) {
            com.stop();
        }
    }
}
