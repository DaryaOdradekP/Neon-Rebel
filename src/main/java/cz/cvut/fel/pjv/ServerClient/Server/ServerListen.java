package cz.cvut.fel.pjv.ServerClient.Server;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.ServerClient.Communication.*;
import cz.cvut.fel.pjv.ServerClient.GameModel;
import cz.cvut.fel.pjv.impl.Interactables.Door;
import cz.cvut.fel.pjv.impl.Interactables.Interactable;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.States;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.xml.crypto.Data;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class ServerListen implements Runnable{
    private final DatagramSocket socket;
    private final Model model;
    private final ClientManager clientManager;
    private final byte[] buffer = new byte[1024];
    private boolean is_running = true;
    private final ServerClientCom com;

    private static final Logger log = LoggerFactory.getLogger(ServerListen.class);

    public ServerListen(Model model,  DatagramSocket socket, ClientManager clientManager, ServerClientCom com) {
        this.com = com;
        this.socket = socket;
        this.model = model;
        this.clientManager = clientManager;
    }


    private void manageRequest(DatagramPacket request) {
        byte[] data = request.getData();
        int length = request.getLength();
        if (length == 0) {
            log.error("Len is zero");
            return;
        }

        if (length < Integer.BYTES) {
            log.error("Len is less then 4");
            return;
        }

        int typeCode = ByteBuffer.wrap(data, 0, Integer.BYTES)
                .order(ByteOrder.BIG_ENDIAN)
                .getInt();

        switch (typeCode) {
            case ClientManager.START_CODE -> {
                clientManager.addClient(request);
                try {
                    socket.send(request);
                } catch (IOException e) {
                    log.error(e.getMessage());
                }
            }
            case ClientManager.END_CODE -> clientManager.disconnectClient(request);
            case GameActionPayload.PACKET_TYPE -> applyActionToModel(GameActionPayload.fromBytes(data, length));
            case InteractionRequest.PACKET_TYPE -> applyInteractionRequest(InteractionRequest.fromBytes(data, length));
            case ConfirmRequest.PACKET_TYPE -> applyConfirmRequest(new ClientData(request.getAddress(), request.getPort()));
            default -> log.error("unknown package type {}", typeCode);
        }

    }

    @Override
    public void run() {
        while (is_running) {
            DatagramPacket request = new DatagramPacket(this.buffer, this.buffer.length);
            try {
                socket.receive(request);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
//            log.info("Package received. Managing");
            manageRequest(request);
//            try {
//                Thread.sleep(3);
//            } catch (InterruptedException e) {
//                log.error("{} interrupted while sleeping", Thread.currentThread().getName());
//            }
        }
    }

    public void applyActionToModel(GameActionPayload payload) {
        GameUnit unit = LevelUnitPositions.findById(payload.Id());
        if (unit == null) {
            log.error("Got a Action payload with a nonexistent unit Id. Skipping packet");
            return;
        }
//        log.info("Package received applying data {}, {}, {}", payload.vX(), payload.vY(), payload.direction());
        unit.setVx(payload.vX());
        unit.setVy(payload.vY());
        unit.setDirection(payload.direction());
        if (payload.Shooting()) {
            unit.onAttack();
        }
    }

    public void applyInteractionRequest(InteractionRequest payload) {
        GameUnit unit = LevelUnitPositions.findById(payload.Id());
        if (unit == null) {
            log.error("Got a Action payload with a nonexistent unit Id. Skipping packet");
            return;
        }
        Interactable interactable =  model.interact(unit);
        if (interactable instanceof Door door) {
            ConfirmRequest request = new ConfirmRequest(ConfirmRequest.ROOM_INIT, door.getName());
            com.putConfirmRequest(request);
        }
    }

    public void applyConfirmRequest(ClientData clientData) {
        com.removeConfirmRequest(clientData);
    }

    public void setIs_running(boolean is_running) {
        this.is_running = is_running;
    }
}
