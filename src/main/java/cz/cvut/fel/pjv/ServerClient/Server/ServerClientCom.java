package cz.cvut.fel.pjv.ServerClient.Server;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.ServerClient.Communication.ClientData;
import cz.cvut.fel.pjv.ServerClient.Communication.ClientManager;
import cz.cvut.fel.pjv.ServerClient.Communication.ConfirmRequest;

import java.net.DatagramSocket;
import java.net.SocketException;
import java.util.HashMap;

public class ServerClientCom {
    private final ClientManager clientManager;
    private final ServerListen receiver;
    private final ServerSend sender;
    private final HashMap<ClientData, ConfirmRequest> requests = new HashMap<>();

    public ServerClientCom(int port, Model model) {
        try {
            DatagramSocket socket = new DatagramSocket(port);
            clientManager = new ClientManager();
            receiver = new ServerListen(model, socket, clientManager, this);
            sender = new ServerSend(model, socket, clientManager, this);
        } catch (SocketException e) {
            throw new RuntimeException(e);
        }

    }

    public void start() {
        Thread serverSender = new Thread(sender);
        Thread serverReceiver = new Thread(receiver);
        serverSender.setDaemon(true);
        serverReceiver.setDaemon(true);

        serverReceiver.start();
        serverSender.start();
    }

    public void putConfirmRequest(ConfirmRequest request) {
        for (ClientData clientData : clientManager.getData()) {
            if (requests.containsKey(clientData)) continue;
            requests.put(clientData, request);
        }
    }

    public void removeConfirmRequest(ClientData client) {
        requests.remove(client);
    }

    public HashMap<ClientData, ConfirmRequest> getRequests() {
        return requests;
    }
}
