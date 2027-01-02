package net.grongubbe.tengoku.server;

import net.grongubbe.tengoku.common.networking.NetworkChannel;
import net.grongubbe.tengoku.common.networking.packet.IPacket;

public record RemoteClient(int id, String username, NetworkChannel networkChannel) {
    public void send(IPacket packet) {
        networkChannel.send(packet);
    }

    public IPacket poll() {
        return networkChannel.poll();
    }

    public boolean isClosed() {
        return networkChannel.isClosed();
    }

    public void disconnect() {
        networkChannel.close();
    }
}