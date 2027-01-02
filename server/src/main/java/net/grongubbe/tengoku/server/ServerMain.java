package net.grongubbe.tengoku.server;

import java.io.IOException;

public final class ServerMain {
    static void main() throws IOException {
        System.out.println("Hello, Server!");

        try (Server server = new Server(5000)) {
            server.run();
        }
    }
}
