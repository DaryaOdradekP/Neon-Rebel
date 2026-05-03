package cz.cvut.fel.pjv.Server.Communication;

import cz.cvut.fel.pjv.Server.GameModel;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.States;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class ServerCommunication implements Runnable{
    private final DatagramSocket socket;
    private final GameModel model;
    private final ClientManager clientManager = new ClientManager();
    private final byte[] buffer = new byte[1024];

    private static final Logger log = LoggerFactory.getLogger(ServerCommunication.class);

    public ServerCommunication(int port, GameModel model) {
        try {
            this.socket = new DatagramSocket(port);
            this.model = model;
        } catch (SocketException e) {
            throw new RuntimeException(e);
        }
    }

    private void sendUnit(GameUnit unit) {
        if (unit == null) {
            return;
        }

        broadcast(GameUnitPayload.snapshot(unit).toBytes());
    }

    public void broadcast(byte[] payload) {
        if (payload == null || payload.length == 0) {
            return;
        }

        for (ClientData client : clientManager.getData()) {
            DatagramPacket packet = new DatagramPacket(
                    payload,
                    payload.length,
                    client.clientAddress(),
                    client.clientPort()
            );
            try {
                socket.send(packet);
            } catch (IOException e) {
                log.error("Unable to send unit payload to {}:{}", client.clientAddress(), client.clientPort(), e);
            }
        }
    }

    private void setUnitData(GameUnitPayload payload) {
        GameUnit unit;
        try {
            unit = LevelUnitPositions.findById(payload.id());
            if (unit == null) {
                return;
            }
            unit.setPosX(payload.posX());
            unit.setPosY(payload.posY());
            unit.setHealth(payload.health());


            unit.state.setState(States.fromCode(payload.stateCode()));
            unit.setDirection(payload.direction());
        } catch (IllegalArgumentException e) {
            log.error("Package info corrupted, skipping {}", e.toString());
        }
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
            default -> log.error("unknown package type {}", typeCode);
        }

    }

    @Override
    public void run() {
        while (true) {
            DatagramPacket request = new DatagramPacket(this.buffer, this.buffer.length);
            try {
                socket.receive(request);
                log.info("Package received. Managing");
                manageRequest(request);
            } catch (IOException e) {
                log.error("Waiting too long for data {}", e.getMessage());
            }
            try {
                Thread.sleep(15, 500_000);
            } catch (InterruptedException e) {
                log.error("{} interrupted while sleeping", Thread.currentThread().getName());
            }
        }
    }

    public void applyActionToModel(GameActionPayload payload) {
        GameUnit unit = LevelUnitPositions.findById(payload.Id());
        if (unit == null) {
            log.error("Got a Action payload with a nonexistent unit Id. Skipping packet");
            return;
        }
        log.info("Package received applying data {}, {}, {}", payload.vX(), payload.vY(), payload.direction());
        unit.setVx(payload.vX());
        unit.setVy(payload.vY());
        unit.setDirection(payload.direction());
    }
}
