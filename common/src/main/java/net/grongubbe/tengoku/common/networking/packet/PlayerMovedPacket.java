package net.grongubbe.tengoku.common.networking.packet;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public record PlayerMovedPacket(int playerId, double x, double y, double z, float yaw, float pitch) implements IPacket {
    public static final int ID = 10;

    public static PlayerMovedPacket read(DataInput in) throws IOException {
        return new PlayerMovedPacket(in.readInt(), in.readDouble(), in.readDouble(), in.readDouble(), in.readFloat(), in.readFloat());
    }

    @Override
    public int id() {
        return ID;
    }

    @Override
    public void write(DataOutput out) throws IOException {
        out.writeInt(playerId);
        out.writeDouble(x);
        out.writeDouble(y);
        out.writeDouble(z);
        out.writeFloat(yaw);
        out.writeFloat(pitch);
    }
}
