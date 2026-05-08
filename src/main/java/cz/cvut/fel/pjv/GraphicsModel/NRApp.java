package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.GraphicsModel.view.GameView;
import cz.cvut.fel.pjv.ServerClient.Client.ClientModel;
import cz.cvut.fel.pjv.ServerClient.Client.ClientServerCom;
import cz.cvut.fel.pjv.ServerClient.Server.ServerNetworking;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import javafx.application.Application;
import javafx.stage.Stage;

public class NRApp extends Application {
    private final GameUnit main = new GameUnit(100, 100, true ,1, Units.DETECTIVE);

    private final GameUnit pl = new GameUnit(200, 100, true ,2, Units.DETECTIVE);
    private final Model model = new ClientModel(new GameUnit[]{main, pl});
    private GameView gameView;
//    private MenuView menuView;


    @Override
    public void start(Stage stage) throws Exception {
        model.loadGame();
        model.loadLevels();
        ClientServerCom com = new ClientServerCom("localhost", model, main, 9876);
        System.out.println("Levels loaded");
        gameView = new GameView(model, main, com);
        stage.setTitle("Client!");
        gameView.show(stage);
        stage.show();


        com.start();


//        ServerNetworking serverNetworking = new ServerNetworking(9876);
//        serverNetworking.host();
    }
}
