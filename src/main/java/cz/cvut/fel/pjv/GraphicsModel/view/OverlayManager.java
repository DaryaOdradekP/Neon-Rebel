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
 * This includes menus like Pause, Game Over, Game Won, Inventory,
 * Trader, Controls, and Settings. It coordinates which overlay is currently
 * active and manages the application's paused state.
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

    /**
     * Interface for handling high-level application events triggered from within the overlays.
     */
    public interface Callbacks {
        /** Transitions the application back to the main menu. */
        void goToMenu();

        /** Triggers a game save operation. */
        void saveGame();

        /** Toggles the game's active/paused state. */
        void onTogglePause();
    }

    /**
     * Constructs a new {@code OverlayManager} and initializes all UI overlays.
     *
     * @param root            The root JavaFX {@link Pane} where all overlays will be attached.
     * @param resourceManager The {@link ResourceManager} for loading UI assets.
     * @param gameSettings    The current {@link GameSettings} for toggling preferences.
     * @param model           The game {@link Model} containing the game state.
     * @param main            The main {@link GameUnit} representing the player.
     * @param callbacks       The {@link Callbacks} implementation for handling external UI actions.
     */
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

    /**
     * Initializes all individual overlay views and registers their respective callback actions.
     *
     * @param callbacks The application-level callbacks to bind to overlay buttons.
     */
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

    /**
     * Configures default dimensions and visibility for a newly created overlay pane,
     * then attaches it to the root pane.
     *
     * @param pane The overlay {@link Pane} to set up.
     */
    private void setupOverlay(Pane pane) {
        pane.setPrefSize(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        pane.setVisible(false);
        root.getChildren().add(pane);
    }

    /**
     * Toggles the main pause menu.
     * If navigating back from a sub-menu (Controls or Settings), it closes the sub-menu
     * and returns to the main pause screen instead of unpausing the game.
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
     * Checks if the game is currently paused.
     *
     * @return {@code true} if the game is paused, {@code false} otherwise.
     */
    public boolean isPaused() { return paused; }

    /**
     * Displays the Game Over screen, updating it with the player's final stats,
     * and hides all other overlays.
     */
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

    /**
     * Displays the Game Won (Victory) screen, updating it with the player's final stats,
     * and hides all other overlays.
     */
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

    /**
     * Checks if the inventory overlay is currently open.
     *
     * @return {@code true} if the inventory is visible, {@code false} otherwise.
     */
    public boolean isInventoryOpen() { return inventoryOpen; }

    /**
     * Toggles the inventory overlay.
     * Will not open if another menu (like trader or pause) is already active.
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
     * Closes the trader UI and resumes the game.
     */
    public void toggleTrader() {
        traderOpen = false;
        traderView.setVisible(false);
        currentTrader = null;
        paused = false;
    }

    /**
     * Checks if the trader UI is currently open.
     *
     * @return {@code true} if the trader window is open, {@code false} otherwise.
     */
    public boolean isTraderOpen() { return traderOpen; }

    /**
     * Attempts to buy an item from the currently active trader.
     * Updates the UI with a status message depending on the result of the transaction.
     *
     * @param index The index of the item in the trader's inventory to purchase.
     */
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

    /**
     * Attempts to open the trader UI if the player is near an available trader interactable.
     *
     * @return {@code true} if a trader was successfully opened, {@code false} otherwise.
     */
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

    /**
     * Opens the controls overview menu, hiding the standard pause menu.
     */
    public void openControlsOverlay() {
        controlsOpen = true;
        controlsOverlayView.setVisible(true);
        pauseView.setVisible(false);
        paused = true;
    }

    /**
     * Returns from the controls overview menu back to the standard pause menu.
     */
    private void backToPauseFromControls() {
        controlsOpen = false;
        controlsOverlayView.setVisible(false);
        pauseView.setVisible(true);
        paused = true;
    }

    /**
     * Checks if the controls menu is currently open.
     *
     * @return {@code true} if the controls menu is visible, {@code false} otherwise.
     */
    public boolean isControlsOpen() { return controlsOpen; }

    /**
     * Opens the game settings menu, hiding the standard pause menu.
     */
    public void openSettingsOverlay() {
        settingsOpen = true;
        settingsOverlayView.setVisible(true);
        pauseView.setVisible(false);
        paused = true;
    }

    /**
     * Returns from the game settings menu back to the standard pause menu.
     */
    private void backToPauseFromSettings() {
        settingsOpen = false;
        settingsOverlayView.setVisible(false);
        pauseView.setVisible(true);
        paused = true;
    }

    /**
     * Checks if the settings menu is currently open.
     *
     * @return {@code true} if the settings menu is visible, {@code false} otherwise.
     */
    public boolean isSettingsOpen() { return settingsOpen; }

    /**
     * Determines whether the main game loop should continue updating game logic.
     *
     * @return {@code true} if no overlays are active that require pausing the game, {@code false} otherwise.
     */
    public boolean shouldUpdateGame() {
        return !paused && !inventoryOpen && !traderOpen && !controlsOpen && !settingsOpen;
    }

    /**
     * Verifies the health status of all player units. If all players have 0 or less health,
     * triggers the Game Over overlay.
     */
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