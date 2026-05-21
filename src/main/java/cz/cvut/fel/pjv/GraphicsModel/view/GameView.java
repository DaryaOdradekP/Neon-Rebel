package cz.cvut.fel.pjv.GraphicsModel.view;

import cz.cvut.fel.pjv.GraphicsModel.GameSettings;
import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.GraphicsModel.controller.KbdController;
import cz.cvut.fel.pjv.GraphicsModel.controller.MouseController;
import cz.cvut.fel.pjv.GraphicsModel.controller.TimerController;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import cz.cvut.fel.pjv.impl.utils.Constants;
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

/**
 * Main JavaFX view for the gameplay screen.
 * <p>
 * This class acts as a facade coordinating rendering, overlays, and input.
 */
public class GameView {
    private final Model model;
    private final GameUnit main;
    private final Stage stage;
    private final GameSettings gameSettings;
    private final UnitManager unitManager;
    private final StackPane root;
    private final Canvas canvas;

    private final ResourceManager resourceManager;
    private final GameRenderer renderer;
    private final OverlayManager overlayManager;

    private Scene scene;
    private MenuView menuView;
    private AnimationTimer timer;
    private KbdController kbdController;
    private MouseController mouseController;

    public GameView(Model model,
                    Stage stage,
                    GameSettings gameSettings,
                    GameUnit main,
                    UnitManager unitManager) {
        this.model = model;
        this.main = main;
        this.stage = stage;
        this.gameSettings = gameSettings;
        this.unitManager = unitManager;

        canvas = new Canvas(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        root = new StackPane(canvas);
        root.setStyle("-fx-background-color: black;");

        resourceManager = new ResourceManager();
        resourceManager.loadImages();

        renderer = new GameRenderer(canvas.getGraphicsContext2D(), resourceManager, model, main, gameSettings, unitManager);

        overlayManager = new OverlayManager(root, resourceManager, gameSettings, model, main, new OverlayManager.Callbacks() {
            @Override
            public void goToMenu() { GameView.this.goToMenu(); }
            @Override
            public void saveGame() { GameView.this.saveGame(); }
            @Override
            public void onTogglePause() { /* could be used if GameView needs to know */ }
        });

        createScene();
        setupControllers();
        initTimer();
    }

    private void createScene() {
        scene = new Scene(root, Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        scene.setFill(Color.BLACK);
    }

    private void setupControllers() {
        kbdController = new KbdController(model, this, main);
        scene.setOnKeyPressed(kbdController);
        scene.setOnKeyReleased(kbdController);

        mouseController = new MouseController(model, main, this);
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
        stage.setResizable(false);
        timer.start();
    }

    public void goToMenu() {
        timer.stop();
        menuView.show();
    }

    public void render(long now) {
        renderer.render(now);
        overlayManager.checkPlayerDeath();

        if (model.isFinalBossDefeated()) {
            overlayManager.showGameWon();
        }
    }

    public void togglePause() { overlayManager.togglePause(); }
    public boolean isPaused() { return overlayManager.isPaused(); }
    public void toggleInventory() { overlayManager.toggleInventory(); }
    public boolean isInventoryOpen() { return overlayManager.isInventoryOpen(); }
    public void toggleTrader() { overlayManager.toggleTrader(); }
    public boolean isTraderOpen() { return overlayManager.isTraderOpen(); }
    public boolean openTraderIfAvailable() { return overlayManager.openTraderIfAvailable(); }
    public void openControlsOverlay() { overlayManager.openControlsOverlay(); }
    public boolean isControlsOpen() { return overlayManager.isControlsOpen(); }
    public void openSettingsOverlay() { overlayManager.openSettingsOverlay(); }
    public boolean isSettingsOpen() { return overlayManager.isSettingsOpen(); }
    public boolean shouldUpdateGame() { return overlayManager.shouldUpdateGame(); }

    public void showStatusMessage(String message) {
        renderer.showStatusMessage(message);
    }

    private void saveGame() {
        model.saveGame();
        showStatusMessage("Game saved");
    }

    public KbdController getKbdController() {
        return kbdController;
    }
}
