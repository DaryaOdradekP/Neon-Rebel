package cz.cvut.fel.pjv.ServerClient.Communication;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Payload representing a client skill usage request.
 * <p>
 * This packet is sent from client to server when a unit uses a skill.
 * It contains both the skill user id and the target unit id.
 *
 * @param targetId id of the skill target unit
 * @param userId id of the unit using the skill
 */
public record ClientSkillUseData(int targetId, int userId) implements Payload {
    public static final int PACKET_TYPE = 20;
    public static final int PACKET_SIZE =
            Integer.BYTES
                    + Integer.BYTES
                    + Integer.BYTES;

    /**
     * Serializes this skill usage payload into bytes.
     *
     * @return byte representation of this packet
     */
    @Override
    public byte[] toBytes() {
        ByteBuffer buffer = ByteBuffer.allocate(PACKET_SIZE).order(ByteOrder.BIG_ENDIAN);

        buffer.putInt(PACKET_TYPE);
        buffer.putInt(targetId);
        buffer.putInt(userId);

        return buffer.array();
    }

    /**
     * Deserializes a skill usage payload from bytes.
     *
     * @param raw raw packet data
     * @param length packet length
     * @return deserialized skill usage payload
     * @throws IllegalArgumentException if the packet is too short or has an unexpected type
     */
    public static ClientSkillUseData fromBytes(byte[] raw, int length) {
        if (length < PACKET_SIZE) {
            throw new IllegalArgumentException("Corrupted packet: too short");
        }

        ByteBuffer buffer = ByteBuffer.wrap(raw, 0, length).order(ByteOrder.BIG_ENDIAN);

        int packetType = buffer.getInt();
        if (packetType != PACKET_TYPE) {
            throw new IllegalArgumentException("Unexpected packet type: " + packetType);
        }

        return new ClientSkillUseData(
                buffer.getInt(),
                buffer.getInt()
        );
    }
}
