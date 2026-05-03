package cz.cvut.fel.pjv.ServerClient;

import javafx.stage.Stage;

public interface Viewer {
    public void render(long now);
    public void show(Stage stage);
}
