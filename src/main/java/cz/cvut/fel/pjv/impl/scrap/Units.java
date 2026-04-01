package cz.cvut.fel.pjv.impl.scrap;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.unit.UnitHitBox;

public enum Units {
    DETECTIVE(ImgId.DETECTIVE, true, 10, 10, 10, 10, new UnitHitBox(30, 64, 64));

    Units(ImgId imgId, boolean b, int i, int i1, int i2, int i3, UnitHitBox unitHitBox) {
    }
}
