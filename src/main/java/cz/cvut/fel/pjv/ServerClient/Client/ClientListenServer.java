package cz.cvut.fel.pjv.ServerClient.Client;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.ServerClient.Server.ServerListen;
import cz.cvut.fel.pjv.ServerClient.Server.ClientManager;
import cz.cvut.fel.pjv.ServerClient.Communication.ConfirmRequest;
import cz.cvut.fel.pjv.ServerClient.Communication.GameUnitPayload;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.States;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class ClientListenServer implements Runnable{
    private static final Logger log = LoggerFactory.getLogger(ClientListenServer.class);
    private final DatagramSocket socket;
    private final Model model;
    private final GameUnit main;
    private final byte[] buffer = new byte[1024];
    private final InetAddress address;
    private final int port;
    private boolean is_running = true;
    private final ClientServerCom com;
    private final UnitManager unitManager;

    public ClientListenServer(int port, DatagramSocket socket, InetAddress address, Model model, GameUnit main, ClientServerCom com, UnitManager unitManager) {
        this.socket = socket;
        this.model = model;
        this.main = main;
        this.address = address;
        this.port = port;
        this.com = com;
        this.unitManager = unitManager;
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
            case GameUnitPayload.PACKET_TYPE -> applyGameUnitPayloadToModel(GameUnitPayload.fromBytes(data, length));
            case ConfirmRequest.PACKET_TYPE -> manageConfirm(request);
            case ClientManager.START_CODE -> {
                com.setConnected(true);
                log.info("Connect confirmed");
                getLevels();
                com.setReady(true);
            }
            default -> log.error("Unknow package type");
        }

    }

    public void applyGameUnitPayloadToModel(GameUnitPayload payload) {
        GameUnit unit = unitManager.findById(payload.id());
        if (unit == null) {
            log.error("Unknown unit Id: {}. Skipping", payload.id());
            return;
        }
//        log.info("Managing package");

        unit.setPosX(payload.posX());
        unit.setPosY(payload.posY());
        unit.setDirection(payload.direction());
        unit.setHealth(payload.health());
        States state = States.fromCode(payload.state());


        if (unit.getId() != main.getId()) {
            unit.state.prevState = unit.state.state;
            unit.state.setState(state);
            unit.setVx(payload.Vx());
            unit.setVy(payload.Vy());
        }
    }


    @Override
    public void run() {
        while (is_running) {
            listen();
        }
    }

    private void listen() {
        DatagramPacket request = new DatagramPacket(this.buffer, this.buffer.length);
        try {
            socket.receive(request);
            manageRequest(request);
        } catch (IOException e) {
            log.info("Timeout");
            is_running = false;
        }
    }

    private void manageConfirm(DatagramPacket request) {
        ConfirmRequest confirmRequest = ConfirmRequest.fromBytes(request.getData(), request.getLength());
        if (confirmRequest.requestType() == ConfirmRequest.ROOM_INIT) {
            model.initRoom(confirmRequest.option());
        }

        try {
            socket.send(request);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void getLevels() {
        try (PrintWriter printWriter = new PrintWriter(model.LEVEL_SAVE_FILE_PATH)) {

            boolean is_listening = true;
            int previousSequenceNumber = -1;
            while (is_listening) {
                // Correct way to wrap the received data
                DatagramPacket request = new DatagramPacket(this.buffer, this.buffer.length);
                socket.receive(request);

                // Use request.getOffset() and request.getLength()!
                ByteArrayInputStream bais = new ByteArrayInputStream(
                        request.getData(),
                        request.getOffset(),
                        request.getLength()
                );
                DataInputStream dis = new DataInputStream(bais);

                int packetType = dis.readInt();

                if (packetType == ServerListen.LEVEL_END_PACKET) {
                    is_listening = false;
                    log.info("levels got!");
                }
                else if (packetType == ServerListen.LEVEL_DATA_PACKET) {
                    previousSequenceNumber = handleLevelDataPacket(dis, printWriter, previousSequenceNumber);
                }
            }


        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private int handleLevelDataPacket(DataInputStream dis,
                                      PrintWriter printWriter,
                                      int previousSequenceNumber) throws IOException {
        int sequenceNumber = dis.readInt();
        String line = dis.readUTF();
        if (sequenceNumber < previousSequenceNumber) {
            log.info(
                    "Skipping out-of-order level packet. Sequence: {}, previous: {}",
                    sequenceNumber,
                    previousSequenceNumber
            );
            return previousSequenceNumber;
        }

        log.info("Received line: " + line); // Debug: Is data actually arriving?
        printWriter.println(line);
        printWriter.flush(); // Force write to disk
        return sequenceNumber;
    }
}
