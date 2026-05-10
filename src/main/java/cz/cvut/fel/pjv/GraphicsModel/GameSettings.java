package cz.cvut.fel.pjv.GraphicsModel;

public class GameSettings {
    private boolean interactionHintsEnabled = true;

    public boolean areInteractionHintsEnabled() {
        return interactionHintsEnabled;
    }

    public void toggleInteractionHints() {
        interactionHintsEnabled = !interactionHintsEnabled;
    }
}
