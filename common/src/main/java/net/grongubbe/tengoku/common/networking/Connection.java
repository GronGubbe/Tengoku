package net.grongubbe.tengoku.common.networking;

import net.grongubbe.tengoku.common.networking.packet.IPacket;
import net.grongubbe.tengoku.common.networking.packet.Packets;

import java.io.*;
import java.net.Socket;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public final class Connection implements AutoCloseable {
    private final Socket socket;
    private final DataInputStream in;
    private final DataOutputStream out;

    public Connection(Socket socket) throws IOException {
        this.socket = socket;
        socket.setTcpNoDelay(true);
        in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
        out = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
    }

    public void send(IPacket packet) throws IOException {
        out.writeByte(packet.id());
        packet.write(out);
        out.flush();
    }

    public IPacket receive() throws IOException {
        return Packets.read(in.readUnsignedByte(), in);
    }

    public Socket getSocket() {
        return socket;
    }

    public void close() throws IOException {
        socket.close();
    }
}
