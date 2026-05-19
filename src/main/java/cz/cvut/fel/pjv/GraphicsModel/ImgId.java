package cz.cvut.fel.pjv.GraphicsModel;

/**
 * Identifiers of images used by the game renderer.
 * <p>
 * Each enum value stores the resource path of an image. Image dimensions are
 * filled after loading and then used by drawable game objects.
 */
public enum ImgId {
    BGR("BGR.png"),

    DETECTIVE("Units/Detective_Pistol.png"),
    DR_WILLIAMS("Units/DrWilliams.png"),
    SECURITY("Units/Security.png"),
    OFFICER("Units/Officer.png"),
    CHIEF("Units/Chief.png"),
    ELDERLY("Units/Elder.png"),
    BOSS("Units/BOss.png"),

    DOOR("Door.png"),
    TRADER("Trader.png"),
    ENERGY_DRINK_MACHINE("edm.png"),
    CHEST_CLOSE("Interactables/Chest.png"),
    CHEST_OPEN("Interactables/ChestOpen.png"),

    NEON_EMITTER("images/neon_emiter.png"),
    OVERCLOCK_CHIP("images/overlock_chip.png"),
    ENERGY_CONDENSER("images/energy_condencer.png"),
    DATA_PARASITE("images/data_parasite.png"),
    RESONANCE_CRYSTAL("images/resonance_crystal.png"),
    FRAGMENTATION_CORE("images/fragmentation_core.png"),
    AUTO_DEFIBRILLATOR("images/auto_defibrillator.png"),
    NEON_CHAOS("images/neon_chaos.png"),
    QUANTUM_OVERLOAD("images/quantum_overload.png"),
    SECRET_KEY("images/secret_key.png");

    private final String imageName;
    private double width;
    private double height;

    /**
     * Creates an image identifier.
     *
     * @param imageName resource path of the image
     */
    ImgId(String imageName) {
        this.imageName = imageName;
    }

    /**
     * Returns the image resource path.
     *
     * @return image resource path
     */
    public String getImageName() {
        return imageName;
    }

    /**
     * Returns loaded image width.
     *
     * @return image width
     */
    public double getWidth() {
        return width;
    }

    /**
     * Returns loaded image height.
     *
     * @return image height
     */
    public double getHeight() {
        return height;
    }

    /**
     * Stores loaded image width.
     *
     * @param width image width
     */
    public void setWidth(double width) {
        this.width = width;
    }

    /**
     * Stores loaded image height.
     *
     * @param height image height
     */
    public void setHeight(double height) {
        this.height = height;
    }
}
