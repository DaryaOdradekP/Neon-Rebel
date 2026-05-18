package cz.cvut.fel.pjv.GraphicsModel;

/**
 * Stores the selected player character, attack and skill.
 * <p>
 * The selected loadout is configured in the character creation menu and later
 * used when creating the main player unit.
 */
public class PlayerLoadout {
    private CharacterChoice character = CharacterChoice.DETECTIVE;
    private AttackChoice attack = AttackChoice.PUNCTURE;
    private SkillChoice skill = SkillChoice.DASH;

    /**
     * Returns the selected character.
     *
     * @return selected character choice
     */
    public CharacterChoice getCharacter() {
        return character;
    }

    /**
     * Sets the selected character.
     * <p>
     * Changing the character also resets attack and skill to default choices
     * available for that character.
     *
     * @param character selected character
     */
    public void setCharacter(CharacterChoice character) {
        this.character = character;

        if (character == CharacterChoice.DETECTIVE) {
            attack = AttackChoice.PUNCTURE;
            skill = SkillChoice.DASH;
        } else {
            attack = AttackChoice.CHAIN_LIGHTNING;
            skill = SkillChoice.HEAL;
        }
    }

    /**
     * Returns the selected attack.
     *
     * @return selected attack choice
     */
    public AttackChoice getAttack() {
        return attack;
    }

    /**
     * Sets the selected attack.
     *
     * @param attack selected attack
     */
    public void setAttack(AttackChoice attack) {
        this.attack = attack;
    }

    /**
     * Returns the selected skill.
     *
     * @return selected skill choice
     */
    public SkillChoice getSkill() {
        return skill;
    }

    /**
     * Sets the selected skill.
     *
     * @param skill selected skill
     */
    public void setSkill(SkillChoice skill) {
        this.skill = skill;
    }

    /**
     * Available playable characters.
     */
    public enum CharacterChoice {
        DETECTIVE,
        DR_WILLIAMS
    }

    /**
     * Available attack choices.
     */
    public enum AttackChoice {
        PUNCTURE,
        PISTOL_SHOT,
        CHAIN_LIGHTNING,
        FIRE_BALL
    }

    /**
     * Available skill choices.
     */
    public enum SkillChoice {
        DASH,
        DOUBLE_HOLD,
        HEAL,
        REACTIVE_SHIELD
    }
}
