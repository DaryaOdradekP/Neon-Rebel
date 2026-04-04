package cz.cvut.fel.pjv.GraphicsModel;


import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.ChainLighting;
import cz.cvut.fel.pjv.impl.unit.ability.FireBall;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.DoubleHold;
import cz.cvut.fel.pjv.impl.unit.units.Detective;
import cz.cvut.fel.pjv.impl.unit.units.Officer;
import cz.cvut.fel.pjv.impl.unit.utils.EnemyAI;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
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

import java.util.HashMap;
import java.util.Map;

public class NRApp extends Application{
    private final double windowWidth = 1010;
    private final double windowHeight = 720;
    private final Map<ImgId, Image> images = new HashMap<ImgId, Image>();
    Level level = new Level(ImgId.BGR, 0, 0);
    Detective detective = new Detective(ImgId.DETECTIVE, 128, 128, 1);

    Officer officer = new Officer(ImgId.DETECTIVE, 200, 200, 2);
    Officer officer2 = new Officer(ImgId.DETECTIVE, 500, 500, 2);

    GameUnit[] enemies = {officer, officer2};

    private final Model model = new Model(level, detective, enemies);

    @Override
    public void start(Stage stage) throws Exception {
        Canvas canvas = new Canvas(windowWidth, windowHeight);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        for (GameUnit unit : enemies) {
            LevelUnitPositions.addUnit(unit);
            EnemyAI.addOfficer(unit);
        }
        setupDetective(detective);
        EnemyAI.addPlayerControlledUnit(detective);
        LevelUnitPositions.addUnit(detective);

        canvas.addEventHandler(MouseEvent.MOUSE_MOVED, mouseEvent -> {
            Cursor.setCursorY(mouseEvent.getY());
            Cursor.setCursorX(mouseEvent.getX());
        });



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

                if (keyEvent.getCode() == KeyCode.SPACE) {
                    detective.onAttack();
                }

                if (keyEvent.getCode() == KeyCode.Q) {
                    detective.onSkill();
                }

                if (keyEvent.getCode() == KeyCode.E) {
                    officer.setPosX(300);
                    officer.setPosY(300);
                    officer2.setPosX(450);
                    officer2.setPosY(450);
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
//                System.out.println("Cursor at: " + Cursor.getCursorX() + " " + Cursor.getCursorY() );
//                detective.setPosY(Cursor.getCursorY() - detective.imgId.getHeight()/2);
//                detective.setPosX(Cursor.getCursorX() - detective.imgId.getWidth()/2);

//                System.out.println("Cursor angle is" + LevelUnitPositions.angleToCursor(detective));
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

    private void setupDetective(Detective detective) {
        detective.setAttack(new Attack(detective,10, 600, 10, 10));
//        detective.setSkill(new Dash(detective, 200, 50));
        detective.setSkill(new DoubleHold(detective, 180, 600));
//        detective.setAttack(new FireBall(detective, 5, 500, 50, 60, 300, 0));
//        detective.setAttack(new ChainLighting(detective, 5, 10, 1, 2 , 180));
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
