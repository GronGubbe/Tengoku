package net.grongubbe.tengoku.client.render;

import org.joml.Matrix4f;
import org.joml.Vector3f;

public record CameraData(Matrix4f viewMatrix, Matrix4f projectionMatrix, Vector3f position, float farPlane) {
    public CameraData {
        viewMatrix = new Matrix4f(viewMatrix);
        projectionMatrix = new Matrix4f(projectionMatrix);
        position = new Vector3f(position);
    }

    @Override
    public Matrix4f viewMatrix() {
        return new Matrix4f(viewMatrix);
    }

    @Override
    public Matrix4f projectionMatrix() {
        return new Matrix4f(projectionMatrix);
    }

    @Override
    public Vector3f position() {
        return new Vector3f(position);
    }
}
