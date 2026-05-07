package cz.cvut.fel.pjv.GraphicsModel;

public enum ImgId {
    BGR("BGR.png"),
    DETECTIVE("Units/Detective_Pistol.png"),
    SECURITY("Units/Security.png"),
    OFFICER("Units/Officer.png"),
    ELDERLY("Units/Elder.png"),
    BOSS("Units/BOss.png"),
    DOOR("Door.png"),
    TRADER("trader.png"),
    ENERGY_DRINK_MACHINE("edm.png");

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


