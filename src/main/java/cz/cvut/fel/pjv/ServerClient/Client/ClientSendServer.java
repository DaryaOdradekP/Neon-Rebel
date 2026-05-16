package cz.cvut.fel.pjv.ServerClient.Client;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.ServerClient.Communication.*;
import cz.cvut.fel.pjv.ServerClient.Server.ClientManager;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;

public class ClientSendServer implements Runnable{
    private final DatagramSocket socket;
    private final Model model;
    private final GameUnit main;
    private final byte[] buffer = new byte[1024];
    private final InetAddress address;
    private final int port;
    private boolean is_running = true;
    private final ClientServerCom com;

    private static final Logger log = LoggerFactory.getLogger(ClientSendServer.class);

    public ClientSendServer(int port, DatagramSocket socket, InetAddress address, Model model, GameUnit main, ClientServerCom com) {
        this.socket = socket;
        this.model = model;
        this.main = main;
        this.address = address;
        this.port = port;
        this.com = com;
    }

    private void sendMainAction(GameUnit main) {
        GameActionPayload payload = GameActionPayload.snapshot(main);
        DatagramPacket packet = new DatagramPacket(payload.toBytes(), GameActionPayload.PACKET_SIZE, address, port);
        try {
            socket.send(packet);
//            log.info("Packet sent");
        } catch (IOException e) {
            log.error("IOException");
        }
    }

    private void sendMainLoadout(GameUnit unit) {
        ClientUnitLoadoutPayload payload = ClientUnitLoadoutPayload.snapshot(unit);
        DatagramPacket packet = new DatagramPacket(payload.toBytes(), ClientUnitLoadoutPayload.PACKET_SIZE, address, port);
        try {
            socket.send(packet);
        } catch (IOException e) {
            log.error("Failed to send unit loadout packet", e);
        }
    }



    @Override
    public void run() {
        setConnet();
        sendMainLoadout(main);
        sendInventory(main);
        while (is_running) {
            sendMainAction(main);
            handleQueue();
            try {
                Thread.sleep(15, 500_000);
            } catch (InterruptedException e) {
                log.error("{} interrupted while sleeping", Thread.currentThread().getName());
            }
        }
    }

    private void setConnet() {
        ByteBuffer byteBuffer = ByteBuffer.allocate(Integer.BYTES).order(ByteOrder.BIG_ENDIAN);
        byteBuffer.putInt(ClientManager.START_CODE);
        while (!com.isConnected()) {
            try {
                socket.send(new DatagramPacket(byteBuffer.array(), Integer.BYTES, address, port));
                log.info("Request sent");
            } catch (IOException e) {
                log.error(e.getMessage());
            }
        }
    }

    public void setIs_running(boolean is_running) {
        this.is_running = is_running;
    }

    public void sendInventory(GameUnit main) {
        log.info("sending inventory");
        System.out.println("inventory");
        for (Item item : main.getInventory().getItems()) {
            log.info("Sending item {}", item.getCodeName());
            ClientItemData data = ClientItemData.snapshot(item.getType(), main);
            sendItem(data);
        }
    }

    public void sendItem(ClientItemData itemData) {
        byte[] data = itemData.toBytes();
        try {
            socket.send(new DatagramPacket(data, data.length, address, port));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void handleQueue() {
        List<Payload> queue = com.getQueue();
        if (queue.isEmpty()) return;
        byte[] data = queue.getFirst().toBytes();
        queue.removeFirst();
        try {
            socket.send(new DatagramPacket(data, data.length, address, port));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
