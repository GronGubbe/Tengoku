package net.grongubbe.tengoku.common.networking.packet;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public record PlayerListPacket(int playerCount, int[] ids, List<String> usernames) implements IPacket {
    public static final int ID = 8;

    public static PlayerListPacket read(DataInput in) throws IOException {
        int playerCount = in.readInt();

        if (playerCount < 0 || playerCount > 1024) {
            throw new IOException("Invalid player count: " + playerCount);
        }

        int[] ids = new int[playerCount];
        List<String> usernames = new ArrayList<>(playerCount);

        for (int i = 0; i < playerCount; i++) {
            ids[i] = in.readInt();
            usernames.add(in.readUTF());
        }

        return new PlayerListPacket(playerCount, ids, usernames);
    }

    @Override
    public int id() {
        return ID;
    }

    @Override
    public void write(DataOutput out) throws IOException {
        if (ids.length != usernames.size()) {
            throw new IOException("Player IDs and usernames can't have different sizes");
        }

        out.writeInt(ids.length);

        for (int i = 0; i < ids.length; i++) {
            out.writeInt(ids[i]);
            out.writeUTF(usernames.get(i));
        }
    }
}
