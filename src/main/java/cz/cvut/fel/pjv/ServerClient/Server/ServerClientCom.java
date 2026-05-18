package cz.cvut.fel.pjv.ServerClient.Server;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.ServerClient.Communication.ClientData;
import cz.cvut.fel.pjv.ServerClient.Communication.ConfirmRequest;
import cz.cvut.fel.pjv.impl.items.ItemService;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;

import java.net.DatagramSocket;
import java.net.SocketException;
import java.util.HashMap;

public class ServerClientCom {
    private final ClientManager clientManager;
    private final ServerListen receiver;
    private final ServerSend sender;
    private final LevelFileServer levelFileServer;
    private final HashMap<ClientData, ConfirmRequest> requests = new HashMap<>();
    private final UnitManager unitManager;
    private final ItemService itemService;
    private final DatagramSocket socket;

    public ServerClientCom(int port, Model model, UnitManager unitManager, ItemService itemService) {
        this.itemService = itemService;
        try {
            socket = new DatagramSocket(port);
            clientManager = new ClientManager();
            receiver = new ServerListen(model, socket, clientManager, this, unitManager);
            sender = new ServerSend(model, socket, clientManager, this, unitManager);
            levelFileServer = new LevelFileServer(port, "serverlevels.txt");
            this.unitManager = unitManager;
        } catch (SocketException e) {
            throw new RuntimeException(e);
        }

    }

    public ItemService getItemService() {
        return itemService;
    }

    public void start() {
        Thread serverSender = new Thread(sender);
        Thread serverReceiver = new Thread(receiver);
        Thread levelFileSender = new Thread(levelFileServer);
        serverSender.setDaemon(true);
        serverReceiver.setDaemon(true);
        levelFileSender.setDaemon(true);

        levelFileSender.start();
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

    public void stop() {
        receiver.setIs_running(false);
        sender.setIs_running(false);
        socket.close();
    }
}
