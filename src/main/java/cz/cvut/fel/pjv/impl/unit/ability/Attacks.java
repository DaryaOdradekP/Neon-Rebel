package cz.cvut.fel.pjv.impl.unit.ability;

/**
 * Defines predefined attack configurations used by players and enemies.
 * <p>
 * Each attack stores base damage, attack width, cooldown and two optional
 * parameters used by special attack implementations.
 */
public enum Attacks {
    PUNCTURE(10, 50, 180, 0, 0),
    PISTOL_SHOT(12, 5, 180, 0, 0),
    CHAIN_LIGHTNING(9, 5, 180, 3, 0),
    FIRE_BALL(12, 5, 180, 3, 5),
    SEC_ATTACK(10, 5, 180, 0, 0),
    OFFICER_SHOT(10, 5, 240, 0, 0),
    CHIEF_PUNCH(5, 10, 60, 0, 0),
    BOSS_LASER(20, 50, 240, 0, 0);

    private final int damage;
    private final int width;
    private final int cd;
    private final int option1;
    private final int option2;

    /**
     * Creates an attack configuration.
     *
     * @param damage base attack damage
     * @param width attack width
     * @param cd attack cooldown
     * @param option1 first optional parameter for special attacks
     * @param option2 second optional parameter for special attacks
     */
    Attacks(int damage, int width, int cd, int option1, int option2) {
        this.damage = damage;
        this.width = width;
        this.cd = cd;
        this.option1 = option1;
        this.option2 = option2;
    }

    /**
     * Returns base attack damage.
     *
     * @return attack damage
     */
    public int getDamage() {
        return damage;
    }

    /**
     * Returns attack width.
     *
     * @return attack width
     */
    public int getWidth() {
        return width;
    }

    /**
     * Returns attack cooldown.
     *
     * @return attack cooldown
     */
    public int getCd() {
        return cd;
    }

    /**
     * Returns the first optional parameter.
     *
     * @return first optional parameter
     */
    public int getOption1() {
        return option1;
    }

    /**
     * Returns the second optional parameter.
     *
     * @return second optional parameter
     */
    public int getOption2() {
        return option2;
    }
}
