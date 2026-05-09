package cz.cvut.fel.pjv.GraphicsModel.view;

import cz.cvut.fel.pjv.GraphicsModel.Drawable;
import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.GraphicsModel.UnitDrawable;
import cz.cvut.fel.pjv.GraphicsModel.controller.KbdController;
import cz.cvut.fel.pjv.GraphicsModel.controller.MouseController;
import cz.cvut.fel.pjv.GraphicsModel.controller.TimerController;
import cz.cvut.fel.pjv.ServerClient.Client.ClientServerCom;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import cz.cvut.fel.pjv.impl.utils.Constants;
import cz.cvut.fel.pjv.ServerClient.Viewer;
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;

public class GameView implements Viewer {
    private final Model model;
    private final GameUnit main;
    private final Scene scene;
    private MenuView menuView;
    private final Map<ImgId, Image> images = new HashMap<>();
    private final GraphicsContext gc;
    private final AnimationTimer timer;
    private final UnitManager unitManager;

    public GameView(Model model, GameUnit main, ClientServerCom com, UnitManager unitManager) {
        this.model = model;
        this.main = main;
        this.unitManager = unitManager;
        Canvas canvas = new Canvas(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);

        gc = canvas.getGraphicsContext2D();
        Pane pane = new Pane(canvas);
        scene = new Scene(pane, Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        KbdController kbdController = new KbdController(model, this, main, com);
        scene.setOnKeyPressed(kbdController); scene.setOnKeyReleased(kbdController);

        MouseController mouseController = new MouseController(model, main);
        scene.setOnMouseMoved(mouseController); scene.setOnMouseClicked(mouseController);
        canvas.setOnMouseClicked(mouseController);

        timer = new TimerController(model, this);
        loadImages();
        gc.setFill(Color.BLACK);
    }

    public void setMenuView(MenuView menuView) {
        this.menuView = menuView;
    }

    public void show(Stage stage) {
        stage.setScene(scene);
        timer.start();
    }

    public void goToMenu() {
        timer.stop();
        menuView.show();
    }

    public void render(long now) {
        main.setDirection(unitManager.angleToCursor(main));
        gc.clearRect(0, 0, Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        for (Drawable d : model.getDrawables()) {
            gc.drawImage(images.get(d.imgId()), d.x(), d.y());
        }
        for (UnitDrawable unitDrawable : model.getUnitDrawables(now)) {
            drawRotatedImage(unitDrawable);
        }

        // fill out of level
        gc.fillRect(0, 0, Constants.WINDOW_WIDTH, Constants.getRoomYmin());
        gc.fillRect(0, 0, Constants.getRoomXmin(), Constants.WINDOW_HEIGHT);

        gc.fillRect(0, Constants.getRoomYmax(), Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT - Constants.getRoomYmax());
        gc.fillRect(Constants.getRoomXmax(), Constants.getRoomYmin(), Constants.WINDOW_WIDTH - Constants.getRoomXmax(), Constants.getRoomHeight());
    }

    public void drawRotatedImage( UnitDrawable image) {
        gc.save();

            double pivotX = image.x() + image.width()/ 2;
        double pivotY = image.y() + image.height() / 2;

        gc.translate(pivotX, pivotY);
        gc.rotate(image.rotation() - 90);
        gc.drawImage(images.get(image.imgId()), image.srcX(), image.srcY(), image.width(), image.height(), -image.width() / 2, -image.height() / 2, image.width(), image.height());

        gc.restore();
    }

    private void loadImages() {
        for (ImgId imgId : ImgId.values()) {
            Image image = new Image(imgId.getImageName());
            images.put(imgId, image);
            imgId.setWidth(image.getWidth());
            imgId.setHeight(image.getHeight());
        }
    }

}
