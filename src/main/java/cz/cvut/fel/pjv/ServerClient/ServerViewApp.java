package cz.cvut.fel.pjv.ServerClient;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.ServerClient.Server.ServerClientCom;
import cz.cvut.fel.pjv.ServerClient.Server.ServerModel;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import javafx.application.Application;
import javafx.stage.Stage;

public class ServerViewApp extends Application {
    private final GameUnit main = new GameUnit(100, 100, true ,1, Units.DETECTIVE);
    private final GameUnit pl = new GameUnit(200, 100, true ,2, Units.DETECTIVE);
    private final Model model = new ServerModel(new GameUnit[]{main, pl});
    private Viewer gameView;
    int port = 9876;

    @Override
    public void start(Stage stage) {
        model.loadGame();
        System.out.println("Levels loaded");
        gameView = new ServerGameView(model);
        stage.setTitle("SERVER VIEW");
        gameView.show(stage);
        stage.show();

        ServerClientCom com = new ServerClientCom(port, model);
        com.start();
    }
}