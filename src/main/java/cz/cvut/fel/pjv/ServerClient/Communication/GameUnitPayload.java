package cz.cvut.fel.pjv.ServerClient.Communication;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.States;

import java.io.Serializable;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Serialized unit update for UDP using fixed-size binary layout.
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
) implements Serializable {
    public static final int PACKET_TYPE = 1;
    public static final int PACKET_SIZE = Integer.BYTES
            + Integer.BYTES
            + Double.BYTES // pos
            + Double.BYTES
            + Double.BYTES // vel
            + Double.BYTES
            + Integer.BYTES
            + Integer.BYTES
            + Double.BYTES
            + Integer.BYTES;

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
