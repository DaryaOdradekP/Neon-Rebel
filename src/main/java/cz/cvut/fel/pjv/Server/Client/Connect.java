package cz.cvut.fel.pjv.Server.Client;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public record Connect(int type) {

//    public byte[] toBytes() {
//        ByteBuffer buffer = ByteBuffer.allocate(PACKET_SIZE).order(ByteOrder.BIG_ENDIAN);
//        buffer.put(PACKET_TYPE);
//        buffer.putDouble(vX);
//        buffer.putDouble(vY);
//        buffer.putDouble(direction);
//        return buffer.array();
//    }
}
