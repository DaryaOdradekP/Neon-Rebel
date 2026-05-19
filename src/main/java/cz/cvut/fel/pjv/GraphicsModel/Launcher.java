package cz.cvut.fel.pjv.GraphicsModel;

import javafx.application.Application;

/**
 * Entry point used to launch the JavaFX application.
 * <p>
 * This class delegates application startup to {@link NRApp}.
 */
public class Launcher {

    /**
     * Starts the JavaFX application.
     *
     * @param args command-line arguments passed to the application
     */
    static void main(String[] args) {
        Application.launch(NRApp.class, args);
    }
}
