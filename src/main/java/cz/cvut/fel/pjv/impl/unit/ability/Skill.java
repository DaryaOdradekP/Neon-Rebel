package cz.cvut.fel.pjv.impl.unit.ability;

public interface Skill {
    public void executeSkill();
    int getSkillTargetId();
    public void updateCD();
}
