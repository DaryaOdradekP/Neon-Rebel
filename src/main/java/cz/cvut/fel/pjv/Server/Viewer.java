package cz.cvut.fel.pjv.Server;

import javafx.stage.Stage;

public interface Viewer {
    public void render(long now);
    public void show(Stage stage);
}
