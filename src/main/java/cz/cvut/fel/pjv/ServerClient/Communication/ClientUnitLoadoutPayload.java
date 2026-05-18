package cz.cvut.fel.pjv.ServerClient.Communication;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.ability.Attack;
import cz.cvut.fel.pjv.impl.unit.ability.ChainLighting;
import cz.cvut.fel.pjv.impl.unit.ability.FireBall;
import cz.cvut.fel.pjv.impl.unit.ability.Skill;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.Dash;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.DoubleHold;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.Heal;
import cz.cvut.fel.pjv.impl.unit.ability.Skills.ReactiveShield;

import java.io.Serializable;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Payload containing a client's unit loadout and base unit stats.
 * <p>
 * This packet is sent from client to server when multiplayer starts. It
 * contains unit stats, attack type, attack parameters, skill type and skill
 * parameters so the server can reconstruct the same player setup.
 *
 * @param id unit id
 * @param health current health
 * @param maxHealth maximum health
 * @param concentrationPoints current concentration points
 * @param maxConcentrationPoints maximum concentration points
 * @param speed unit movement speed
 * @param reach unit attack reach
 * @param coins unit coins
 * @param attackType encoded attack type
 * @param attackDamage attack damage
 * @param attackWidth attack width
 * @param attackCd attack cooldown
 * @param attackOption1 first attack-specific option
 * @param attackOption2 second attack-specific option
 * @param skillType encoded skill type
 * @param skillCd skill cooldown
 * @param skillOption1 first skill-specific option
 * @param skillOption2 second skill-specific option
 */
public record ClientUnitLoadoutPayload(
        int id,
        int health,
        int maxHealth,
        int concentrationPoints,
        int maxConcentrationPoints,
        int speed,
        int reach,
        int coins,
        int attackType,
        int attackDamage,
        int attackWidth,
        int attackCd,
        int attackOption1,
        int attackOption2,
        int skillType,
        int skillCd,
        int skillOption1,
        int skillOption2
) implements Serializable {
    public static final int PACKET_TYPE = 6;
    public static final int PACKET_SIZE = Integer.BYTES * 19;

    public static final int ATTACK_NONE = 0;
    public static final int ATTACK_BASIC = 1;
    public static final int ATTACK_CHAIN_LIGHTNING = 2;
    public static final int ATTACK_FIRE_BALL = 3;

    public static final int SKILL_NONE = 0;
    public static final int SKILL_DASH = 1;
    public static final int SKILL_DOUBLE_HOLD = 2;
    public static final int SKILL_HEAL = 3;
    public static final int SKILL_REACTIVE_SHIELD = 4;

    /**
     * Creates a loadout payload from the current state of a unit.
     * <p>
     * Attack and skill implementations are encoded into integer type codes
     * and option values so they can be rebuilt on the server.
     *
     * @param unit unit whose loadout should be sent
     * @return loadout payload snapshot
     */
    public static ClientUnitLoadoutPayload snapshot(GameUnit unit) {
        Attack attack = unit.getAttack();
        Skill skill = unit.getSkill();

        int attackType = ATTACK_NONE;
        int attackDamage = 0;
        int attackWidth = 0;
        int attackCd = 0;
        int attackOption1 = 0;
        int attackOption2 = 0;

        if (attack != null) {
            attackDamage = attack.getDamage();
            attackWidth = attack.getWidth();
            attackCd = attack.getCD();

            if (attack instanceof FireBall fireBall) {
                attackType = ATTACK_FIRE_BALL;
                attackOption1 = fireBall.getRadius();
                attackOption2 = fireBall.getRadiusDamage();
            } else if (attack instanceof ChainLighting chainLighting) {
                attackType = ATTACK_CHAIN_LIGHTNING;
                attackOption1 = chainLighting.getRepeats();
            } else {
                attackType = ATTACK_BASIC;
            }
        }

        int skillType = SKILL_NONE;
        int skillCd = 0;
        int skillOption1 = 0;
        int skillOption2 = 0;

        if (skill instanceof Dash dash) {
            skillType = SKILL_DASH;
            skillCd = dash.getCD();
            skillOption1 = dash.getDashDistance();
        } else if (skill instanceof DoubleHold doubleHold) {
            skillType = SKILL_DOUBLE_HOLD;
            skillCd = doubleHold.getCD();
            skillOption1 = doubleHold.getInitDuration();
        } else if (skill instanceof Heal heal) {
            skillType = SKILL_HEAL;
            skillCd = heal.getCD();
            skillOption1 = heal.getHealPower();
        } else if (skill instanceof ReactiveShield reactiveShield) {
            skillType = SKILL_REACTIVE_SHIELD;
            skillCd = reactiveShield.getCD();
            skillOption1 = reactiveShield.getDurationInit();
        }

        return new ClientUnitLoadoutPayload(
                unit.getId(),
                unit.getHealth(),
                unit.getMaxHealth(),
                unit.getConcentrationPoints(),
                unit.getMaxConcentrationPoints(),
                unit.getSpeed(),
                unit.getReach(),
                unit.getCoins(),
                attackType,
                attackDamage,
                attackWidth,
                attackCd,
                attackOption1,
                attackOption2,
                skillType,
                skillCd,
                skillOption1,
                skillOption2
        );
    }

    /**
     * Serializes this loadout payload into bytes.
     *
     * @return byte representation of this packet
     */
    public byte[] toBytes() {
        ByteBuffer buffer = ByteBuffer.allocate(PACKET_SIZE).order(ByteOrder.BIG_ENDIAN);

        buffer.putInt(PACKET_TYPE);
        buffer.putInt(id);
        buffer.putInt(health);
        buffer.putInt(maxHealth);
        buffer.putInt(concentrationPoints);
        buffer.putInt(maxConcentrationPoints);
        buffer.putInt(speed);
        buffer.putInt(reach);
        buffer.putInt(coins);
        buffer.putInt(attackType);
        buffer.putInt(attackDamage);
        buffer.putInt(attackWidth);
        buffer.putInt(attackCd);
        buffer.putInt(attackOption1);
        buffer.putInt(attackOption2);
        buffer.putInt(skillType);
        buffer.putInt(skillCd);
        buffer.putInt(skillOption1);
        buffer.putInt(skillOption2);

        return buffer.array();
    }

    /**
     * Deserializes a loadout payload from bytes.
     *
     * @param raw raw packet data
     * @param length packet length
     * @return deserialized loadout payload
     * @throws IllegalArgumentException if the packet is too short or has an unexpected type
     */
    public static ClientUnitLoadoutPayload fromBytes(byte[] raw, int length) {
        if (length < PACKET_SIZE) {
            throw new IllegalArgumentException("Corrupted packet: too short");
        }

        ByteBuffer buffer = ByteBuffer.wrap(raw, 0, length).order(ByteOrder.BIG_ENDIAN);

        int packetType = buffer.getInt();
        if (packetType != PACKET_TYPE) {
            throw new IllegalArgumentException("Unexpected packet type: " + packetType);
        }

        return new ClientUnitLoadoutPayload(
                buffer.getInt(),
                buffer.getInt(),
                buffer.getInt(),
                buffer.getInt(),
                buffer.getInt(),
                buffer.getInt(),
                buffer.getInt(),
                buffer.getInt(),
                buffer.getInt(),
                buffer.getInt(),
                buffer.getInt(),
                buffer.getInt(),
                buffer.getInt(),
                buffer.getInt(),
                buffer.getInt(),
                buffer.getInt(),
                buffer.getInt(),
                buffer.getInt()
        );
    }
}
