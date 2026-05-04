package cz.cvut.fel.pjv.ServerClient.Communication;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.States;

import java.io.Serializable;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public record GameActionPayload(
        int Id,
        double vX,
        double vY,
        double direction,
        boolean Shooting
    ) implements Serializable {
    public static final int PACKET_TYPE = 2;
    public static final int PACKET_SIZE = Integer.BYTES // type
            + Integer.BYTES // id
            + Double.BYTES // vX
            + Double.BYTES // vY
            + Double.BYTES // direction
            + Byte.BYTES; // Shooting (0 / 1)
    public static GameActionPayload snapshot(GameUnit main) {
        return new GameActionPayload(
                main.getId(),
                main.getVx(),
                main.getVy(),
                main.getDirection(),
                main.state.state == States.SHOOTING
        );
    }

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
