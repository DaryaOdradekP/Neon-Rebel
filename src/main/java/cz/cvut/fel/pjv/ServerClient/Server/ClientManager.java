package cz.cvut.fel.pjv.ServerClient.Server;

import cz.cvut.fel.pjv.ServerClient.Communication.ClientData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.DatagramPacket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.LinkedList;

/**
 * Manages clients connected to the multiplayer server.
 * <p>
 * This class stores client address and port data, handles client registration
 * and removes clients when they disconnect.
 */
public class ClientManager {
    private static final Logger log = LoggerFactory.getLogger(ClientManager.class);

    public static final int START_CODE = 0x53544152; // "STAR"
    public static final int END_CODE = 0x44495343;   // "DISC"

    private final LinkedList<ClientData> clientData = new LinkedList<>();

    /**
     * Adds a client based on the received datagram packet.
     * <p>
     * If the client is already registered, it is not added again.
     *
     * @param request datagram packet received from the client
     * @return {@code true} if the client was added, {@code false} if it was already registered
     */
    public boolean addClient(DatagramPacket request) {
        ClientData client = new ClientData(request.getAddress(), request.getPort());

        if (clientData.contains(client)) {
            log.info("Client already present in Client list");
            return false;
        }

        log.info("Client added. {}", request.getAddress());
        clientData.add(client);

        return true;
    }

    /**
     * Returns currently connected clients.
     *
     * @return array of connected client data
     */
    public ClientData[] getData() {
        return clientData.toArray(new ClientData[0]);
    }

    /**
     * Disconnects a client matching the address from the given packet.
     *
     * @param request datagram packet received from the disconnecting client
     */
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
