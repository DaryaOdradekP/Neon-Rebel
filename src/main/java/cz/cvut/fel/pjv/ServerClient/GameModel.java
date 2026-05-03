package cz.cvut.fel.pjv.ServerClient;

import cz.cvut.fel.pjv.GraphicsModel.Drawable;
import cz.cvut.fel.pjv.GraphicsModel.UnitDrawable;

public interface GameModel {
    public void update();
    public void loadGame();
    public Drawable[] getDrawables();
    public UnitDrawable[] getUnitDrawables(long now);
    public void updateDeathVisuals(long now);
    public void updateDeathState();
}
