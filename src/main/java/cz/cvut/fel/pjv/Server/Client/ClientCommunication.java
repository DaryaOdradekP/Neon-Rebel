package cz.cvut.fel.pjv.Server.Client;

import cz.cvut.fel.pjv.Server.Communication.*;
import cz.cvut.fel.pjv.Server.GameModel;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.States;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class ClientCommunication implements Runnable{
    private final DatagramSocket socket;
    private final GameModel model;
    private final GameUnit main;
    private final ClientManager clientManager = new ClientManager();
    private final byte[] buffer = new byte[1024];
    private final InetAddress address;
    private final int port = 9876;
    private boolean connected = false;

    private static final Logger log = LoggerFactory.getLogger(ClientCommunication.class);

    public ClientCommunication(GameModel model, GameUnit main) {
        try {
            this.socket = new DatagramSocket();
            this.model = model;
            this.main = main;
            this.address = InetAddress.getByName("localhost");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void sendMainAction(GameUnit main) {
        GameActionPayload payload = GameActionPayload.snapshot(main);
        DatagramPacket packet = new DatagramPacket(payload.toBytes(), GameActionPayload.PACKET_SIZE, address, port);
        try {
            socket.send(packet);
            log.info("Packet sent");
        } catch (IOException e) {
            log.error("IOException");
        }
    }


    private void manageRequest(DatagramPacket request) {
        byte[] data = request.getData();
        int length = request.getLength();
        if (length == 0) {
            return;
        }

        if (length < Integer.BYTES) {
            return;
        }

        int typeCode = ByteBuffer.wrap(data, 0, Integer.BYTES)
                .order(ByteOrder.BIG_ENDIAN)
                .getInt();

        switch (typeCode) {
            case ClientManager.START_CODE -> clientManager.addClient(request);
            case ClientManager.END_CODE -> clientManager.disconnectClient(request);
            case GameUnitPayload.PACKET_TYPE -> applyActionToModel(GameUnitPayload.fromBytes(data, length));
        }

    }

    @Override
    public void run() {
        while (true) {
            if (!connected) connect();
            log.info("sending packet");
            sendMainAction(main);

            try {
                Thread.sleep(15, 500_000);
            } catch (InterruptedException e) {
                log.error("{} interrupted while sleeping", Thread.currentThread().getName());
            }
        }
    }

    public void applyActionToModel(GameUnitPayload payload) {
        GameUnit unit = LevelUnitPositions.findById(payload.id());
        if (unit == null) return;

        unit.setPosX(payload.posX());
        unit.setPosY(payload.posY());
        unit.setDirection(payload.direction());
        unit.setHealth(payload.health());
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
        log.info("Connection was Successful {}", connected);
    }
}
