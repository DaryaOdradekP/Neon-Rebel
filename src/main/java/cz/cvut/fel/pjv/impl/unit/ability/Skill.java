package cz.cvut.fel.pjv.impl.unit.ability;

/**
 * Represents a unit skill that can be executed and updated over time.
 * <p>
 * Implementations define the concrete skill behavior, target tracking
 * and cooldown update logic.
 */
public interface Skill {

    /**
     * Executes the skill effect.
     */
    void executeSkill();

    /**
     * Returns the id of the current skill target.
     *
     * @return target unit id, or implementation-specific value if no target exists
     */
    int getSkillTargetId();

    /**
     * Updates the skill cooldown timer.
     */
    void updateCD();

    int getCD();

    int getCDTImer();
}
