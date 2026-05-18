package cz.cvut.fel.pjv.ServerClient.Communication;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Payload representing a confirmation request between server and client.
 * <p>
 * This packet is used for events that require acknowledgement, such as room
 * initialization after a door interaction.
 *
 * @param requestType type of confirmation request
 * @param option additional request option, for example target room name
 */
public record ConfirmRequest(int requestType, char option) implements Payload {
    public static final int ROOM_INIT = 1;
    public static final int STOP_GAME = 2;

    public static final int PACKET_TYPE = 5;
    public static final int PACKET_SIZE = Integer.BYTES // type
            + Integer.BYTES // requestType
            + Character.BYTES; // option

    /**
     * Serializes this confirmation request into bytes.
     *
     * @return byte representation of this packet
     */
    @Override
    public byte[] toBytes() {
        ByteBuffer buffer = ByteBuffer.allocate(PACKET_SIZE).order(ByteOrder.BIG_ENDIAN);

        buffer.putInt(PACKET_TYPE);
        buffer.putInt(requestType);
        buffer.putChar(option);

        return buffer.array();
    }

    /**
     * Deserializes a confirmation request from bytes.
     *
     * @param raw raw packet data
     * @param length packet length
     * @return deserialized confirmation request
     * @throws IllegalArgumentException if the packet is too short or has an unexpected type
     */
    public static ConfirmRequest fromBytes(byte[] raw, int length) {
        if (length < PACKET_SIZE) {
            throw new IllegalArgumentException("Corrupted packet: too short");
        }

        ByteBuffer buffer = ByteBuffer.wrap(raw, 0, length).order(ByteOrder.BIG_ENDIAN);

        int packetType = buffer.getInt();
        if (packetType != PACKET_TYPE) {
            throw new IllegalArgumentException("Unexpected packet type: " + packetType);
        }

        return new ConfirmRequest(
                buffer.getInt(),
                buffer.getChar()
        );
    }
}
