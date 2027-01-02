package net.grongubbe.tengoku.server;

import net.grongubbe.tengoku.common.networking.Connection;
import net.grongubbe.tengoku.common.networking.NetworkChannel;
import net.grongubbe.tengoku.common.networking.Protocol;
import net.grongubbe.tengoku.common.networking.packet.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.EOFException;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class Server implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger(Server.class);

    private final ServerSocket serverSocket;

    private final ExecutorService networkThreads = Executors.newVirtualThreadPerTaskExecutor();

    private final Queue<RemoteClient> joining = new ConcurrentLinkedQueue<>();

    private final Map<Integer, RemoteClient> clients = new ConcurrentHashMap<>();
    private final Set<String> names = ConcurrentHashMap.newKeySet();

    private final ScheduledExecutorService tickScheduler = Executors.newSingleThreadScheduledExecutor();

    private final AtomicInteger nextPlayerId = new AtomicInteger(1);

    public Server(int port) throws IOException {
        serverSocket = new ServerSocket(port);
    }

    public void run() throws IOException {
        tickScheduler.scheduleAtFixedRate(() -> {
            try {
                tick();
            } catch (RuntimeException e) {
                LOGGER.error("Unexpected error during server tick", e);
            }
        }, 0, 50, TimeUnit.MILLISECONDS);

        try {
            while (!serverSocket.isClosed()) {
                Socket socket = serverSocket.accept();
                Connection connection;

                try {
                    connection = new Connection(socket);
                } catch (IOException e) {
                    LOGGER.warn("Failed to set up connection: {}", socket.getRemoteSocketAddress(), e);

                    try {
                        socket.close();
                    } catch (IOException closeError) {
                        LOGGER.warn("Failed to close socket", closeError);
                    }

                    continue;
                }

                networkThreads.submit(() -> handleClient(connection));
            }
        } catch (SocketException e) {
            if (!serverSocket.isClosed()) {
                throw e;
            }
        }
    }

    private void tick() {
        RemoteClient newcomer;
        while ((newcomer = joining.poll()) != null) {
            if (newcomer.isClosed()) {
                names.remove(newcomer.username());
                continue;
            }

            List<Integer> ids = new ArrayList<>();
            List<String> usernames = new ArrayList<>();

            for (RemoteClient remoteClient : clients.values()) {
                remoteClient.send(new PlayerJoinPacket(newcomer.id(), newcomer.username()));

                ids.add(remoteClient.id());
                usernames.add(remoteClient.username());
            }

            if (!ids.isEmpty()) {
                newcomer.send(new PlayerListPacket(ids.size(), ids.stream().mapToInt(Integer::intValue).toArray(), usernames));
            }

            clients.put(newcomer.id(), newcomer);

            LOGGER.info("'{}' (id {}) logged in", newcomer.username(), newcomer.id());
        }

        for (RemoteClient remoteClient : clients.values()) {
            if (remoteClient.isClosed()) {
                clients.remove(remoteClient.id());
                names.remove(remoteClient.username());

                LOGGER.info("{} (id {}) disconnected", remoteClient.username(), remoteClient.id());

                for (RemoteClient client : clients.values()) {
                    client.send(new PlayerLeavePacket(remoteClient.id()));
                }

                continue;
            }

            try {
                IPacket packet;
                while ((packet = remoteClient.poll()) != null) {
                    handlePacket(remoteClient, packet);
                }
            } catch (RuntimeException e) {
                LOGGER.warn("Kicking {} (id {})", remoteClient.username(), remoteClient.id(), e);
                remoteClient.disconnect();
            }
        }
    }

    private void handlePacket(RemoteClient remoteClient, IPacket packet) {
        switch (packet) {
            case PingPacket pingPacket -> {
                LOGGER.info("Received ping packet from {} (id {})", remoteClient.username(), remoteClient.id());
                remoteClient.send(new PongPacket(pingPacket.sentAtNanos()));
            }
            case PlayerMovePacket movePacket -> {
                for (RemoteClient client : clients.values()) {
                    client.send(new PlayerMovedPacket(remoteClient.id(), movePacket.x(), movePacket.y(), movePacket.z(), movePacket.yaw(), movePacket.pitch()));
                }
            }
            default -> throw new IllegalStateException("Unexpected packet: " + packet.getClass() + " from " + remoteClient.username() + " (id " + remoteClient.id() + ")");
        }
    }

    private void handleClient(Connection connection) {
        Socket socket = connection.getSocket();
        LOGGER.info("Client connected: {}", socket.getRemoteSocketAddress());
        RemoteClient client = null;

        try {
            client = login(connection);
        } catch (EOFException e) {
            LOGGER.info("Client disconnected: {}", socket.getRemoteSocketAddress());
        } catch (IOException e) {
            LOGGER.error("Error while handling client: {}", socket.getRemoteSocketAddress(), e);
        } catch (RuntimeException e) {
            LOGGER.error("Unexpected error for client: {}", socket.getRemoteSocketAddress(), e);
        } finally {
            if (client == null) {
                try {
                    connection.close();
                } catch (IOException e) {
                    LOGGER.warn("Failed to close a connection", e);
                }
            }
        }
    }

    private RemoteClient login(Connection connection) throws IOException {
        connection.getSocket().setSoTimeout(5000);

        if (!(connection.receive() instanceof LoginRequestPacket request)) {
            throw new IOException("Expected a login request");
        }

        connection.getSocket().setSoTimeout(0);

        if (request.protocolVersion() != Protocol.VERSION) {
            connection.send(new LoginDeniedPacket("Wrong protocol version. Expected " + Protocol.VERSION + " got " + request.protocolVersion()));
            return null;
        }

        LOGGER.info("Login request: '{}', version {}", request.username(), request.protocolVersion());

        if (names.size() >= 1024) {
            connection.send(new LoginDeniedPacket("Server is full"));
            return null;
        }

        if (!names.add(request.username())) {
            connection.send(new LoginDeniedPacket("Name already in use"));
            return null;
        }

        try {
            int playerId = nextPlayerId.getAndIncrement();

            NetworkChannel networkChannel = new NetworkChannel(connection);
            networkChannel.start(networkThreads);
            RemoteClient client = new RemoteClient(playerId, request.username(), networkChannel);

            client.send(new LoginAcceptPacket(playerId));

            joining.add(client);

            return client;
        } catch (RuntimeException e) {
            names.remove(request.username());
            throw e;
        }
    }

    @Override
    public void close() throws IOException {
        serverSocket.close();

        tickScheduler.close();

        for (RemoteClient client : joining) {
            client.disconnect();
        }

        for (RemoteClient client : clients.values()) {
            client.disconnect();
        }

        networkThreads.close();
    }
}