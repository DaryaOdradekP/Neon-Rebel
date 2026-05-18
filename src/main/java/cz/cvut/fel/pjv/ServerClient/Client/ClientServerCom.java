package cz.cvut.fel.pjv.ServerClient.Client;

import cz.cvut.fel.pjv.GraphicsModel.Model;
import cz.cvut.fel.pjv.ServerClient.Server.ClientManager;
import cz.cvut.fel.pjv.ServerClient.Communication.InteractionRequest;
import cz.cvut.fel.pjv.ServerClient.Communication.Payload;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import cz.cvut.fel.pjv.impl.unit.utils.UnitManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.ConnectException;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedList;

/**
 * Handles client-side communication with the multiplayer server.
 * <p>
 * This class manages UDP communication for gameplay packets and interaction
 * requests. It also downloads the level file from the server over TCP and
 * starts separate sender and receiver threads.
 */
public class ClientServerCom {
    private final DatagramSocket socket;
    private final InetAddress address;
    private final ClientSendServer sender;
    private final ClientListenServer receiver;
    private final Model model;
    private final int port;
    private final GameUnit main;
    private volatile boolean connected = false;
    private volatile boolean ready = false;
    private final LinkedList<Payload> queue = new LinkedList<>();

    private static final Logger log = LoggerFactory.getLogger(ClientServerCom.class);

    /**
     * Creates client communication for the given server.
     *
     * @param hostname server hostname or IP address
     * @param gameModel client-side game model
     * @param main main player unit controlled by this client
     * @param port server port
     * @param unitManager unit manager used by the receiver to update units
     */
    public ClientServerCom(String hostname, Model gameModel, GameUnit main, int port, UnitManager unitManager) {
        this.port = port;
        this.main = main;
        this.model = gameModel;

        try {
            this.socket = new DatagramSocket();
            address = InetAddress.getByName(hostname);
            sender = new ClientSendServer(port, socket, address, gameModel, main, this);
            receiver = new ClientListenServer(port, socket, address, gameModel, main, this, unitManager);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Starts background sender and receiver threads.
     */
    public void start() {
        Thread toServer = new Thread(sender);
        Thread fromServer = new Thread(receiver);

        toServer.setDaemon(true);
        fromServer.setDaemon(true);

        toServer.start();
        fromServer.start();
    }

    /**
     * Sends connection requests until the server confirms the client connection.
     * <p>
     * The connection handshake uses {@link ClientManager#START_CODE}.
     */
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
                        .getInt() == ClientManager.START_CODE) {
                    connected = true;
                } else {
                    log.error("Server reply isn't what was anticipated. Connection failed");
                }
            } catch (IOException e) {
                log.error(e.getMessage());
            }
        }

        log.info("Connection was Successful");
    }

    /**
     * Sends an interaction request for the main player to the server.
     */
    public void sendInterRequest() {
        InteractionRequest serverRequest = new InteractionRequest(main.getId());
        byte[] buffer = serverRequest.toBytes();

        try {
            socket.send(new DatagramPacket(buffer, buffer.length, address, port));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Downloads the level file from the server over TCP.
     * <p>
     * The file is first downloaded to a temporary file and then moved to the
     * level save path used by the model. The method retries several times if
     * the TCP server is not ready yet.
     */
    public void downloadLevels() {
        Path targetPath = Path.of(modelLevelSavePath());
        Path tempPath = Path.of(modelLevelSavePath() + ".tmp");

        IOException lastException = null;

        for (int attempt = 0; attempt < 5; attempt++) {
            try {
                downloadLevelsOnce(tempPath);
                replaceLevelFile(tempPath, targetPath);
                return;
            } catch (ConnectException e) {
                lastException = e;
                sleepBeforeRetry();
            } catch (IOException e) {
                throw new RuntimeException("Failed to download level file over TCP", e);
            }
        }

        throw new RuntimeException("Failed to connect to level file TCP server", lastException);
    }

    /**
     * Sets whether the client is connected to the server.
     *
     * @param connected new connection state
     */
    public void setConnected(boolean connected) {
        this.connected = connected;
    }

    /**
     * Returns whether the client is connected to the server.
     *
     * @return {@code true} if connected
     */
    public boolean isConnected() {
        return connected;
    }

    /**
     * Adds a payload to the sending queue if it is not already present.
     *
     * @param data payload to send
     */
    public void addToQueue(Payload data) {
        if (!queue.contains(data)) {
            queue.add(data);
        }
    }

    /**
     * Returns the queue of payloads waiting to be sent.
     *
     * @return payload sending queue
     */
    public LinkedList<Payload> getQueue() {
        return queue;
    }

    /**
     * Returns whether the client is ready for multiplayer gameplay.
     *
     * @return {@code true} if ready
     */
    public boolean isReady() {
        return ready;
    }

    /**
     * Sets whether the client is ready for multiplayer gameplay.
     *
     * @param ready new ready state
     */
    public void setReady(boolean ready) {
        this.ready = ready;
    }

    /**
     * Stops client networking and closes the UDP socket.
     */
    public void stop() {
        sender.setIs_running(false);
        receiver.setIs_running(false);
        socket.close();
    }

    private void downloadLevelsOnce(Path tempPath) throws IOException {
        try (Socket tcpSocket = new Socket(address, port);
             DataInputStream input = new DataInputStream(new BufferedInputStream(tcpSocket.getInputStream()));
             OutputStream output = new BufferedOutputStream(Files.newOutputStream(tempPath))) {

            long remainingBytes = input.readLong();
            byte[] buffer = new byte[8192];

            while (remainingBytes > 0) {
                int bytesRead = input.read(buffer, 0, (int) Math.min(buffer.length, remainingBytes));

                if (bytesRead == -1) {
                    throw new EOFException("Level file transfer ended before all bytes were received");
                }

                output.write(buffer, 0, bytesRead);
                remainingBytes -= bytesRead;
            }
        }
    }

    private void replaceLevelFile(Path tempPath, Path targetPath) throws IOException {
        Files.move(tempPath, targetPath, StandardCopyOption.REPLACE_EXISTING);
        log.info("Level file downloaded to {}", targetPath);
    }

    private void sleepBeforeRetry() {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private String modelLevelSavePath() {
        return model.LEVEL_SAVE_FILE_PATH;
    }
}
