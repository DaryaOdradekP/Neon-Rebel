package cz.cvut.fel.pjv.ServerClient.Server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * TCP server used to send the level file to clients.
 * <p>
 * The server listens on the configured port and starts a separate daemon
 * thread for each client that requests the level file.
 */
public class LevelFileServer implements Runnable {
    private static final Logger log = LoggerFactory.getLogger(LevelFileServer.class);

    private final int port;
    private final Path levelFilePath;
    private boolean isRunning = true;

    /**
     * Creates a level file server.
     *
     * @param port TCP port used for file transfer
     * @param levelFilePath path to the level file that should be sent to clients
     */
    public LevelFileServer(int port, String levelFilePath) {
        this.port = port;
        this.levelFilePath = Path.of(levelFilePath);
    }

    /**
     * Runs the TCP server loop.
     * <p>
     * The method accepts incoming client connections and sends the configured
     * level file to each connected client.
     */
    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (isRunning) {
                Socket clientSocket = serverSocket.accept();
                Thread transferThread = new Thread(() -> sendLevelFile(clientSocket));
                transferThread.setDaemon(true);
                transferThread.start();
            }
        } catch (IOException e) {
            log.error("Level file TCP server failed on port {}", port, e);
        }
    }

    private void sendLevelFile(Socket clientSocket) {
        try (Socket socket = clientSocket;
             InputStream fileInput = new BufferedInputStream(Files.newInputStream(levelFilePath));
             DataOutputStream output = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()))) {

            output.writeLong(Files.size(levelFilePath));
            fileInput.transferTo(output);
            output.flush();

            log.info("Sent level file {} to {}", levelFilePath, socket.getRemoteSocketAddress());
        } catch (IOException e) {
            log.error("Unable to send level file {}", levelFilePath, e);
        }
    }

    /**
     * Changes the running state of the level file server.
     *
     * @param running new running state
     */
    public void setRunning(boolean running) {
        isRunning = running;
    }
}
