package cz.cvut.fel.pjv.impl.unit.units;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class SpriteSheet {
    private final Image sheet;
    private final int frameWidth;
    private final int frameHeight;
    private final int columns;

    public SpriteSheet(Image sheet, int frameWidth, int frameHeight) {
        this.sheet = sheet;
        this.frameWidth = frameWidth;
        this.frameHeight = frameHeight;
        this.columns = (int) (sheet.getWidth() / frameWidth);
    }

    public void drawFrame(GraphicsContext gc, int frameIndex, double dx, double dy) {
        int sx = (frameIndex % columns) * frameWidth;
        int sy = (frameIndex / columns) * frameHeight;

        gc.drawImage(sheet, sx, sy, frameWidth, frameHeight, dx, dy, frameWidth, frameHeight);
    }
}