package cz.cvut.fel.pjv.ServerClient.Server;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.ServerClient.Communication.ClientManager;

import java.net.DatagramSocket;
import java.net.SocketException;

public class ServerClientCom {
    private final ClientManager clientManager;
    private final ServerListen receiver;
    private final ServerSend sender;

    public ServerClientCom(int port, Model model) {
        try {
            DatagramSocket socket = new DatagramSocket(port);
            clientManager = new ClientManager();
            receiver = new ServerListen(model, socket, clientManager);
            sender = new ServerSend(model, socket, clientManager);
        } catch (SocketException e) {
            throw new RuntimeException(e);
        }

    }

    public void start() {
        Thread serverSender = new Thread(sender);
        Thread serverReceiver = new Thread(receiver);

        serverReceiver.start();
        serverSender.start();
    }
}
