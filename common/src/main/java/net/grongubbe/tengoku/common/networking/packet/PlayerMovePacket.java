package net.grongubbe.tengoku.common.networking.packet;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public record PlayerMovePacket(double x, double y, double z, float yaw, float pitch) implements IPacket {
    public static final int ID = 9;

    public static PlayerMovePacket read(DataInput in) throws IOException {
        return new PlayerMovePacket(in.readDouble(), in.readDouble(), in.readDouble(), in.readFloat(), in.readFloat());
    }

    @Override
    public int id() {
        return ID;
    }

    @Override
    public void write(DataOutput out) throws IOException {
        out.writeDouble(x);
        out.writeDouble(y);
        out.writeDouble(z);
        out.writeFloat(yaw);
        out.writeFloat(pitch);
    }
}
