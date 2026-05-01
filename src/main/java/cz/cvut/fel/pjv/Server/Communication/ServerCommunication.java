package cz.cvut.fel.pjv.Server.Communication;

import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.units.States;
import cz.cvut.fel.pjv.impl.unit.utils.LevelUnitPositions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;

public class ServerCommunication implements Runnable{
    private final DatagramSocket socket;
    private final ClientManager clientManager = new ClientManager();
    private final byte[] buffer = new byte[1024];

    private static final String unitData = "UnitData";
    enum unitPackage {
        Id(0),
        posX(1),
        posY(2),
        HealthInc(3),
        State(4),
        ;
        private final int code;
        unitPackage(int code) { this.code = code; }
        public int code() { return code; }
    }

    private static final Logger log = LoggerFactory.getLogger(ServerCommunication.class);

    public ServerCommunication(int port) {
        try {
            this.socket = new DatagramSocket(port);
        } catch (SocketException e) {
            throw new RuntimeException(e);
        }
    }

    public void sendUnitPosition(GameUnit main) {

    }

    public void sendUnitPosition(GameUnit[] enemies) {

    }

    public void setUnitData(String[] data) {
        int[] unitData = new int[4];
        GameUnit unit = null;
        try {
            for (int i = 0; i < 4; i++) {
                unitData[i] = Integer.parseInt(data[i]);
            }
            unit = LevelUnitPositions.findById(unitData[unitPackage.Id.code]);
            if (unit == null) {
                return;
            }
            unit.setPosX(unitData[unitPackage.posX.code]);
            unit.setPosY(unitData[unitPackage.posY.code]);
            unit.incrementHealthBy(unitData[unitPackage.HealthInc.code]);
            unit.state.setState(States.valueOf(data[unitPackage.State.code]));
        } catch (NumberFormatException e) {
            log.error("Package info corrupted, skipping\n");
        }
    }


    private void manageRequest(DatagramPacket request) {
        String[] data = new String(request.getData(), 0, request.getLength()).split("\n");
        if (data.length <= 5) return; // data corrupted, skipping
        String type = data[0];
        switch (type) {
            case ClientManager.StartCode -> clientManager.addClient(request);
            case ClientManager.EndCode -> clientManager.disconnectClient(request);
            case unitData -> setUnitData(data);

        }

    }

    @Override
    public void run() {
        DatagramPacket request = new DatagramPacket(this.buffer, this.buffer.length);
        try {
            socket.receive(request);
        } catch (IOException e) {
            log.error("Waiting too long for data {}", e.getMessage());
        }




        try {
            Thread.sleep(30);
        } catch (InterruptedException e) {
            log.error("{} interrupted while sleeping", Thread.currentThread().getName());
        }
    }
}
