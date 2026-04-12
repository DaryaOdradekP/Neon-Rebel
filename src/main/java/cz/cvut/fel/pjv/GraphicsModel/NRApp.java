package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.DoubleHold;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;
import javafx.animation.AnimationTimer;
//import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import cz.cvut.fel.pjv.impl.LevelObject.Level;
import java.util.HashMap;
import java.util.Map;

//public class NRApp extends Application {

    // OLD VERSION, DOESNT WORK

//    private final double windowWidth = 1010;
//    private final double windowHeight = 720;
//    private final Map<ImgId, Image> images = new HashMap<>();
//
//    Level level = new Level(ImgId.BGR, 0, 0);
//
//    GameUnit detective = new GameUnit(ImgId.DETECTIVE, 128, 128, 1);
//    GameUnit drWilliams = new GameUnit(ImgId.DETECTIVE, 300, 300, 2);
//
//    GameUnit officer = new GameUnit(ImgId.DETECTIVE, 200, 200, 3);
//    GameUnit officer2 = new GameUnit(ImgId.DETECTIVE, 500, 500, 4);
//
//    GameUnit[] players = {detective, drWilliams};
//    GameUnit[] enemies = {officer, officer2};
//
//    private final Model model = new Model(level, players, enemies);
//
//    @Override
//    public void start(Stage stage) {
//        Canvas canvas = new Canvas(windowWidth, windowHeight);
//        GraphicsContext gc = canvas.getGraphicsContext2D();
//
//        for (GameUnit unit : enemies) {
//            LevelUnitPositions.addUnit(unit);
//            EnemyAI.addOfficer(unit);
//        }
//
//        setupDetective(detective);
//        setupDrWilliams(drWilliams);
//
//        for (GameUnit player : players) {
//            EnemyAI.addPlayerControlledUnit(player);
//            LevelUnitPositions.addUnit(player);
//        }
//
//        canvas.addEventHandler(MouseEvent.MOUSE_MOVED, mouseEvent -> {
//            Cursor.setCursorY(mouseEvent.getY());
//            Cursor.setCursorX(mouseEvent.getX());
//        });
//
//        canvas.setFocusTraversable(true);
//
//        canvas.setOnKeyPressed(new EventHandler<KeyEvent>() {
//            @Override
//            public void handle(KeyEvent keyEvent) {
//                if (keyEvent.getCode() == KeyCode.W) {
//                    detective.vy = -5;
//                } else if (keyEvent.getCode() == KeyCode.A) {
//                    detective.vx = -5;
//                } else if (keyEvent.getCode() == KeyCode.S) {
//                    detective.vy = 5;
//                } else if (keyEvent.getCode() == KeyCode.D) {
//                    detective.vx = 5;
//                }
//
//                if (keyEvent.getCode() == KeyCode.SPACE) {
//                    detective.onAttack();
//                }
//
//                if (keyEvent.getCode() == KeyCode.Q) {
//                    detective.onSkill();
//                }
//            }
//        });
//
//        canvas.setOnKeyReleased(new EventHandler<KeyEvent>() {
//            @Override
//            public void handle(KeyEvent keyEvent) {
//                if (keyEvent.getCode() == KeyCode.W) {
//                    detective.vy = 0;
//                } else if (keyEvent.getCode() == KeyCode.A) {
//                    detective.vx = 0;
//                } else if (keyEvent.getCode() == KeyCode.S) {
//                    detective.vy = 0;
//                } else if (keyEvent.getCode() == KeyCode.D) {
//                    detective.vx = 0;
//                }
//            }
//        });
//
//        AnimationTimer timer = new AnimationTimer() {
//            @Override
//            public void handle(long l) {
//                model.update();
//                render(gc);
//            }
//        };
//
//        loadImages();
//        timer.start();
//
//        Pane pane = new Pane(canvas);
//        Scene scene = new Scene(pane, windowWidth, windowHeight);
//        stage.setTitle("Neon Rebel");
//        stage.setScene(scene);
//        stage.show();
//    }
//
//    private void render(GraphicsContext gc) {
//        gc.clearRect(0, 0, windowWidth, windowHeight);
//        for (Drawable d : model.getDrawables()) {
//            gc.drawImage(images.get(d.imgId()), d.x(), d.y());
//        }
//    }
//
//    private void setupDetective(Detective detective) {
//        detective.setAttack(new Attack(detective, 10, 600, 10, 10));
//        detective.setSkill(new DoubleHold(detective, 180, 600));
//    }
//
//    private void setupDrWilliams(DrWilliams drWilliams) {
//        // TODO setup DrWilliams attack and skill
//    }
//
//    private void loadImages() {
//        for (ImgId imgId : ImgId.values()) {
//            Image image = new Image(imgId.getImageName());
//            images.put(imgId, image);
//            imgId.setWidth(image.getWidth());
//            imgId.setHeight(image.getHeight());
//        }
//    }
//}
