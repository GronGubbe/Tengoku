package net.grongubbe.tengoku.client.render;

import org.joml.Vector3f;

public record PointLightData(Vector3f position, Vector3f color, float intensity) {
    public PointLightData {
        position = new Vector3f(position);
        color = new Vector3f(color);
    }

    @Override
    public Vector3f position() {
        return new Vector3f(position);
    }

    @Override
    public Vector3f color() {
        return new Vector3f(color);
    }
}
