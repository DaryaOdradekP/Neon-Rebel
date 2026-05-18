package cz.cvut.fel.pjv.ServerClient.Communication;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.States;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Payload representing the current action state of a client-controlled unit.
 * <p>
 * This packet is sent from client to server and contains movement velocity,
 * facing direction and information whether the unit is currently shooting.
 *
 * @param Id id of the unit
 * @param vX current x velocity
 * @param vY current y velocity
 * @param direction current facing direction
 * @param Shooting whether the unit is currently shooting
 */
public record GameActionPayload(
        int Id,
        double vX,
        double vY,
        double direction,
        boolean Shooting
) implements Payload {
    public static final int PACKET_TYPE = 2;
    public static final int PACKET_SIZE = Integer.BYTES // type
            + Integer.BYTES // id
            + Double.BYTES // vX
            + Double.BYTES // vY
            + Double.BYTES // direction
            + Byte.BYTES; // Shooting (0 / 1)

    /**
     * Creates a game action payload from the current state of a unit.
     *
     * @param main unit whose action state should be sent
     * @return game action payload snapshot
     */
    public static GameActionPayload snapshot(GameUnit main) {
        return new GameActionPayload(
                main.getId(),
                main.getVx(),
                main.getVy(),
                main.getDirection(),
                main.state.state == States.SHOOTING
        );
    }

    /**
     * Serializes this payload into bytes.
     *
     * @return byte representation of this packet
     */
    @Override
    public byte[] toBytes() {
        ByteBuffer buffer = ByteBuffer.allocate(PACKET_SIZE).order(ByteOrder.BIG_ENDIAN);

        buffer.putInt(PACKET_TYPE);
        buffer.putInt(Id);
        buffer.putDouble(vX);
        buffer.putDouble(vY);
        buffer.putDouble(direction);
        buffer.put((byte) (Shooting ? 1 : 0));

        return buffer.array();
    }

    /**
     * Deserializes a game action payload from bytes.
     *
     * @param raw raw packet data
     * @param length packet length
     * @return deserialized game action payload
     * @throws IllegalArgumentException if the packet is too short or has an unexpected type
     */
    public static GameActionPayload fromBytes(byte[] raw, int length) {
        if (length < PACKET_SIZE) {
            throw new IllegalArgumentException("Corrupted packet: too short");
        }

        ByteBuffer buffer = ByteBuffer.wrap(raw, 0, length).order(ByteOrder.BIG_ENDIAN);

        int packetType = buffer.getInt();
        if (packetType != PACKET_TYPE) {
            throw new IllegalArgumentException("Unexpected packet type: " + packetType);
        }

        return new GameActionPayload(
                buffer.getInt(),
                buffer.getDouble(),
                buffer.getDouble(),
                buffer.getDouble(),
                buffer.get() != 0
        );
    }
}
