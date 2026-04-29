package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.impl.unit.units.ImgSrcData;

public record UnitDrawable(ImgId imgId, double x, double y, double rotation, ImgSrcData srcData)  {
    @Override
    public ImgId imgId() {
        return imgId;
    }

    @Override
    public double x() {
        return x;
    }

    @Override
    public double y() {
        return y;
    }

    public double rotation() {return rotation;}


    public double srcX() {
        return srcData.srcX();
    }


    public double srcY() {
        return srcData.srcY();
    }


    public double width() {
        return srcData.width();
    }


    public double height() {
        return srcData.height();
    }
}
