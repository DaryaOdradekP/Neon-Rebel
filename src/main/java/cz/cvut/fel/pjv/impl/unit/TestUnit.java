package cz.cvut.fel.pjv.impl.unit;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;

public class TestUnit extends GameUnit {

    public TestUnit(ImgId imgId, boolean ally, int health, int maxHealth,
                    int concentrationPoints, int speed, int reach,
                    UnitHitBox hitBox, int id) {
        super(imgId, ally, health, maxHealth, concentrationPoints, speed, reach, hitBox, id);
    }

    @Override
    public void onAttack() {
        // test implementation
    }

    @Override
    public void onSkill() {
        // test implementation
    }

    @Override
    public void onHit() {
        // test implementation
    }

    @Override
    public void update() {
        // test implementation
    }
}