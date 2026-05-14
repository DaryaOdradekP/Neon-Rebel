package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.GraphicsModel.view.GameView;
import cz.cvut.fel.pjv.ServerClient.Client.ClientModel;
import cz.cvut.fel.pjv.ServerClient.Client.ClientServerCom;
import cz.cvut.fel.pjv.ServerClient.Server.ServerNetworking;
import cz.cvut.fel.pjv.impl.items.ItemEffectManager;
import cz.cvut.fel.pjv.impl.items.ItemService;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.Attacks;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.Dash;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class NRApp extends Application {
    private final UnitManager unitManager = new UnitManager();
    private final ItemEffectManager itemEffectManager = new ItemEffectManager(unitManager);
    private final GameUnit main = new GameUnit(100, 100, true ,1, Units.DETECTIVE, itemEffectManager);
    private final GameUnit pl = new GameUnit(200, 100, true ,2, Units.DETECTIVE, itemEffectManager);
    private final Model model = new ClientModel(new GameUnit[]{main, pl}, unitManager);
    private GameView gameView;
//    private MenuView menuView;


    @Override
    public void start(Stage stage) throws Exception {
        main.setAttack(new Attack(main, Attacks.PUNCTURE, unitManager));
        main.setSkill(new Dash(main, 200 ,10));
        model.loadGame();
        ClientServerCom com = new ClientServerCom("localhost", model, main, 9876, unitManager);
        com.start();


//        ServerNetworking serverNetworking = new ServerNetworking(9876);
//        serverNetworking.host();


        ItemService itemService = new ItemService(com);
        while (!com.isReady()) {
            Thread.sleep(500);
        }
        System.out.println("Levels got");


        model.loadLevels(itemService, model.LEVEL_SAVE_FILE_PATH);
        System.out.println("Levels loaded");

        gameView = new GameView(model, main, com, unitManager);



        stage.setTitle("Client!");
        gameView.show(stage);
        stage.show();





    }
}
