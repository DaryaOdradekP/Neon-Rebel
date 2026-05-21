package cz.cvut.fel.pjv.GraphicsModel.view;

import cz.cvut.fel.pjv.GraphicsModel.GameSettings;
import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.impl.Interactables.InteractionResult;
import cz.cvut.fel.pjv.impl.Interactables.Trader;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.utils.Constants;
import javafx.scene.layout.Pane;

/**
 * Manages all gameplay overlays and their visibility states.
 */
public class OverlayManager {
    private final Pane root;
    private final ResourceManager resourceManager;
    private final GameSettings gameSettings;
    private final Model model;
    private final GameUnit main;

    private PauseView pauseView;
    private GameOverView gameOverView;
    private GameWonView gameWonView;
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

    public interface Callbacks {
        void goToMenu();
        void saveGame();
        void onTogglePause();
    }

    public OverlayManager(Pane root,
                          ResourceManager resourceManager,
                          GameSettings gameSettings,
                          Model model,
                          GameUnit main,
                          Callbacks callbacks) {
        this.root = root;
        this.resourceManager = resourceManager;
        this.gameSettings = gameSettings;
        this.model = model;
        this.main = main;

        createOverlays(callbacks);
    }

    private void createOverlays(Callbacks callbacks) {
        pauseView = new PauseView(
                this::togglePause,
                callbacks::saveGame,
                this::openControlsOverlay,
                this::openSettingsOverlay,
                callbacks::goToMenu,
                () -> System.exit(0)
        );
        setupOverlay(pauseView);

        gameOverView = new GameOverView(
                callbacks::goToMenu,
                () -> System.exit(0)
        );

        gameWonView = new GameWonView(
                callbacks::goToMenu,
                () -> System.exit(0)
        );

        setupOverlay(gameOverView);
        setupOverlay(gameWonView);

        inventoryView = new InventoryView(resourceManager.getImages());
        setupOverlay(inventoryView);

        traderView = new TraderView(this::toggleTrader, resourceManager.getImages(), this::buyTraderItem);
        setupOverlay(traderView);

        controlsOverlayView = new ControlsOverlayView(this::backToPauseFromControls);
        setupOverlay(controlsOverlayView);

        settingsOverlayView = new SettingsOverlayView(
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

    public boolean isPaused() { return paused; }

    public void showGameOver() {
        gameOverView.updateStats(main.getCoins(), main.getInventory().getItems().size());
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

    public void showGameWon() {
        gameWonView.updateStats(main.getCoins(), main.getInventory().getItems().size());
        gameWonView.setVisible(true);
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

    public boolean isInventoryOpen() { return inventoryOpen; }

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

    public boolean isTraderOpen() { return traderOpen; }

    private void buyTraderItem(int index) {
        if (currentTrader == null) {
            traderView.showMessage("No trader selected");
            return;
        }
        InteractionResult result = currentTrader.buyItem(main, index);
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
        if (currentTrader == null) return false;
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

    public boolean isControlsOpen() { return controlsOpen; }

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

    public boolean isSettingsOpen() { return settingsOpen; }

    public boolean shouldUpdateGame() {
        return !paused && !inventoryOpen && !traderOpen && !controlsOpen && !settingsOpen;
    }

    public void checkPlayerDeath() {
        if (gameOverView.isVisible()) return;
        GameUnit[] players = model.getPlayers();
        boolean allDead = true;
        for (GameUnit player : players) {
            if (player.getHealth() > 0) {
                allDead = false;
                break;
            }
        }
        if (allDead) showGameOver();
    }
}
