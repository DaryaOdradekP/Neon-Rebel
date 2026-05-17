package cz.cvut.fel.pjv.GraphicsModel.view;

import cz.cvut.fel.pjv.GraphicsModel.*;
import cz.cvut.fel.pjv.GraphicsModel.controller.KbdController;
import cz.cvut.fel.pjv.GraphicsModel.controller.MouseController;
import cz.cvut.fel.pjv.GraphicsModel.controller.TimerController;
import cz.cvut.fel.pjv.impl.Interactables.EnergyDrinkMachine;
import cz.cvut.fel.pjv.impl.Interactables.Trader;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.ServerClient.Client.ClientServerCom;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import cz.cvut.fel.pjv.impl.utils.Constants;
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

import static cz.cvut.fel.pjv.impl.utils.Constants.OBJECT_SIZE;

public class GameView {
    private static final Logger logger = LoggerFactory.getLogger(GameView.class);

    private final Model model;
    private final GameUnit main;
    private Scene scene;
    private MenuView menuView;
    private final Map<ImgId, Image> images = new HashMap<>();
    private final GraphicsContext gc;
    private boolean paused = false;
    private boolean inventoryOpen = false;
    private boolean traderOpen = false;
    private AnimationTimer timer;
    private final Pane root;
    private PauseView pauseView;
    private GameOverView gameOverView;
    private InventoryView inventoryView;
    private TraderView traderView;
    private Trader currentTrader;
    private ControlsOverlayView controlsOverlayView;
    private boolean controlsOpen = false;
    private SettingsOverlayView settingsOverlayView;
    private boolean settingsOpen = false;
    private final Stage stage;
    private final GameSettings gameSettings;
    private KbdController kbdController;
    private MouseController mouseController;

    private static final int HUD_X = 20;
    private final UnitManager unitManager;

    private static final int HP_BAR_Y = 25;
    private static final int HP_BAR_WIDTH = 150;
    private static final int HP_BAR_HEIGHT = 18;

    private static final int LINE_HEIGHT = 25;
    private static final int START_Y = 25;

    private static final int BK_BAR_Y = 60;
    private static final int BK_BAR_WIDTH = 150;
    private static final int BK_BAR_HEIGHT = 14;

    private String statusMessage = null;
    private long statusMessageUntil = 0;

    public GameView(Model model, Runnable onRestart, Stage stage, GameSettings gameSettings, GameUnit main, UnitManager unitManager) {
        this.model = model;
        this.main = main;
        this.stage = stage;
        this.gameSettings = gameSettings;
        this.unitManager = unitManager;


        Canvas canvas = createCanvas();
        gc = canvas.getGraphicsContext2D();

        root = new StackPane(canvas);
        root.setStyle("-fx-background-color: black;");

        createOverlays();
        createScene();
        setupControllers();
        initTimer();

        loadImages();
        gc.setFill(Color.BLACK);
    }

    private Canvas createCanvas() {
        Canvas canvas = new Canvas(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        return canvas;
    }

    private void createOverlays() {
        createPauseView();
        createGameOverView();
        createInventoryView();
        createTraderView();
        createControlsOverlayView();
        createSettingsOverlayView();
    }

    private void createPauseView() {
        pauseView = new PauseView(
                this::togglePause,
                this::saveGame,
                this::openControlsOverlay,
                this::openSettingsOverlay,
                this::goToMenu,
                () -> System.exit(0)
        );

        setupOverlay(pauseView);
    }

    private void createSettingsOverlayView() {
        settingsOverlayView = new SettingsOverlayView(
                stage,
                gameSettings::toggleInteractionHints,
                gameSettings::areInteractionHintsEnabled,
                this::backToPauseFromSettings
        );

        setupOverlay(settingsOverlayView);
    }

    private void createGameOverView() {
        gameOverView = new GameOverView(
                this::goToMenu,
                () -> System.exit(0)
        );

        setupOverlay(gameOverView);
    }

    private void createInventoryView() {
        inventoryView = new InventoryView(images);
        setupOverlay(inventoryView);
    }

    private void createTraderView() {
        traderView = new TraderView(this::toggleTrader, images, this::buyTraderItem);
        setupOverlay(traderView);
    }

    private void createControlsOverlayView() {
        controlsOverlayView = new ControlsOverlayView(this::backToPauseFromControls);
        setupOverlay(controlsOverlayView);
    }

    private void setupOverlay(Pane pane) {
        pane.setPrefSize(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        pane.setVisible(false);
        root.getChildren().add(pane);
    }

    private void createScene() {
        scene = new Scene(root, Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        scene.setFill(Color.BLACK);
    }

    private void setupControllers() {
        kbdController = new KbdController(model, this, main);

        scene.setOnKeyPressed(kbdController);
        scene.setOnKeyReleased(kbdController);

        mouseController = new MouseController(model, main,this);

        scene.setOnMouseMoved(mouseController);
        scene.setOnMouseClicked(mouseController);
    }

    private void initTimer() {
        timer = new TimerController(model, this);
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

            // DEBUG: название объекта
            gc.setFill(Color.YELLOW);
            gc.fillText(
                    d.imgId().name() + " (" + (int) d.x() + ", " + (int) d.y() + ")",
                    d.x() + offsetX,
                    d.y() + offsetY - 5
            );
        }

        for (UnitDrawable unitDrawable : model.getUnitDrawables(now)) {
            drawRotatedImage(unitDrawable, offsetX, offsetY);
        }

        drawHud();

        if (gameSettings.areInteractionHintsEnabled()) {
            String interactionHint = model.getInteractionHint(main);

            if (interactionHint != null) {
                drawInteractionHint(interactionHint);
            }
        }

        if (statusMessage != null) {
            if (System.currentTimeMillis() < statusMessageUntil) {
                drawInteractionHint(statusMessage);
            } else {
                statusMessage = null;
            }
        }

        if (main.getHealth() <= 0 && !gameOverView.isVisible()) {

            showGameOver();
        }

        if (traderOpen && currentTrader != null &&
                !currentTrader.canInteractWith(main)) {

            toggleTrader();
        }

    }

    private void drawInteractionHint(String text) {
        double width = 280;
        double height = 35;
        double x = Constants.WINDOW_WIDTH / 2.0 - width / 2.0;
        double y = Constants.WINDOW_HEIGHT - 80;

        gc.setFill(Color.rgb(0, 0, 0, 0.7));
        gc.fillRect(x, y, width, height);

        gc.setStroke(Color.WHITE);
        gc.strokeRect(x, y, width, height);

        gc.setFill(Color.WHITE);
        gc.fillText(text, x + 25, y + 22);
    }

    private void drawBar(String label,
                         int value,
                         int maxValue,
                         int x,
                         int y,
                         int width,
                         int height,
                         Color backgroundColor,
                         Color fillColor) {

        double percent = maxValue <= 0 ? 0 : (double) value / maxValue;
        percent = Math.max(0, Math.min(1, percent));

        double currentWidth = width * percent;

        gc.setFill(Color.WHITE);
        gc.fillText(label, x, y - 5);

        gc.setFill(backgroundColor);
        gc.fillRect(x, y, width, height);

        gc.setFill(fillColor);
        gc.fillRect(x, y, currentWidth, height);

        gc.setStroke(Color.WHITE);
        gc.strokeRect(x, y, width, height);

        gc.setFill(Color.WHITE);
        gc.fillText(value + "/" + maxValue, x + width + 10, y + height - 4);
    }

    private void drawHud() {

        drawBar(
                "HP",
                main.getHealth(),
                main.getMaxHealth(),
                HUD_X,
                HP_BAR_Y,
                HP_BAR_WIDTH,
                HP_BAR_HEIGHT,
                Color.DARKRED,
                Color.RED
        );

        drawBar(
                "BK",
                main.getConcentrationPoints(),
                main.getMaxConcentrationPoints(),
                HUD_X,
                BK_BAR_Y,
                BK_BAR_WIDTH,
                BK_BAR_HEIGHT,
                Color.DARKBLUE,
                Color.BLUE
        );

        gc.setFill(Color.GOLD);
        gc.fillText(
                "Gold: " + main.getCoins(),
                HUD_X,
                START_Y + 3 * LINE_HEIGHT
        );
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
                    image.srcX(),
                    image.srcY(),
                    image.width(),
                    image.height(),
                    -image.width() / 2,
                    -image.height() / 2,
                    image.width(),
                    image.height()
            );
        }

        gc.restore();
    }

    private void loadImages() {
        for (ImgId imgId : ImgId.values()) {
            String path = "/" + imgId.getImageName();

            if (getClass().getResource(path) == null) {
                logger.warn("Image not found: {}", path);
                continue;
            }

            Image image = new Image(getClass().getResource(path).toExternalForm());
            images.put(imgId, image);
            imgId.setWidth(image.getWidth());
            imgId.setHeight(image.getHeight());
        }
    }

    public void togglePause() {
        if (controlsOpen) {
            controlsOpen = false;
            controlsOverlayView.setVisible(false);
            pauseView.setVisible(true);
            paused = true;
            return;
        }

        if (settingsOpen) {
            settingsOpen = false;
            settingsOverlayView.setVisible(false);
            pauseView.setVisible(true);
            paused = true;
            return;
        }

        paused = !paused;
        pauseView.setVisible(paused);
    }

    public boolean isPaused() {
        return paused;
    }

    public void showGameOver() {
        gameOverView.updateStats(
                main.getCoins(),
                main.getInventory().getItems().size()
        );

        gameOverView.setVisible(true);

        pauseView.setVisible(false);
        inventoryView.setVisible(false);
        traderView.setVisible(false);
        controlsOverlayView.setVisible(false);
        settingsOverlayView.setVisible(false);

        settingsOpen = false;
        paused = true;
        inventoryOpen = false;
        traderOpen = false;
        controlsOpen = false;
    }

    public boolean isInventoryOpen() {
        return inventoryOpen;
    }

    public void toggleInventory() {
        if (!inventoryOpen && (paused || traderOpen || controlsOpen || settingsOpen)) {
            return;
        }

        inventoryOpen = !inventoryOpen;

        if (inventoryOpen) {
            inventoryView.update(main);
        }

        inventoryView.setVisible(inventoryOpen);

        paused = inventoryOpen;
        pauseView.setVisible(false);
    }

    public void toggleTrader() {
        traderOpen = false;
        traderView.setVisible(false);
        currentTrader = null;
        paused = false;
    }

    public boolean isTraderOpen() {
        return traderOpen;
    }

    private void buyTraderItem(int index) {
        if (currentTrader == null) {
            traderView.showMessage("No trader selected");
            return;
        }

        var result = currentTrader.buyItem(main, index);

        switch (result) {
            case SUCCESS -> {
                traderView.update(currentTrader.getItemsForSale());
                traderView.showMessage("Item bought");
            }
            case NOT_ENOUGH_COINS -> traderView.showMessage("Not enough gold");
            case ALREADY_OWNED -> traderView.showMessage("Item already owned");
            case NO_ITEMS -> traderView.showMessage("No items available");
            case TOO_FAR -> {
                traderView.showMessage("Too far from trader");
                toggleTrader();
            }
            default -> traderView.showMessage("Cannot buy item");
        }
    }

    public boolean openTraderIfAvailable() {
        currentTrader = model.getAvailableTrader(main);

        if (currentTrader == null) {
            return false;
        }

        traderOpen = true;
        traderView.update(currentTrader.getItemsForSale());
        traderView.setVisible(true);

        paused = true;
        pauseView.setVisible(false);
        inventoryView.setVisible(false);
        inventoryOpen = false;

        return true;
    }

    public void openControlsOverlay() {
        controlsOpen = true;
        controlsOverlayView.setVisible(true);

        pauseView.setVisible(false);
        paused = true;
    }

    private void backToPauseFromControls() {
        controlsOpen = false;
        controlsOverlayView.setVisible(false);

        pauseView.setVisible(true);
        paused = true;
    }

    public boolean isControlsOpen() {
        return controlsOpen;
    }

    public void showStatusMessage(String message) {
        statusMessage = message;
        statusMessageUntil = System.currentTimeMillis() + 2000;
    }

    public boolean useEnergyDrinkMachineIfAvailable() {
        EnergyDrinkMachine machine = model.getAvailableEnergyDrinkMachine(main);

        if (machine == null) {
            return false;
        }

        var result = machine.onInteraction(main);

        switch (result) {
            case SUCCESS -> showStatusMessage("Energy drink used");
            case NOT_ENOUGH_COINS -> showStatusMessage("Not enough gold");
            case TOO_FAR -> showStatusMessage("Too far");
            default -> showStatusMessage("Cannot use machine");
        }

        return true;
    }

    public boolean shouldUpdateGame() {
        return !paused
                && !inventoryOpen
                && !traderOpen
                && !controlsOpen
                && !settingsOpen;
    }

    public void openSettingsOverlay() {
        settingsOpen = true;
        settingsOverlayView.setVisible(true);

        pauseView.setVisible(false);
        paused = true;
    }

    private void backToPauseFromSettings() {
        settingsOpen = false;
        settingsOverlayView.setVisible(false);

        pauseView.setVisible(true);
        paused = true;
    }

    private void saveGame() {
        model.saveGame();
        showStatusMessage("Game saved");
    }

    public boolean isSettingsOpen() {
        return settingsOpen;
    }

    public KbdController getKbdController() {
        return kbdController;
    }

    public MouseController getMouseController() {
        return mouseController;
    }
}
