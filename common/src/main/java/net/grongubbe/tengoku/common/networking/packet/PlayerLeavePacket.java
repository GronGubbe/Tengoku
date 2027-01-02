package net.grongubbe.tengoku.common.networking.packet;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public record PlayerLeavePacket(int playerId) implements IPacket {
    public static final int ID = 7;

    public static PlayerLeavePacket read(DataInput in) throws IOException {
        return new PlayerLeavePacket(in.readInt());
    }

    @Override
    public int id() {
        return ID;
    }

    @Override
    public void write(DataOutput out) throws IOException {
        out.writeInt(playerId);
    }
}
