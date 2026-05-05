package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.GraphicsModel.view.GameView;
import cz.cvut.fel.pjv.GraphicsModel.view.MenuView;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.UnitStats;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import javafx.application.Application;
import javafx.stage.Stage;

public class NRApp extends Application {
    private GameView gameView;
    private MenuView menuView;

    @Override
    public void start(Stage stage) {
        menuView = new MenuView(stage, () -> startGame(stage));

        stage.setTitle("Neon Rebel");
        menuView.show();
    }

    private void startGame(Stage stage) {
        GameUnit main = new GameUnit(100, 100, true, 1, Units.DETECTIVE);
        Model model = new Model(new GameUnit[]{main}, main);

        model.loadGame();
        System.out.println("Levels loaded");

        main.addCoins(100);

        main.addItemToInventory(new Item(ItemType.NEON_EMITTER, 5));
        main.addItemToInventory(new Item(ItemType.OVERCLOCK_CHIP, 7));
        main.addItemToInventory(new Item(ItemType.ENERGY_CONDENSER, 10));

        gameView = new GameView(model);
        gameView.setMenuView(menuView);
        gameView.show(stage);
    }
}
