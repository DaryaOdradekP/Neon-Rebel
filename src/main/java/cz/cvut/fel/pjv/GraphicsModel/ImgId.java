package cz.cvut.fel.pjv.GraphicsModel;

public enum ImgId {
    BGR("BGR.png"),
    DETECTIVE("projpjv_MOVE.png"),
    DOOR("images/Door.png"),
    TRADER("images/trader.png"),
    ENERGY_DRINK_MACHINE("images/edm.png");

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


