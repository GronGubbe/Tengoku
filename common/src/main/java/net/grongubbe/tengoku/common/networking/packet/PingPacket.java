package net.grongubbe.tengoku.common.networking.packet;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public record PingPacket(long sentAtNanos) implements IPacket {
    public static final int ID = 1;

    public static PingPacket read(DataInput in) throws IOException {
        return new PingPacket(in.readLong());
    }

    @Override
    public int id() {
        return ID;
    }

    @Override
    public void write(DataOutput out) throws IOException {
        out.writeLong(sentAtNanos);
    }
}
