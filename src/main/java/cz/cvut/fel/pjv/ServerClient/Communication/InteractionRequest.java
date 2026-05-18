package cz.cvut.fel.pjv.ServerClient.Communication;

import cz.cvut.fel.pjv.impl.unit.GameUnit;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Payload representing a client interaction request.
 * <p>
 * This packet is sent when a player tries to interact with an object,
 * such as a door, trader, machine or item pickup.
 *
 * @param Id id of the unit that requested the interaction
 */
public record InteractionRequest(int Id) implements Payload {

    public static final int PACKET_TYPE = 3;
    public static final int PACKET_SIZE = Integer.BYTES // type
            + Integer.BYTES; // id

    /**
     * Creates an interaction request from the given unit.
     *
     * @param main unit that requests interaction
     * @return interaction request snapshot
     */
    public static InteractionRequest snapshot(GameUnit main) {
        return new InteractionRequest(
                main.getId()
        );
    }

    /**
     * Serializes this interaction request into bytes.
     *
     * @return byte representation of this packet
     */
    @Override
    public byte[] toBytes() {
        ByteBuffer buffer = ByteBuffer.allocate(PACKET_SIZE).order(ByteOrder.BIG_ENDIAN);
        buffer.putInt(PACKET_TYPE);
        buffer.putInt(Id);

        return buffer.array();
    }

    /**
     * Deserializes an interaction request from bytes.
     *
     * @param raw raw packet data
     * @param length packet length
     * @return deserialized interaction request
     * @throws IllegalArgumentException if the packet is too short or has an unexpected type
     */
    public static InteractionRequest fromBytes(byte[] raw, int length) {
        if (length < PACKET_SIZE) {
            throw new IllegalArgumentException("Corrupted packet: too short");
        }

        ByteBuffer buffer = ByteBuffer.wrap(raw, 0, length).order(ByteOrder.BIG_ENDIAN);

        int packetType = buffer.getInt();
        if (packetType != PACKET_TYPE) {
            throw new IllegalArgumentException("Unexpected packet type: " + packetType);
        }

        return new InteractionRequest(
                buffer.getInt()
        );
    }
}
