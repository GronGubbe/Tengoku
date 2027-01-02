package net.grongubbe.tengoku.common.networking.packet;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public record LoginRequestPacket(String username, int protocolVersion) implements IPacket {
    public static final int ID = 3;

    public static LoginRequestPacket read(DataInput in) throws IOException {
        return new LoginRequestPacket(in.readUTF(), in.readInt());
    }

    @Override
    public int id() {
        return ID;
    }

    @Override
    public void write(DataOutput out) throws IOException {
        out.writeUTF(username);
        out.writeInt(protocolVersion);
    }
}
