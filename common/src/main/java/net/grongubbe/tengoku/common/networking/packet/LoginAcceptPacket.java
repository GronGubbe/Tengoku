package net.grongubbe.tengoku.common.networking.packet;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public record LoginAcceptPacket(int playerId) implements IPacket {
    public static final int ID = 4;

    public static LoginAcceptPacket read(DataInput in) throws IOException {
        return new LoginAcceptPacket(in.readInt());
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
