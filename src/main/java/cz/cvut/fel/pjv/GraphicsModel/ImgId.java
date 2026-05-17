package cz.cvut.fel.pjv.GraphicsModel;

public enum ImgId {
    BGR("BGR.png"),

    DETECTIVE("Units/Detective_Pistol.png"),
    DR_WILLIAMS("Units/DrWilliams.png"),
    SECURITY("Units/Security.png"),
    OFFICER("Units/Officer.png"),
    ELDERLY("Units/Elder.png"),
    BOSS("Units/BOss.png"),

    DOOR("Door.png"),
    TRADER("Trader.png"),
    ENERGY_DRINK_MACHINE("edm.png"),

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
    private double width, height;

    ImgId(String imageName) {
        this.imageName = imageName;
    }

    public String getImageName() {
        return imageName;
    }

    public double getWidth() {
        return width;
    }
    public double getHeight() {
        return height;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public void setHeight(double height) {
        this.height = height;
    }
}


