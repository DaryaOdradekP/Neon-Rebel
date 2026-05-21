package cz.cvut.fel.pjv.GraphicsModel.view;

import cz.cvut.fel.pjv.GraphicsModel.GameSettings;
import cz.cvut.fel.pjv.GraphicsModel.Graphics.Drawable;
import cz.cvut.fel.pjv.GraphicsModel.Graphics.ImgId;
import cz.cvut.fel.pjv.GraphicsModel.Graphics.UnitDrawable;
import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import cz.cvut.fel.pjv.impl.utils.Constants;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * Handles all gameplay rendering operations.
 */
public class GameRenderer {
    private static final int HUD_X = 20;
    private static final int HP_BAR_Y = 25;
    private static final int HP_BAR_WIDTH = 150;
    private static final int HP_BAR_HEIGHT = 18;
    private static final int BK_BAR_Y = 60;
    private static final int BK_BAR_WIDTH = 150;
    private static final int BK_BAR_HEIGHT = 14;
    private static final int LINE_HEIGHT = 25;
    private static final int START_Y = 25;
    private static final int ABILITY_X = 800;
    private static final int SKILL_BAR_Y = 25;
    private static final int SKILL_BAR_WIDTH = 150;
    private static final int SKILL_BAR_HEIGHT = 18;
    private static final int ATTACK_BAR_Y = 60;
    private static final int ATTACK_BAR_WIDTH = 150;
    private static final int ATTACK_BAR_HEIGHT = 14;

    private static final int UNIT_HP_BAR_WIDTH = 50;
    private static final int UNIT_HP_BAR_HEIGHT = 6;
    private static final int HP_BAR_OFFSET = 50;

    private final GraphicsContext gc;
    private final ResourceManager resourceManager;
    private final Model model;
    private final GameUnit main;
    private final GameSettings gameSettings;
    private final UnitManager unitManager;

    private String statusMessage = null;
    private long statusMessageUntil = 0;

    public GameRenderer(GraphicsContext gc,
                        ResourceManager resourceManager,
                        Model model,
                        GameUnit main,
                        GameSettings gameSettings,
                        UnitManager unitManager) {
        this.gc = gc;
        this.resourceManager = resourceManager;
        this.model = model;
        this.main = main;
        this.gameSettings = gameSettings;
        this.unitManager = unitManager;
    }

    public void render(long now) {
        main.setDirection(unitManager.angleToCursor(main));

        gc.clearRect(0, 0, Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);

        double roomWidth = Constants.getRoomWidth();
        double roomHeight = Constants.getRoomHeight();
        double offsetX = (Constants.WINDOW_WIDTH - roomWidth) / 2;
        double offsetY = (Constants.WINDOW_HEIGHT - roomHeight) / 2;

        Image background = resourceManager.getImage(ImgId.BGR);
        if (background != null) {
            gc.drawImage(background, offsetX, offsetY, roomWidth, roomHeight);
        }

        for (Drawable d : model.getDrawables()) {
            Image image = resourceManager.getImage(d.imgId());
            if (image != null) {
                gc.drawImage(image, d.x() + offsetX, d.y() + offsetY, d.imgId().getWidth(), d.imgId().getHeight());
            }
        }

        for (UnitDrawable unitDrawable : model.getUnitDrawables(now)) {
            drawRotatedImage(unitDrawable, offsetX, offsetY);
        }

        drawHud();
        drawHP(offsetX, offsetY);
        drawInteractionHintIfAvailable();
        drawStatusMessageIfActive();
    }

    private void drawHud() {
        drawBar("HP", main.getHealth(), main.getMaxHealth(), HUD_X, HP_BAR_Y, HP_BAR_WIDTH, HP_BAR_HEIGHT, Color.DARKRED, Color.RED);
        drawBar("BK", main.getConcentrationPoints(), main.getMaxConcentrationPoints(), HUD_X, BK_BAR_Y, BK_BAR_WIDTH, BK_BAR_HEIGHT, Color.DARKBLUE, Color.BLUE);
        drawBar("Skill",  main.getSkill().getCDTImer(),  main.getSkill().getCD(), ABILITY_X, SKILL_BAR_Y, SKILL_BAR_WIDTH, SKILL_BAR_HEIGHT, Color.GRAY, Color.WHITESMOKE);
        drawBar("Attack", (int) main.getAttack().getCDTimer(),  main.getAttack().getCD(), ABILITY_X, ATTACK_BAR_Y, ATTACK_BAR_WIDTH, ATTACK_BAR_HEIGHT, Color.GRAY, Color.WHITESMOKE);


        gc.setFill(Color.GOLD);
        gc.fillText("Gold: " + main.getCoins(), HUD_X, START_Y + 3 * LINE_HEIGHT);
    }

    private void drawHP(double offsetX , double offsetY ) {
        GameUnit[] units = unitManager.get().toArray(new GameUnit[0]);
        int x, y;

        for (GameUnit unit : units) {
            if (unit == main) continue;
            x = (int) (unit.posX + unit.state.getSrcData().width() / 2 + offsetX);
            y = (int) (unit.posY + unit.state.getSrcData().height() / 2 + HP_BAR_OFFSET + offsetY);

            drawBar("HP", unit.getHealth(), unit.getMaxHealth(), x, y, UNIT_HP_BAR_WIDTH, UNIT_HP_BAR_HEIGHT, Color.DARKRED, Color.RED);
        }
    }

    private void drawBar(String label, int value, int maxValue, int x, int y, int width, int height, Color backgroundColor, Color fillColor) {
        double percent = maxValue <= 0 ? 0 : (double) value / maxValue;
        percent = Math.max(0, Math.min(1, percent));
        double currentWidth = width * percent;

        gc.setFill(Color.WHITE);
        gc.fillText(label, x, y - 5);
        gc.setFill(backgroundColor);
        gc.fillRect(x, y, width, height);
        gc.setFill(fillColor);
        gc.fillRect(x, y, currentWidth, height);
        gc.setStroke(Color.WHITE);
        gc.strokeRect(x, y, width, height);
        gc.setFill(Color.WHITE);
        gc.fillText(value + "/" + maxValue, x + width + 10, y + height - 4);
    }

    private void drawInteractionHintIfAvailable() {
        if (!gameSettings.areInteractionHintsEnabled()) return;
        String interactionHint = model.getInteractionHint(main);
        if (interactionHint != null) drawInteractionHint(interactionHint);
    }

    private void drawStatusMessageIfActive() {
        if (statusMessage == null) return;
        if (System.currentTimeMillis() < statusMessageUntil) {
            drawInteractionHint(statusMessage);
        } else {
            statusMessage = null;
        }
    }

    private void drawInteractionHint(String text) {
        double width = 280;
        double height = 35;
        double x = Constants.WINDOW_WIDTH / 2.0 - width / 2.0;
        double y = Constants.WINDOW_HEIGHT - 80;

        gc.setFill(Color.rgb(0, 0, 0, 0.7));
        gc.fillRect(x, y, width, height);
        gc.setStroke(Color.WHITE);
        gc.strokeRect(x, y, width, height);
        gc.setFill(Color.WHITE);
        gc.fillText(text, x + 25, y + 22);
    }

    public void drawRotatedImage(UnitDrawable image, double offsetX, double offsetY) {
        gc.save();
        double pivotX = image.x() + offsetX + image.width() / 2;
        double pivotY = image.y() + offsetY + image.height() / 2;
        gc.translate(pivotX, pivotY);
        gc.rotate(image.rotation() - 90);
        Image unitImage = resourceManager.getImage(image.imgId());
        if (unitImage != null) {
            gc.drawImage(unitImage, image.srcX(), image.srcY(), image.width(), image.height(), -image.width() / 2, -image.height() / 2, image.width(), image.height());
        }
        gc.restore();
    }

    public void showStatusMessage(String message) {
        statusMessage = message;
        statusMessageUntil = System.currentTimeMillis() + 2000;
    }
}
