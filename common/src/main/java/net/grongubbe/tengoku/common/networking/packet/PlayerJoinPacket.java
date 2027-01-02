package net.grongubbe.tengoku.common.networking.packet;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public record PlayerJoinPacket(int playerId, String username) implements IPacket {
    public static final int ID = 6;

    public static PlayerJoinPacket read(DataInput in) throws IOException {
        return new PlayerJoinPacket(in.readInt(), in.readUTF());
    }

    @Override
    public int id() {
        return ID;
    }

    @Override
    public void write(DataOutput out) throws IOException {
        out.writeInt(playerId);
        out.writeUTF(username);
    }
}
