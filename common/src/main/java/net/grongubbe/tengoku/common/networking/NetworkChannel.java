package net.grongubbe.tengoku.common.networking;

import net.grongubbe.tengoku.common.networking.packet.IPacket;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.EOFException;
import java.io.IOException;
import java.net.SocketAddress;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public final class NetworkChannel implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger(NetworkChannel.class);

    private final Connection connection;
    private final SocketAddress address;

    private final BlockingQueue<IPacket> inbound = new ArrayBlockingQueue<>(1024);
    private final BlockingQueue<IPacket> outbound = new ArrayBlockingQueue<>(1024);

    private final AtomicBoolean closed = new AtomicBoolean();

    private volatile Future<?> sendTask;

    public NetworkChannel(Connection connection) {
        this.connection = connection;
        this.address = connection.getSocket().getRemoteSocketAddress();
    }

    public void start(ExecutorService threads) {
        sendTask = threads.submit(this::write);
        threads.submit(this::read);
    }

    public void send(IPacket packet) {
        if (!closed.get() && !outbound.offer(packet)) {
            LOGGER.warn("Outbound queue full, closing {}", address);
            close();
        }
    }

    public IPacket poll() {
        return inbound.poll();
    }

    public IPacket poll(long timeout, TimeUnit unit) throws InterruptedException {
        return inbound.poll(timeout, unit);
    }

    public boolean isClosed() {
        return closed.get();
    }

    private void read() {
        try {
            while (!closed.get()) {
                if (!inbound.offer(connection.receive())) {
                    LOGGER.warn("Inbound queue full, closing {}", address);
                    return;
                }
            }
        } catch (EOFException e) {
            LOGGER.info("Connection closed by peer: {}", address);
        } catch (IOException e) {
            if (!closed.get()) {
                LOGGER.warn("Read failed, closing {}", address, e);
            }
        } catch (RuntimeException e) {
            LOGGER.error("Unexpected read error, closing {}", address, e);
        } finally {
            LOGGER.info("Read loop ended for {}", address);
            close();
        }
    }

    private void write() {
        try {
            while (!closed.get()) {
                connection.send(outbound.take());
            }
        } catch (IOException e) {
            if (!closed.get()) {
                LOGGER.warn("Write failed, closing {}", address, e);
            }
        } catch (InterruptedException _) {

        } catch (RuntimeException e) {
            LOGGER.error("Unexpected write error, closing {}", address, e);
        } finally {
            close();
        }
    }

    @Override
    public void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }

        try {
            connection.close();
        } catch (IOException e) {
            LOGGER.warn("Failed to close {}", address, e);
        }

        if (sendTask != null) {
            sendTask.cancel(true);
        }
    }
}