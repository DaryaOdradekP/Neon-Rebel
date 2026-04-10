package cz.cvut.fel.pjv.ConsoleModel;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.GraphicsModel.Level;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.UnitHitBox;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;

import java.util.Scanner;

public class Model {
    private final Level[] levels;
    private int CurrentLevelId = 0;
    private int CurrentRoomId = 0;

    public Model(Level[] levels) {
        this.levels = levels;
    }
}
