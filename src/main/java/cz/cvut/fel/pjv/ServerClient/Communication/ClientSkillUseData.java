package cz.cvut.fel.pjv.ServerClient.Communication;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public record ClientSkillUseData(int targetId, int userId) implements Payload {
    public static final int PACKET_TYPE = 20;
    public static final int PACKET_SIZE =
            Integer.BYTES
            + Integer.BYTES
            + Integer.BYTES;
    private static final Logger log = LoggerFactory.getLogger(ClientSkillUseData.class);

    @Override
    public byte[] toBytes() {
        ByteBuffer buffer = ByteBuffer.allocate(PACKET_SIZE).order(ByteOrder.BIG_ENDIAN);
        buffer.putInt(PACKET_TYPE);
        buffer.putInt(targetId);
        buffer.putInt(userId);
        return buffer.array();
    }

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
