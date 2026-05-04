package cz.cvut.fel.pjv.ServerClient.Communication;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.States;

import java.io.Serializable;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public record InteractionRequest(int Id) implements Serializable {

    public static final int PACKET_TYPE = 3;
    public static final int PACKET_SIZE = Integer.BYTES // type
            + Integer.BYTES; // id
    public static InteractionRequest snapshot(GameUnit main) {
        return new InteractionRequest(
                main.getId()
        );
    }

    public byte[] toBytes() {
        ByteBuffer buffer = ByteBuffer.allocate(PACKET_SIZE).order(ByteOrder.BIG_ENDIAN);
        buffer.putInt(PACKET_TYPE);
        buffer.putInt(Id);
        return buffer.array();
    }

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
