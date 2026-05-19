package cz.cvut.fel.pjv.ServerClient.Server;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.ServerClient.Communication.ClientData;
import cz.cvut.fel.pjv.ServerClient.Communication.GameUnitPayload;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.States;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.DatagramPacket;
import java.net.DatagramSocket;

/**
 * Sends server-side game state updates to connected clients.
 * <p>
 * This class periodically broadcasts unit state snapshots to all connected
 * clients and sends pending confirmation requests when clients need to
 * acknowledge server-side events.
 */
public class ServerSend implements Runnable {
    private final DatagramSocket socket;
    private final Model model;
    private final ClientManager clientManager;
    private final byte[] buffer = new byte[1024];
    private boolean is_running = true;
    private final ServerClientCom com;
    private final UnitManager unitManager;

    private static final Logger log = LoggerFactory.getLogger(ServerSend.class);

    /**
     * Creates a server sender.
     *
     * @param model server-side game model
     * @param socket UDP socket used for sending packets
     * @param clientManager manager of connected clients
     * @param com server communication controller
     * @param unitManager unit manager containing active units
     */
    public ServerSend(Model model,
                      DatagramSocket socket,
                      ClientManager clientManager,
                      ServerClientCom com,
                      UnitManager unitManager) {
        this.com = com;
        this.model = model;
        this.socket = socket;
        this.clientManager = clientManager;
        this.unitManager = unitManager;
    }

    private void sendUnit(GameUnit unit) {
        if (unit == null) {
            return;
        }

        broadcast(GameUnitPayload.snapshot(unit).toBytes());
    }

    /**
     * Sends raw payload bytes to all connected clients.
     *
     * @param payload payload bytes to broadcast
     */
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
            unit = unitManager.findById(payload.id());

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

    /**
     * Runs the server sending loop.
     * <p>
     * The loop sends all active unit snapshots and pending confirmation
     * requests while the sender is running.
     */
    @Override
    public void run() {
        while (is_running) {
            send();
            handleConfirmRequests();

            try {
                Thread.sleep(3);
            } catch (InterruptedException e) {
                log.error("{} interrupted while sleeping", Thread.currentThread().getName());
            }
        }
    }

    /**
     * Sends snapshots of all active units to connected clients.
     */
    public void send() {
        for (GameUnit unit : unitManager.get()) {
            sendUnit(unit);
        }
        for (GameUnit player : model.getPlayers()) {
            sendUnit(player);
        }
    }

    /**
     * Sends pending confirmation requests to clients.
     * <p>
     * Confirmation requests are kept in {@link ServerClientCom} and are sent
     * repeatedly until the corresponding client confirms them.
     */
    public void handleConfirmRequests() {
        for (ClientData clientData : clientManager.getData()) {
            if (com.getRequests().containsKey(clientData)) {
                byte[] payload = com.getRequests().get(clientData).toBytes();
                DatagramPacket packet = new DatagramPacket(
                        payload,
                        payload.length,
                        clientData.clientAddress(),
                        clientData.clientPort()
                );

                try {
                    socket.send(packet);
                } catch (IOException e) {
                    log.info("Confirm request send failed");
                }
            }
        }
    }

    /**
     * Changes the running state of the server sender.
     *
     * @param is_running new running state
     */
    public void setIs_running(boolean is_running) {
        this.is_running = is_running;
    }
}
