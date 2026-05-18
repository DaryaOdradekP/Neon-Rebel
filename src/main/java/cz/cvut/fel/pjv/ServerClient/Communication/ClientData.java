package cz.cvut.fel.pjv.ServerClient.Communication;

import java.net.InetAddress;

/**
 * Stores network address information of a connected client.
 * <p>
 * This record is used by the server to identify where packets should be sent.
 *
 * @param clientAddress client IP address
 * @param clientPort client UDP port
 */
public record ClientData(InetAddress clientAddress, int clientPort) {
}
