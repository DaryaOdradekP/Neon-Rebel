package cz.cvut.fel.pjv.GraphicsModel.view;

import cz.cvut.fel.pjv.GraphicsModel.Drawable;
import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.GraphicsModel.UnitDrawable;
import cz.cvut.fel.pjv.GraphicsModel.controller.Cursor;
import cz.cvut.fel.pjv.GraphicsModel.controller.KbdController;
import cz.cvut.fel.pjv.GraphicsModel.controller.MouseController;
import cz.cvut.fel.pjv.GraphicsModel.controller.TimerController;
import cz.cvut.fel.pjv.impl.utils.Constants;
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.stage.Stage;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class GameView {
    private final Model model;
    private final Scene scene;
    private MenuView menuView;
    private final Map<ImgId, Image> images = new HashMap<>();
    private final GraphicsContext gc;
    private final AnimationTimer timer;
    private boolean paused = false;
    private final Pane root;
    private final PauseView pauseView;
    private final GameOverView gameOverView;
    private final InventoryView inventoryView;
    private boolean inventoryOpen = false;

    private static final int HUD_X = 20;

    private static final int HP_BAR_Y = 25;
    private static final int HP_BAR_WIDTH = 150;
    private static final int HP_BAR_HEIGHT = 18;

    private static final int LINE_HEIGHT = 25;
    private static final int START_Y = 25;

    private static final int OBJECT_SIZE = 64;
    private static final int UNIT_SIZE = 48;

    private static final int BK_BAR_Y = 60;
    private static final int BK_BAR_WIDTH = 150;
    private static final int BK_BAR_HEIGHT = 14;

    public GameView(Model model) {
        this.model = model;

        Canvas canvas = new Canvas(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        canvas.setOnMouseClicked(new MouseController(model, this));

        gc = canvas.getGraphicsContext2D();

        root = new Pane(canvas);

        pauseView = new PauseView(
                this::togglePause,
                this::goToMenu,
                () -> System.exit(0)
        );

        gameOverView = new GameOverView(
                () -> {
                    // restart позже сделаем нормально
                    goToMenu();
                },
                this::goToMenu,
                () -> System.exit(0)
        );

        gameOverView.setPrefSize(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        gameOverView.setVisible(false);

        root.getChildren().add(gameOverView);

        inventoryView = new InventoryView(images);
        inventoryView.setPrefSize(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        inventoryView.setVisible(false);

        root.getChildren().add(inventoryView);

        pauseView.setPrefSize(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        pauseView.setVisible(false);

        root.getChildren().add(pauseView);

        scene = new Scene(root, Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);

        KbdController kbdController = new KbdController(model, this);
        scene.setOnKeyPressed(kbdController); scene.setOnKeyReleased(kbdController);

        MouseController mouseController = new MouseController(model, this);
        scene.setOnMouseMoved(mouseController); scene.setOnMouseClicked(mouseController);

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
        gc.clearRect(0, 0, Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);

        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);

        double roomWidth = Constants.getRoomWidth();
        double roomHeight = Constants.getRoomHeight();

        double offsetX = (Constants.WINDOW_WIDTH - roomWidth) / 2;
        double offsetY = (Constants.WINDOW_HEIGHT - roomHeight) / 2;

        Image background = images.get(ImgId.BGR);
        if (background != null) {
            gc.drawImage(
                    background,
                    offsetX,
                    offsetY,
                    roomWidth,
                    roomHeight
            );
        }

        for (Drawable d : model.getDrawables()) {
            if (d.imgId() == ImgId.BGR) {
                continue;
            }

            Image image = images.get(d.imgId());

            if (image != null) {
                gc.drawImage(image, d.x() + offsetX, d.y() + offsetY, OBJECT_SIZE, OBJECT_SIZE);
            }
        }

        for (UnitDrawable unitDrawable : model.getUnitDrawables(now)) {
            drawRotatedImage(unitDrawable, offsetX, offsetY);
        }

        drawHud();

        if (model.getMain().getHealth() <= 0) {
            gameOverView.setVisible(true);
        }

    }

    private void drawHud() {
        int health = model.getMain().getHealth();
        int maxHealth = model.getMain().getMaxHealth();

        double healthPercent = (double) health / maxHealth;
        double currentHpWidth = HP_BAR_WIDTH * healthPercent;

        // фон полоски
        gc.setFill(Color.DARKRED);
        gc.fillRect(HUD_X, HP_BAR_Y, HP_BAR_WIDTH, HP_BAR_HEIGHT);

        // текущее здоровье
        gc.setFill(Color.RED);
        gc.fillRect(HUD_X, HP_BAR_Y, currentHpWidth, HP_BAR_HEIGHT);

        // рамка
        gc.setStroke(Color.WHITE);
        gc.strokeRect(HUD_X, HP_BAR_Y, HP_BAR_WIDTH, HP_BAR_HEIGHT);

        // текст рядом
        gc.setFill(Color.WHITE);
        gc.fillText(health + "/" + maxHealth, HUD_X + HP_BAR_WIDTH + 10, HP_BAR_Y + 14);

        int concentration = model.getMain().getConcentrationPoints();
        int maxConcentration = model.getMain().getMaxConcentrationPoints();

        double concentrationPercent = (double) concentration / maxConcentration;
        double currentBkWidth = BK_BAR_WIDTH * concentrationPercent;

        gc.setFill(Color.DARKBLUE);
        gc.fillRect(HUD_X, BK_BAR_Y, BK_BAR_WIDTH, BK_BAR_HEIGHT);

        gc.setFill(Color.BLUE);
        gc.fillRect(HUD_X, BK_BAR_Y, currentBkWidth, BK_BAR_HEIGHT);

        gc.setStroke(Color.WHITE);
        gc.strokeRect(HUD_X, BK_BAR_Y, BK_BAR_WIDTH, BK_BAR_HEIGHT);

        gc.setFill(Color.WHITE);
        gc.fillText(concentration + "/" + maxConcentration, HUD_X + BK_BAR_WIDTH + 10, BK_BAR_Y + 12);

        gc.fillText("Gold: " + model.getMain().getTotalGoldCollected(), HUD_X, START_Y + 3 * LINE_HEIGHT);
    }

    public void drawRotatedImage(UnitDrawable image, double offsetX, double offsetY) {
        gc.save();

        double pivotX = image.x() + offsetX + image.width() / 2;
        double pivotY = image.y() + offsetY + image.height() / 2;

        gc.translate(pivotX, pivotY);
        gc.rotate(image.rotation() - 90);

        Image unitImage = images.get(image.imgId());

        if (unitImage != null) {
            gc.drawImage(
                    unitImage,
                    -UNIT_SIZE / 2.0,
                    -UNIT_SIZE / 2.0,
                    UNIT_SIZE,
                    UNIT_SIZE
            );
        }
        gc.restore();
    }

    private void loadImages() {
        for (ImgId imgId : ImgId.values()) {
            String path = "/" + imgId.getImageName();

            if (getClass().getResource(path) == null) {
                System.out.println("IMAGE NOT FOUND: " + path);
                continue;
            }

            Image image = new Image(getClass().getResource(path).toExternalForm());
            images.put(imgId, image);
            imgId.setWidth(image.getWidth());
            imgId.setHeight(image.getHeight());
        }
    }

    public void togglePause() {
        paused = !paused;
        pauseView.setVisible(paused);
    }

    public boolean isPaused() {
        return paused;
    }

    public void showGameOver() {
        gameOverView.setVisible(true);
        paused = true;
        pauseView.setVisible(false);
    }

    public boolean isInventoryOpen() {
        return inventoryOpen;
    }

    public void toggleInventory() {
        inventoryOpen = !inventoryOpen;

        if (inventoryOpen) {
            inventoryView.update(model.getMain());
        }

        inventoryView.setVisible(inventoryOpen);

        paused = inventoryOpen;
        pauseView.setVisible(false);
    }

}
