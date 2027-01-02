package net.grongubbe.tengoku.client.networking;

import net.grongubbe.tengoku.common.networking.Protocol;
import net.grongubbe.tengoku.common.networking.packet.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Client implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger(Client.class);
    private final ClientNetwork network = new ClientNetwork();

    private ClientState state = ClientState.DISCONNECTED;

    private String username;
    private int playerId = -1;

    private final Map<Integer, RemotePlayer> players = new HashMap<>();

    public void connect(String host, int port, String username) throws IOException {
        if (state != ClientState.DISCONNECTED) {
            throw new IllegalStateException("Client is already connected");
        }

        state = ClientState.CONNECTING;

        try {
            network.connect(host, port);
        } catch (IOException e) {
            state = ClientState.DISCONNECTED;
            throw e;
        }

        this.username = username;

        network.send(new LoginRequestPacket(username, Protocol.VERSION));

        state = ClientState.LOGGING_IN;
    }

    public void update() {
        if (state == ClientState.DISCONNECTED) {
            return;
        }

        IPacket packet;
        while ((packet = network.poll()) != null) {
            handlePacket(packet);
        }

        if (network.isClosed()) {
            disconnect();
        }
    }

    private void handlePacket(IPacket packet) {
        switch (packet) {
            case LoginAcceptPacket acceptPacket -> {
                playerId = acceptPacket.playerId();
                state = ClientState.CONNECTED;
                LOGGER.info("Logged in as '{}' (id {})", username, playerId);
            }
            case LoginDeniedPacket deniedPacket -> {
                LOGGER.warn("Login denied: {}", deniedPacket.reason());
                disconnect();
            }
            case PlayerJoinPacket joinPacket -> {
                players.put(joinPacket.playerId(), new RemotePlayer(joinPacket.username()));
                LOGGER.info("'{}' (id {}) joined", joinPacket.username(), joinPacket.playerId());
            }
            case PlayerLeavePacket leavePacket -> {
                RemotePlayer player = players.remove(leavePacket.playerId());

                if (player != null) {
                    LOGGER.info("'{}' (id {}) left", player.getName(), leavePacket.playerId());
                } else {
                    LOGGER.warn("Received leave packet for unknown player (id {})", leavePacket.playerId());
                }
            }
            case PlayerListPacket listPacket -> {
                LOGGER.info("Received player list ({} players)", listPacket.playerCount());

                players.clear();
                for (int i = 0; i < listPacket.playerCount(); i++) {
                    players.put(listPacket.ids()[i], new RemotePlayer(listPacket.usernames().get(i)));
                }
            }
            case PlayerMovedPacket movedPacket -> {
                RemotePlayer player = players.get(movedPacket.playerId());

                if (player != null) {
                    player.update(movedPacket.x(), movedPacket.y(), movedPacket.z(), movedPacket.yaw(), movedPacket.pitch());
                }
            }
            default -> LOGGER.warn("Unexpected packet: {}", packet);
        }
    }

    public void sendPosition(double x, double y, double z, float yaw, float pitch) {
        if (state != ClientState.CONNECTED) {
            return;
        }

        network.send(new PlayerMovePacket(x, y, z, yaw, pitch));
    }

    public Map<Integer, RemotePlayer> getPlayers() {
        return Collections.unmodifiableMap(players);
    }

    public void disconnect() {
        network.disconnect();
        state = ClientState.DISCONNECTED;
        playerId = -1;
        players.clear();
    }

    public boolean isDisconnected() {
        return state == ClientState.DISCONNECTED;
    }

    @Override
    public void close() {
        disconnect();
        network.close();
    }

    private enum ClientState {
        DISCONNECTED,
        CONNECTING,
        LOGGING_IN,
        CONNECTED
    }
}
