package cz.cvut.fel.pjv.GraphicsModel.view;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MenuView {
    private final Stage stage;
    private final Scene scene;

    public MenuView(Stage stage, Runnable onStartGame) {
        this.stage = stage;

        Button startButton = new Button("Start Game");
        Button exitButton = new Button("Exit");

        startButton.setOnAction(event -> onStartGame.run());
        exitButton.setOnAction(event -> stage.close());

        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: black;");
        root.getChildren().addAll(startButton, exitButton);

        startButton.setPrefWidth(200);
        exitButton.setPrefWidth(200);

        scene = new Scene(root, 800, 600);
    }

    public void show() {
        stage.setScene(scene);
        stage.show();
    }
}
