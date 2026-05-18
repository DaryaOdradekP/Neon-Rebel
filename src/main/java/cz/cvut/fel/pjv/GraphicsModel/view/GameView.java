package cz.cvut.fel.pjv.GraphicsModel.view;

import cz.cvut.fel.pjv.GraphicsModel.Drawable;
import cz.cvut.fel.pjv.GraphicsModel.GameSettings;
import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.GraphicsModel.UnitDrawable;
import cz.cvut.fel.pjv.GraphicsModel.controller.KbdController;
import cz.cvut.fel.pjv.GraphicsModel.controller.MouseController;
import cz.cvut.fel.pjv.GraphicsModel.controller.TimerController;
import cz.cvut.fel.pjv.impl.Interactables.EnergyDrinkMachine;
import cz.cvut.fel.pjv.impl.Interactables.Trader;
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
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

import static cz.cvut.fel.pjv.impl.utils.Constants.OBJECT_SIZE;

/**
 * Main JavaFX view for the gameplay screen.
 * <p>
 * This class creates the canvas, scene, input controllers, game loop timer
 * and all gameplay overlays. It renders the current model state, including
 * room objects, units, HUD, interaction hints, status messages and overlay
 * screens such as pause, inventory, trader, settings and game over.
 */
public class GameView {
    private static final Logger logger = LoggerFactory.getLogger(GameView.class);

    private static final int HUD_X = 20;

    private static final int HP_BAR_Y = 25;
    private static final int HP_BAR_WIDTH = 150;
    private static final int HP_BAR_HEIGHT = 18;

    private static final int BK_BAR_Y = 60;
    private static final int BK_BAR_WIDTH = 150;
    private static final int BK_BAR_HEIGHT = 14;

    private static final int LINE_HEIGHT = 25;
    private static final int START_Y = 25;

    private final Model model;
    private final GameUnit main;
    private final Stage stage;
    private final GameSettings gameSettings;
    private final UnitManager unitManager;
    private final Map<ImgId, Image> images = new HashMap<>();
    private final GraphicsContext gc;
    private final Pane root;

    private Scene scene;
    private MenuView menuView;
    private AnimationTimer timer;

    private KbdController kbdController;
    private MouseController mouseController;

    private PauseView pauseView;
    private GameOverView gameOverView;
    private InventoryView inventoryView;
    private TraderView traderView;
    private ControlsOverlayView controlsOverlayView;
    private SettingsOverlayView settingsOverlayView;

    private Trader currentTrader;

    private boolean paused = false;
    private boolean inventoryOpen = false;
    private boolean traderOpen = false;
    private boolean controlsOpen = false;
    private boolean settingsOpen = false;

    private String statusMessage = null;
    private long statusMessageUntil = 0;

    /**
     * Creates the gameplay view and initializes all visual and input components.
     *
     * @param model game model used as the source of game state
     * @param stage JavaFX stage where the game scene is displayed
     * @param gameSettings user-configurable game settings
     * @param main main player controlled by this client
     * @param unitManager manager used for unit-related calculations
     */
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
        return new Canvas(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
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

    private void createSettingsOverlayView() {
        settingsOverlayView = new SettingsOverlayView(
                stage,
                gameSettings::toggleInteractionHints,
                gameSettings::areInteractionHintsEnabled,
                this::backToPauseFromSettings
        );

        setupOverlay(settingsOverlayView);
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

        mouseController = new MouseController(model, main, this);

        scene.setOnMouseMoved(mouseController);
        scene.setOnMouseClicked(mouseController);
    }

    private void initTimer() {
        timer = new TimerController(model, this);
    }

    /**
     * Sets the main menu view used when returning from the game to menu.
     *
     * @param menuView main menu view
     */
    public void setMenuView(MenuView menuView) {
        this.menuView = menuView;
    }

    /**
     * Shows the game scene and starts the game loop timer.
     *
     * @param stage JavaFX stage where the game scene is displayed
     */
    public void show(Stage stage) {
        stage.setScene(scene);
        timer.start();
    }

    /**
     * Stops the game loop and returns to the main menu.
     */
    public void goToMenu() {
        timer.stop();
        menuView.show();
    }

    /**
     * Draws one frame of the game.
     * <p>
     * This method draws the room background, static objects, units, HUD,
     * interaction hints, temporary status messages and game over screen.
     *
     * @param now current animation timestamp
     */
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

            // DEBUG: object name and position.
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
        drawInteractionHintIfAvailable();
        drawStatusMessageIfActive();
        showGameOverIfPlayerIsDead();
        closeTraderIfPlayerIsTooFar();
    }

    private void drawInteractionHintIfAvailable() {
        if (!gameSettings.areInteractionHintsEnabled()) {
            return;
        }

        String interactionHint = model.getInteractionHint(main);

        if (interactionHint != null) {
            drawInteractionHint(interactionHint);
        }
    }

    private void drawStatusMessageIfActive() {
        if (statusMessage == null) {
            return;
        }

        if (System.currentTimeMillis() < statusMessageUntil) {
            drawInteractionHint(statusMessage);
        } else {
            statusMessage = null;
        }
    }

    private void showGameOverIfPlayerIsDead() {
        if (gameOverView.isVisible()) return;

        GameUnit[] players = model.getPlayers();
        boolean show = true;
        for (GameUnit player : players) {
            if (player.getHealth() > 0) {
                show = false;
                break;
            }
        }
        if (show) {
            showGameOver();
        }
    }

    private void closeTraderIfPlayerIsTooFar() {
        if (traderOpen && currentTrader != null && !currentTrader.canInteractWith(main)) {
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

    /**
     * Draws a unit image rotated around its center.
     *
     * @param image unit drawable data
     * @param offsetX horizontal room offset
     * @param offsetY vertical room offset
     */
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

    /**
     * Opens or closes the pause menu.
     * <p>
     * If controls or settings overlay is open, this method returns back to
     * the pause menu instead of immediately unpausing the game.
     */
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

    /**
     * Returns whether the game is paused.
     *
     * @return {@code true} if pause menu or another pause state is active
     */
    public boolean isPaused() {
        return paused;
    }

    /**
     * Shows the game over overlay and hides other overlays.
     */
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

    /**
     * Returns whether the inventory overlay is open.
     *
     * @return {@code true} if inventory overlay is open
     */
    public boolean isInventoryOpen() {
        return inventoryOpen;
    }

    /**
     * Opens or closes the inventory overlay.
     */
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

    /**
     * Closes the trader overlay.
     */
    public void toggleTrader() {
        traderOpen = false;
        traderView.setVisible(false);
        currentTrader = null;
        paused = false;
    }

    /**
     * Returns whether the trader overlay is open.
     *
     * @return {@code true} if trader overlay is open
     */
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

    /**
     * Opens the trader overlay if the main player is close enough to a trader.
     *
     * @return {@code true} if trader overlay was opened
     */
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

    /**
     * Opens the controls overlay.
     */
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

    /**
     * Returns whether the controls overlay is open.
     *
     * @return {@code true} if controls overlay is open
     */
    public boolean isControlsOpen() {
        return controlsOpen;
    }

    /**
     * Shows a temporary status message on the gameplay screen.
     *
     * @param message message text to show
     */
    public void showStatusMessage(String message) {
        statusMessage = message;
        statusMessageUntil = System.currentTimeMillis() + 2000;
    }

    /**
     * Uses an energy drink machine if the main player can interact with one.
     *
     * @return {@code true} if a nearby machine handled the interaction
     */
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

    /**
     * Returns whether the game model should be updated.
     *
     * @return {@code true} if no blocking overlay is open
     */
    public boolean shouldUpdateGame() {
        return !paused
                && !inventoryOpen
                && !traderOpen
                && !controlsOpen
                && !settingsOpen;
    }

    /**
     * Opens the settings overlay.
     */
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

    /**
     * Returns whether the settings overlay is open.
     *
     * @return {@code true} if settings overlay is open
     */
    public boolean isSettingsOpen() {
        return settingsOpen;
    }

    private void saveGame() {
        model.saveGame();
        showStatusMessage("Game saved");
    }

    /**
     * Returns the keyboard controller used by this game view.
     *
     * @return keyboard controller
     */
    public KbdController getKbdController() {
        return kbdController;
    }

    /**
     * Returns the mouse controller used by this game view.
     *
     * @return mouse controller
     */
    public MouseController getMouseController() {
        return mouseController;
    }
}
