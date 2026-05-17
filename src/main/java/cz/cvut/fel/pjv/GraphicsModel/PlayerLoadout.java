package cz.cvut.fel.pjv.GraphicsModel;

public class PlayerLoadout {
    private CharacterChoice character = CharacterChoice.DETECTIVE;
    private AttackChoice attack = AttackChoice.PUNCTURE;
    private SkillChoice skill = SkillChoice.DASH;

    public CharacterChoice getCharacter() {
        return character;
    }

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

    public AttackChoice getAttack() {
        return attack;
    }

    public void setAttack(AttackChoice attack) {
        this.attack = attack;
    }

    public SkillChoice getSkill() {
        return skill;
    }

    public void setSkill(SkillChoice skill) {
        this.skill = skill;
    }

    public enum CharacterChoice {
        DETECTIVE,
        DR_WILLIAMS
    }

    public enum AttackChoice {
        PUNCTURE,
        PISTOL_SHOT,
        CHAIN_LIGHTNING,
        FIRE_BALL
    }

    public enum SkillChoice {
        DASH,
        DOUBLE_HOLD,
        HEAL,
        REACTIVE_SHIELD
    }
}
