package net.grongubbe.tengoku.common.networking.packet;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public record LoginDeniedPacket(String reason) implements IPacket {
    public static final int ID = 5;

    public static LoginDeniedPacket read(DataInput in) throws IOException {
        return new LoginDeniedPacket(in.readUTF());
    }

    @Override
    public int id() {
        return ID;
    }

    @Override
    public void write(DataOutput out) throws IOException {
        out.writeUTF(reason);
    }
}
