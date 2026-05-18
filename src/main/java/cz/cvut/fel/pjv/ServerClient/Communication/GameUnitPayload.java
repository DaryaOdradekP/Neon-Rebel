package cz.cvut.fel.pjv.ServerClient.Communication;

import cz.cvut.fel.pjv.impl.unit.GameUnit;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Payload representing a full unit state update.
 * <p>
 * This packet is sent from server to client and contains unit position,
 * velocity, health, animation state and facing direction.
 *
 * @param id unit id
 * @param posX unit x position
 * @param posY unit y position
 * @param Vx unit x velocity
 * @param Vy unit y velocity
 * @param health unit health
 * @param stateCode numeric code of the unit state
 * @param direction unit facing direction
 * @param state numeric code of the unit animation state
 */
public record GameUnitPayload(
        int id,
        double posX,
        double posY,
        double Vx,
        double Vy,
        int health,
        int stateCode,
        double direction,
        int state
) implements Payload {
    public static final int PACKET_TYPE = 1;
    public static final int PACKET_SIZE = Integer.BYTES
            + Integer.BYTES
            + Double.BYTES // posX
            + Double.BYTES // posY
            + Double.BYTES // Vx
            + Double.BYTES // Vy
            + Integer.BYTES // health
            + Integer.BYTES // stateCode
            + Double.BYTES // direction
            + Integer.BYTES; // state

    /**
     * Creates a unit payload from the current state of a unit.
     *
     * @param unit unit whose state should be sent
     * @return game unit payload snapshot
     */
    public static GameUnitPayload snapshot(GameUnit unit) {
        return new GameUnitPayload(
                unit.getId(),
                unit.getPosX(),
                unit.getPosY(),
                unit.getVx(),
                unit.getVy(),
                unit.getHealth(),
                unit.state.state.getCode(),
                unit.getDirection(),
                unit.state.state.getCode()
        );
    }

    /**
     * Serializes this unit payload into bytes.
     *
     * @return byte representation of this packet
     */
    @Override
    public byte[] toBytes() {
        ByteBuffer buffer = ByteBuffer.allocate(PACKET_SIZE).order(ByteOrder.BIG_ENDIAN);

        buffer.putInt(PACKET_TYPE);
        buffer.putInt(id);
        buffer.putDouble(posX);
        buffer.putDouble(posY);
        buffer.putDouble(Vx);
        buffer.putDouble(Vy);
        buffer.putInt(health);
        buffer.putInt(stateCode);
        buffer.putDouble(direction);
        buffer.putInt(state);

        return buffer.array();
    }

    /**
     * Deserializes a unit payload from bytes.
     *
     * @param raw raw packet data
     * @param length packet length
     * @return deserialized game unit payload
     * @throws IllegalArgumentException if the packet is too short or has an unexpected type
     */
    public static GameUnitPayload fromBytes(byte[] raw, int length) {
        if (length < PACKET_SIZE) {
            throw new IllegalArgumentException("Corrupted packet: too short");
        }

        ByteBuffer buffer = ByteBuffer.wrap(raw, 0, length).order(ByteOrder.BIG_ENDIAN);

        int packetType = buffer.getInt();
        if (packetType != PACKET_TYPE) {
            throw new IllegalArgumentException("Unexpected packet type: " + packetType);
        }

        return new GameUnitPayload(
                buffer.getInt(),
                buffer.getDouble(),
                buffer.getDouble(),
                buffer.getDouble(),
                buffer.getDouble(),
                buffer.getInt(),
                buffer.getInt(),
                buffer.getDouble(),
                buffer.getInt()
        );
    }
}
