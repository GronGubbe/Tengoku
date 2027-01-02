package net.grongubbe.tengoku.common.networking.packet;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public record PongPacket(long sentAtNanos) implements IPacket {
    public static final int ID = 2;

    public static PongPacket read(DataInput in) throws IOException {
        return new PongPacket(in.readLong());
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
