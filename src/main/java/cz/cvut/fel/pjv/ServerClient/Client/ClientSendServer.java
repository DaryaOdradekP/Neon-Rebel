package cz.cvut.fel.pjv.ServerClient.Client;

import cz.cvut.fel.pjv.ServerClient.Communication.*;
import cz.cvut.fel.pjv.ServerClient.GameModel;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class ClientSendServer implements Runnable{
    private final DatagramSocket socket;
    private final GameModel model;
    private final GameUnit main;
    private final byte[] buffer = new byte[1024];
    private final InetAddress address;
    private final int port;
    private boolean is_running = true;

    private static final Logger log = LoggerFactory.getLogger(ClientSendServer.class);

    public ClientSendServer(int port, DatagramSocket socket, InetAddress address, GameModel model, GameUnit main) {
        this.socket = socket;
        this.model = model;
        this.main = main;
        this.address = address;
        this.port = port;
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



    @Override
    public void run() {
        while (is_running) {
//            log.info("sending packet");
            sendMainAction(main);

            try {
                Thread.sleep(15, 500_000);
            } catch (InterruptedException e) {
                log.error("{} interrupted while sleeping", Thread.currentThread().getName());
            }
        }
    }

    public void setIs_running(boolean is_running) {
        this.is_running = is_running;
    }
}
