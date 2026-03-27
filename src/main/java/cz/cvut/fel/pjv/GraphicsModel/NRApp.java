package cz.cvut.fel.pjv.GraphicsModel;


import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;

public class NRApp extends Application{
    private final double windowWidth = 1010;
    private final double windowHeight = 720;
    private final Map<ImgId, Image> images = new HashMap<ImgId, Image>();
    Bgr bgr = new Bgr(ImgId.BGR, 0, 0);
    Detective detective = new Detective(ImgId.DETECTIVE, 128, 128);
    private final Model model = new Model(bgr, detective);

    @Override
    public void start(Stage stage) throws Exception {
        Canvas canvas = new Canvas(windowWidth, windowHeight);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        canvas.setFocusTraversable(true);
        canvas.setOnKeyPressed(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent keyEvent) {
                if(keyEvent.getCode() == KeyCode.W) {
                    detective.vy = -5;
                }
                else if(keyEvent.getCode() == KeyCode.A) {
                    detective.vx = -5;
                }
                else if(keyEvent.getCode() == KeyCode.S) {
                    detective.vy = 5;
                }
                else if(keyEvent.getCode() == KeyCode.D) {
                    detective.vx = 5;
                }
            }
        });

        canvas.setOnKeyReleased(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent keyEvent) {
                if(keyEvent.getCode() == KeyCode.W) {
                    detective.vy = 0;
                }
                else if(keyEvent.getCode() == KeyCode.A) {
                    detective.vx = 0;
                }
                else if(keyEvent.getCode() == KeyCode.S) {
                    detective.vy = 0;
                }
                else if(keyEvent.getCode() == KeyCode.D) {
                    detective.vx = 0;
                }

            }
        });

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long l) {
                // Model - update
                model.update();
                // View - draw
                render(gc);
            }
        };

        loadImages();
        timer.start();

        Pane pane = new Pane(canvas);
        Scene scene = new Scene(pane, windowWidth, windowHeight);
        stage.setTitle("Neon Rebel");
        stage.setScene(scene);
        stage.show();
    }

    private void render(GraphicsContext gc) {
        gc.clearRect(0, 0, windowWidth, windowHeight);
        for (Drawable d : model.getDrawables()) {
            gc.drawImage(images.get(d.imgId()), d.x(), d.y());
        }
    }

    private void loadImages() {
        for (ImgId imgId : ImgId.values()) {
            Image image = new Image(imgId.getImageName());
            images.put(imgId, image);
            imgId.setWidth(image.getWidth());
            imgId.setHeight(image.getHeight());
        }
    }
}
