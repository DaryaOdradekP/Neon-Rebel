package cz.cvut.fel.pjv.impl.unit.units;

public record ImgSrcData(double srcX, double srcY, double width, double height) {
    @Override
    public double srcX() {
        return srcX;
    }

    @Override
    public double srcY() {
        return srcY;
    }

    @Override
    public double width() {
        return width;
    }

    @Override
    public double height() {
        return height;
    }
}
