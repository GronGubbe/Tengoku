package net.grongubbe.tengoku.common.networking.packet;

import java.io.DataOutput;
import java.io.IOException;

public interface IPacket {
    int id();
    void write(DataOutput out) throws IOException;
}
