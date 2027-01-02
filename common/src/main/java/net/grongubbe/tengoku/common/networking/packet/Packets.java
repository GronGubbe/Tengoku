package net.grongubbe.tengoku.common.networking.packet;

import java.io.DataInput;
import java.io.IOException;

public final class Packets {
    public static IPacket read(int id, DataInput in) throws IOException {
        return switch (id) {
            case PingPacket.ID -> PingPacket.read(in);
            case PongPacket.ID -> PongPacket.read(in);
            case LoginRequestPacket.ID -> LoginRequestPacket.read(in);
            case LoginAcceptPacket.ID -> LoginAcceptPacket.read(in);
            case LoginDeniedPacket.ID -> LoginDeniedPacket.read(in);
            case PlayerJoinPacket.ID -> PlayerJoinPacket.read(in);
            case PlayerLeavePacket.ID -> PlayerLeavePacket.read(in);
            case PlayerListPacket.ID -> PlayerListPacket.read(in);
            case PlayerMovePacket.ID -> PlayerMovePacket.read(in);
            case PlayerMovedPacket.ID -> PlayerMovedPacket.read(in);
            default -> throw new IOException("Unknown packet ID " + id);
        };
    }
}