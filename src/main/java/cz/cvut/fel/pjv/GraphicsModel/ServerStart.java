package cz.cvut.fel.pjv.GraphicsModel;

import cz.cvut.fel.pjv.ServerClient.Server.ServerNetworking;

/**
 * Entry point for starting the multiplayer server.
 * <p>
 * This class creates server networking on the default port and starts hosting
 * the multiplayer game.
 */
public class ServerStart {

    /**
     * Starts the multiplayer server.
     */
    public static void main() {
        ServerNetworking serverNetworking = new ServerNetworking(9876);
        serverNetworking.host();
    }
}
