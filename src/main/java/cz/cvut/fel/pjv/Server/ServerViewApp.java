package cz.cvut.fel.pjv.Server;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.Server.Communication.ServerCommunication;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.Units;
import javafx.application.Application;
import javafx.stage.Stage;

public class ServerViewApp extends Application {
    private final GameUnit main = new GameUnit(100, 100, true ,1, Units.DETECTIVE);
    private final Model model = new Model(new GameUnit[]{main});
    private Viewer gameView;
    int port = 9876;

    @Override
    public void start(Stage stage) throws Exception {
        model.loadGame();
        System.out.println("Levels loaded");
        gameView = new ServerGameView(model);
        stage.setTitle("SERVER VIEW");
        gameView.show(stage);
        stage.show();

        ServerCommunication sc = new ServerCommunication(port, model);
        Thread t1 = new Thread(sc);
        t1.start();
    }
}