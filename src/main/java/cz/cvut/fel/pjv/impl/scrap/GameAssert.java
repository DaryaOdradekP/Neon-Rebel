package cz.cvut.fel.pjv.impl.scrap;

public abstract class GameAssert {
    private final int height, width;
    private int posX, posY;
    private String imgName;

    public GameAssert(String imgName, int width, int height) {
        this.imgName = imgName;
        this.width = width;
        this.height = height;
    }

    public boolean draw() {return false;};

}
