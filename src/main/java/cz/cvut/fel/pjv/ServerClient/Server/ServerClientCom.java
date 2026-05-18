package cz.cvut.fel.pjv.ServerClient.Server;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.ServerClient.Communication.ClientData;
import cz.cvut.fel.pjv.ServerClient.Communication.ConfirmRequest;
import cz.cvut.fel.pjv.impl.items.ItemService;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;

import java.net.DatagramSocket;
import java.net.SocketException;
import java.util.HashMap;

/**
 * Coordinates server-side communication with connected clients.
 * <p>
 * This class creates and starts the server listener, sender and level file
 * server. It also stores confirmation requests that must be acknowledged by
 * connected clients.
 */
public class ServerClientCom {
    private final ClientManager clientManager;
    private final ServerListen receiver;
    private final ServerSend sender;
    private final LevelFileServer levelFileServer;
    private final HashMap<ClientData, ConfirmRequest> requests = new HashMap<>();
    private final UnitManager unitManager;
    private final ItemService itemService;
    private final DatagramSocket socket;

    /**
     * Creates server communication on the given port.
     *
     * @param port server port
     * @param model server game model
     * @param unitManager unit manager used by server networking components
     * @param itemService item service used for server-side item logic
     */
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

    /**
     * Returns the item service used by the server.
     *
     * @return item service
     */
    public ItemService getItemService() {
        return itemService;
    }

    /**
     * Starts server networking threads.
     * <p>
     * This starts the UDP sender, UDP receiver and TCP level file server.
     */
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

    /**
     * Adds a confirmation request for all connected clients that do not already
     * have a pending request.
     *
     * @param request confirmation request to store
     */
    public void putConfirmRequest(ConfirmRequest request) {
        for (ClientData clientData : clientManager.getData()) {
            if (requests.containsKey(clientData)) {
                continue;
            }

            requests.put(clientData, request);
        }
    }

    /**
     * Removes a pending confirmation request for the given client.
     *
     * @param client client whose request should be removed
     */
    public void removeConfirmRequest(ClientData client) {
        requests.remove(client);
    }

    /**
     * Returns pending confirmation requests.
     *
     * @return map of clients to pending confirmation requests
     */
    public HashMap<ClientData, ConfirmRequest> getRequests() {
        return requests;
    }

    public void stop() {
        receiver.setIs_running(false);
        sender.setIs_running(false);
        socket.close();
    }
}
