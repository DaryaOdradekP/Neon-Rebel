package cz.cvut.fel.pjv.ServerClient.Communication;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.States;

import java.io.Serializable;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public record ConfirmRequest(int requestType, char option) implements Serializable {
    private static final int ROOM_INIT = 1;
    private static final int STOP_GAME = 2;

    public static final int PACKET_TYPE = 5;
    public static final int PACKET_SIZE = Integer.BYTES // type
            + Integer.BYTES // requestType
            + Character.BYTES; // option

    public byte[] toBytes() {
        ByteBuffer buffer = ByteBuffer.allocate(PACKET_SIZE).order(ByteOrder.BIG_ENDIAN);
        buffer.putInt(PACKET_TYPE);
        buffer.putInt(requestType);
        buffer.putChar(option);
        return buffer.array();
    }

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
