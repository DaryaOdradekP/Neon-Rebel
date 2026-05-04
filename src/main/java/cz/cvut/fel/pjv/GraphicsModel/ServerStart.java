package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.ServerClient.Server.ServerNetworking;

public class ServerStart {
    public static void main() {
        ServerNetworking serverNetworking = new ServerNetworking(9876);
        serverNetworking.host();
    }
}
