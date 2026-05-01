package cz.cvut.fel.pjv.Server.Communication;

import java.net.DatagramPacket;
import java.util.LinkedList;


public class ClientManager {
    private final LinkedList<ClientData> clientData = new LinkedList<>();

    public static final String StartCode = "Start";
    public static final String EndCode = "Disconnect";

    public void addClient(DatagramPacket request) {
        clientData.add(new ClientData(request.getAddress(), request.getPort()));
    }

    public ClientData[] getData() {
        return clientData.toArray(new ClientData[0]);
    }

    public void disconnectClient(DatagramPacket request) {
        clientData.removeIf(clientData -> clientData.clientAddress() == request.getAddress());
    }
}
