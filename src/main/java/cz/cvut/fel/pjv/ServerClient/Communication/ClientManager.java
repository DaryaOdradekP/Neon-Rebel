package cz.cvut.fel.pjv.ServerClient.Communication;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.DatagramPacket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.LinkedList;


public class ClientManager {
    private static final Logger log = LoggerFactory.getLogger(ClientManager.class);
    private final LinkedList<ClientData> clientData = new LinkedList<>();

    public static final int START_CODE = 0x53544152; // "STAR"
    public static final int END_CODE = 0x44495343;   // "DISC"


    public void addClient(DatagramPacket request) {
        log.info("Client added. {}", request.getAddress());
        clientData.add(new ClientData(request.getAddress(), request.getPort()));
    }

    public ClientData[] getData() {
        return clientData.toArray(new ClientData[0]);
    }

    public void disconnectClient(DatagramPacket request) {
        clientData.removeIf(clientData -> clientData.clientAddress() == request.getAddress());
    }

    private static byte[] intToBytes(int value) {
        return ByteBuffer.allocate(Integer.BYTES)
                .order(ByteOrder.BIG_ENDIAN)
                .putInt(value)
                .array();
    }
}
