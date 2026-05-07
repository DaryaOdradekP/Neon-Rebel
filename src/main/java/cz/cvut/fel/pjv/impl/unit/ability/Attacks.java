package cz.cvut.fel.pjv.impl.unit.ability;

public enum Attacks {
    PUNCTURE(5, 500, 50, 180, 0, 0),
    PISTOL_SHOT(5, 5, 5, 180, 0, 0),
    CHAIN_LIGHTNING(5, 5, 5, 180, 3, 0),
    FIRE_BALL(5, 5, 5, 180, 3, 5),
    SEC_ATTACK(5, 111, 5, 180, 0, 0),
    OFFICER_SHOT(2, 150, 5, 240, 0, 0),
    BOSS_LASER(10, 300, 50, 240, 0,0)
    ;

    private final int damage, reach, width, cd, option1, option2;

    Attacks(int damage, int reach, int width, int cd, int option, int option2) {
        this.damage = damage;
        this.reach = reach;
        this.width = width;
        this.cd = cd;
        this.option1 = option;
        this.option2 = option2;
    }

    public int getDamage() {
        return damage;
    }

    public int getReach() {
        return reach;
    }

    public int getWidth() {
        return width;
    }

    public int getCd() {
        return cd;
    }

    public int getOption1() {
        return option1;
    }

    public int getOption2() {
        return option2;
    }
}
