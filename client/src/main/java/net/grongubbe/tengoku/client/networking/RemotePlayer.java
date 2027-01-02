package net.grongubbe.tengoku.client.networking;

import org.joml.Vector3d;
import org.joml.Vector3dc;

public class RemotePlayer {
    private final String name;
    private final Vector3d position = new Vector3d();
    private float yaw;
    private float pitch;

    public RemotePlayer(String name) {
        this.name = name;
    }

    public void update(double x, double y, double z, float yaw, float pitch) {
        position.set(x, y, z);
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public String getName() {
        return name;
    }

    public Vector3dc getPosition() {
        return position;
    }

    public float getYaw() {
        return yaw;
    }

    public float getPitch() {
        return pitch;
    }
}
