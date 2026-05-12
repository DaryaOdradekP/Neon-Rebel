package cz.cvut.fel.pjv.ServerClient.Client;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.ServerClient.Communication.ClientManager;
import cz.cvut.fel.pjv.ServerClient.Communication.InteractionRequest;
import cz.cvut.fel.pjv.ServerClient.Communication.Payload;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.LinkedList;

public class ClientServerCom {
    private final DatagramSocket socket;
    private final InetAddress address;
    private final ClientSendServer sender;
    private final ClientListenServer receiver;
    private final int port;
    private final GameUnit main;
    private boolean connected = false;
    private boolean ready = false;
    private final LinkedList<Payload> queue = new LinkedList<>();

    private static final Logger log = LoggerFactory.getLogger(ClientServerCom.class);

    public ClientServerCom(String hostname, Model gameModel, GameUnit main, int port, UnitManager unitManager) {
        this.port = port;
        this.main = main;
        try {
            this.socket = new DatagramSocket();
            address = InetAddress.getByName(hostname);
            sender = new ClientSendServer(port, socket, address, gameModel, main, this);
            receiver = new ClientListenServer(port, socket, address, gameModel, main, this, unitManager);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void start() {
        Thread toServer = new Thread(sender);
        Thread fromServer = new Thread(receiver);
        toServer.setDaemon(true);
        fromServer.setDaemon(true);

        toServer.start();
        fromServer.start();
    }

    public void connect() {
        byte[] conBuff = new byte[128];
        ByteBuffer byteBuffer = ByteBuffer.allocate(Integer.BYTES).order(ByteOrder.BIG_ENDIAN);
        byteBuffer.putInt(ClientManager.START_CODE);
        while (!connected) {
            try {
                socket.send(new DatagramPacket(byteBuffer.array(), Integer.BYTES, address, port));
                log.info("Request sent");
                DatagramPacket response = new DatagramPacket(conBuff, conBuff.length);
                socket.receive(response);
                log.info("Confirm received");
                byte[] data = response.getData();
                if (ByteBuffer.wrap(data, 0, Integer.BYTES)
                        .order(ByteOrder.BIG_ENDIAN)
                        .getInt() == ClientManager.START_CODE) connected = true;
                else {
                    log.error("Server reply isn't what was anticipated. Connection failed");
                }
            } catch (IOException e) {
                log.error(e.getMessage());
            }
        }
        log.info("Connection was Successful");
    }

    public void sendInterRequest() {
        InteractionRequest serverRequest = new InteractionRequest(main.getId());
        byte[] buffer = serverRequest.toBytes();
        try {
            socket.send(new DatagramPacket(buffer, buffer.length, address, port));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void setConnected(boolean connected) {
        this.connected = connected;
    }

    public boolean isConnected() {
        return connected;
    }

    public void addToQueue(Payload data) {
        if (! queue.contains(data)) {
            queue.add(data);
        }
    }

    public LinkedList<Payload> getQueue() {
        return queue;
    }

    public boolean isReady() {
        return ready;
    }

    public void setReady(boolean ready) {
        this.ready = ready;
    }
}
