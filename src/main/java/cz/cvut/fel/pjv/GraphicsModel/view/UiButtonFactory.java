package cz.cvut.fel.pjv.GraphicsModel.view;

import javafx.scene.control.Button;

/**
 * Factory class for creating styled JavaFX buttons used in the game UI.
 * <p>
 * This class centralizes button styling so menus and overlays use consistent
 * button sizes, colors and hover effects.
 */
public class UiButtonFactory {

    private UiButtonFactory() {
        // Utility class.
    }

    /**
     * Creates a standard blue-themed button.
     *
     * @param text text displayed on the button
     * @return styled blue button
     */
    public static Button createBlueButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(220);
        button.setPrefHeight(45);

        String normalStyle =
                "-fx-background-color: #111122;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 18px;" +
                        "-fx-border-color: #00f5ff;" +
                        "-fx-border-width: 2px;";

        String hoverStyle =
                "-fx-background-color: #00f5ff;" +
                        "-fx-text-fill: black;" +
                        "-fx-font-size: 18px;" +
                        "-fx-border-color: #00f5ff;" +
                        "-fx-border-width: 2px;";

        button.setStyle(normalStyle);
        button.setOnMouseEntered(event -> button.setStyle(hoverStyle));
        button.setOnMouseExited(event -> button.setStyle(normalStyle));

        return button;
    }

    /**
     * Creates a red-themed button, usually used for dangerous or final actions.
     *
     * @param text text displayed on the button
     * @return styled red button
     */
    public static Button createRedButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(220);
        button.setPrefHeight(45);

        String normalStyle =
                "-fx-background-color: #111122;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 18px;" +
                        "-fx-border-color: #ff2f2f;" +
                        "-fx-border-width: 2px;";

        String hoverStyle =
                "-fx-background-color: #ff2f2f;" +
                        "-fx-text-fill: black;" +
                        "-fx-font-size: 18px;" +
                        "-fx-border-color: #ff2f2f;" +
                        "-fx-border-width: 2px;";

        button.setStyle(normalStyle);
        button.setOnMouseEntered(event -> button.setStyle(hoverStyle));
        button.setOnMouseExited(event -> button.setStyle(normalStyle));

        return button;
    }

    /**
     * Creates a small blue-themed button.
     *
     * @param text text displayed on the button
     * @return styled small blue button
     */
    public static Button createSmallBlueButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(100);
        button.setPrefHeight(32);

        String normalStyle =
                "-fx-background-color: #111122;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-border-color: #00f5ff;" +
                        "-fx-border-width: 2px;";

        String hoverStyle =
                "-fx-background-color: #00f5ff;" +
                        "-fx-text-fill: black;" +
                        "-fx-font-size: 14px;" +
                        "-fx-border-color: #00f5ff;" +
                        "-fx-border-width: 2px;";

        button.setStyle(normalStyle);
        button.setOnMouseEntered(event -> button.setStyle(hoverStyle));
        button.setOnMouseExited(event -> button.setStyle(normalStyle));

        return button;
    }

    /**
     * Creates a wide blue-themed button.
     *
     * @param text text displayed on the button
     * @return styled wide blue button
     */
    public static Button createWideBlueButton(String text) {
        Button button = createBlueButton(text);
        button.setPrefWidth(320);
        return button;
    }
}
