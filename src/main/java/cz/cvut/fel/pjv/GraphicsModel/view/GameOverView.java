package cz.cvut.fel.pjv.GraphicsModel.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Overlay view shown when the main player dies.
 * <p>
 * This view displays the game over message, final player statistics
 * and buttons for returning to the main menu or exiting the application.
 */
public class GameOverView extends VBox {

    private final Label statsLabel;

    /**
     * Creates the game over overlay.
     *
     * @param onMainMenu action used to return to the main menu
     * @param onExit action used to exit the application
     */
    public GameOverView(Runnable onMainMenu, Runnable onExit) {
        setSpacing(20);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: rgba(0, 0, 0, 0.85);");

        Label title = new Label("GAME OVER");
        title.setStyle(
                "-fx-text-fill: #ff2f2f;" +
                        "-fx-font-size: 48px;" +
                        "-fx-font-weight: bold;"
        );

        Label subtitle = new Label("You died");
        subtitle.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 20px;"
        );

        statsLabel = new Label();
        statsLabel.setStyle(
                "-fx-text-fill: #ffd700;" +
                        "-fx-font-size: 18px;" +
                        "-fx-line-spacing: 6px;"
        );

        Button menuButton = UiButtonFactory.createRedButton("Main Menu");
        Button exitButton = UiButtonFactory.createRedButton("Exit");

        menuButton.setOnAction(event -> onMainMenu.run());
        exitButton.setOnAction(event -> onExit.run());

        getChildren().addAll(title, subtitle, statsLabel, menuButton, exitButton);
    }

    /**
     * Updates final statistics shown on the game over screen.
     *
     * @param gold amount of gold collected or currently owned by the player
     * @param itemsCount number of items in the player's inventory
     */
    public void updateStats(int gold, int itemsCount) {
        statsLabel.setText(
                "Gold: " + gold + "\n" +
                        "Items: " + itemsCount
        );
    }
}
