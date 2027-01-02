package net.grongubbe.tengoku.client.networking;

import net.grongubbe.tengoku.common.networking.Connection;
import net.grongubbe.tengoku.common.networking.NetworkChannel;
import net.grongubbe.tengoku.common.networking.packet.IPacket;

import java.io.IOException;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ClientNetwork implements AutoCloseable {
    private final ExecutorService networkThreads = Executors.newVirtualThreadPerTaskExecutor();
    private NetworkChannel networkChannel;

    public void connect(String host, int port) throws IOException {
        Connection connection = new Connection(new Socket(host, port));
        networkChannel = new NetworkChannel(connection);
        networkChannel.start(networkThreads);
    }

    public void send(IPacket packet) {
        networkChannel.send(packet);
    }

    public IPacket poll() {
        return networkChannel.poll();
    }

    public void disconnect() {
        if (networkChannel != null) {
            networkChannel.close();
            networkChannel = null;
        }
    }

    public boolean isClosed() {
        return networkChannel == null || networkChannel.isClosed();
    }

    @Override
    public void close() {
        disconnect();
        networkThreads.close();
    }
}
