package cz.cvut.fel.pjv.ServerClient.Communication;

import java.net.InetAddress;

public record ClientData(InetAddress clientAddress, int clientPort) {
    @Override
    public InetAddress clientAddress() {
        return clientAddress;
    }

    @Override
    public int clientPort() {
        return clientPort;
    }

}