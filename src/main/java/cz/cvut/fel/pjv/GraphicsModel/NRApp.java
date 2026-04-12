package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.items.ItemType;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.DoubleHold;
import cz.cvut.fel.pjv.impl.unit.units.Detective;
import cz.cvut.fel.pjv.impl.unit.units.DrWilliams;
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

public class NRApp extends Application {

    private final double windowWidth = 1010;
    private final double windowHeight = 720;
    private final Map<ImgId, Image> images = new HashMap<>();

    Level level = new Level(ImgId.BGR, 0, 0);

    Detective detective = new Detective(ImgId.DETECTIVE, 128, 128, 1);
    DrWilliams drWilliams = new DrWilliams(ImgId.DETECTIVE, 300, 300, 2);

    Officer officer = new Officer(ImgId.DETECTIVE, 200, 200, 3);
    Officer officer2 = new Officer(ImgId.DETECTIVE, 500, 500, 4);

    GameUnit[] players = {detective, drWilliams};
    GameUnit[] enemies = {officer, officer2};

    private final Model model = new Model(level, players, enemies);

    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(windowWidth, windowHeight);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        for (GameUnit unit : enemies) {
            LevelUnitPositions.addUnit(unit);
            EnemyAI.addOfficer(unit);
        }

        detective.setDamageDealt(100);
        detective.setManaAccumulated(50);
        detective.setTotalGoldCollected(20);
        detective.setReach(15);
        detective.addItemToInventory(new Item(ItemType.NEON_EMITTER, 5));

        drWilliams.setDamageDealt(200);
        drWilliams.setManaAccumulated(80);
        drWilliams.setTotalGoldCollected(35);
        drWilliams.setReach(25);
        drWilliams.addItemToInventory(new Item(ItemType.DATA_PARASITE, 6));

        model.saveGame();

        detective.setDamageDealt(0);
        detective.setManaAccumulated(0);
        detective.setTotalGoldCollected(0);
        detective.setReach(1);
        detective.clearInventory();

        drWilliams.setDamageDealt(0);
        drWilliams.setManaAccumulated(0);
        drWilliams.setTotalGoldCollected(0);
        drWilliams.setReach(1);
        drWilliams.clearInventory();

        model.loadGame();

        System.out.println("Detective damage: " + detective.getDamageDealt());
        System.out.println("Detective mana: " + detective.getManaAccumulated());
        System.out.println("Detective gold: " + detective.getTotalGoldCollected());
        System.out.println("Detective reach: " + detective.getReach());
        System.out.println("Detective has NEON_EMITTER: " + detective.hasItem(ItemType.NEON_EMITTER));

        System.out.println("DrWilliams damage: " + drWilliams.getDamageDealt());
        System.out.println("DrWilliams mana: " + drWilliams.getManaAccumulated());
        System.out.println("DrWilliams gold: " + drWilliams.getTotalGoldCollected());
        System.out.println("DrWilliams reach: " + drWilliams.getReach());
        System.out.println("DrWilliams has DATA_PARASITE: " + drWilliams.hasItem(ItemType.DATA_PARASITE));

        setupDetective(detective);
        setupDrWilliams(drWilliams);

        for (GameUnit player : players) {
            EnemyAI.addPlayerControlledUnit(player);
            LevelUnitPositions.addUnit(player);
        }

        canvas.addEventHandler(MouseEvent.MOUSE_MOVED, mouseEvent -> {
            Cursor.setCursorY(mouseEvent.getY());
            Cursor.setCursorX(mouseEvent.getX());
        });

        canvas.setFocusTraversable(true);

        canvas.setOnKeyPressed(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent keyEvent) {
                if (keyEvent.getCode() == KeyCode.W) {
                    detective.vy = -5;
                } else if (keyEvent.getCode() == KeyCode.A) {
                    detective.vx = -5;
                } else if (keyEvent.getCode() == KeyCode.S) {
                    detective.vy = 5;
                } else if (keyEvent.getCode() == KeyCode.D) {
                    detective.vx = 5;
                }

                if (keyEvent.getCode() == KeyCode.SPACE) {
                    detective.onAttack();
                }

                if (keyEvent.getCode() == KeyCode.Q) {
                    detective.onSkill();
                }
            }
        });

        canvas.setOnKeyReleased(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent keyEvent) {
                if (keyEvent.getCode() == KeyCode.W) {
                    detective.vy = 0;
                } else if (keyEvent.getCode() == KeyCode.A) {
                    detective.vx = 0;
                } else if (keyEvent.getCode() == KeyCode.S) {
                    detective.vy = 0;
                } else if (keyEvent.getCode() == KeyCode.D) {
                    detective.vx = 0;
                }
            }
        });

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long l) {
                model.update();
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
        detective.setAttack(new Attack(detective, 10, 600, 10, 10));
        detective.setSkill(new DoubleHold(detective, 180, 600));
    }

    private void setupDrWilliams(DrWilliams drWilliams) {
        // TODO setup DrWilliams attack and skill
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
