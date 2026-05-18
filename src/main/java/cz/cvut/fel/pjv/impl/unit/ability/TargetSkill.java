package cz.cvut.fel.pjv.impl.unit.ability;

import cz.cvut.fel.pjv.impl.unit.GameUnit;

/**
 * Represents a skill that can be executed on a specific target unit.
 * <p>
 * This interface is used by skills that need an explicit {@link GameUnit}
 * target instead of being executed only by the skill owner.
 */
public interface TargetSkill {

    /**
     * Executes the skill effect on the given unit.
     *
     * @param unit target unit affected by the skill
     */
    void executeSkill(GameUnit unit);
}
