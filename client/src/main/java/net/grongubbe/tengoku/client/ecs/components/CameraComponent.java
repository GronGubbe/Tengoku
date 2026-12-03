package net.grongubbe.tengoku.client.ecs.components;

import net.grongubbe.tengoku.client.ecs.IComponent;

public final class CameraComponent implements IComponent {
    private float fieldOfView = (float) Math.toRadians(70.0);
    private float nearPlane = 0.1f;
    private float farPlane = 1000.0f;

    public float fieldOfView() {
        return fieldOfView;
    }

    public float nearPlane() {
        return nearPlane;
    }

    public float farPlane() {
        return farPlane;
    }

    public void setFieldOfView(float fieldOfView) {
        this.fieldOfView = fieldOfView;
    }

    public void setNearPlane(float nearPlane) {
        this.nearPlane = nearPlane;
    }

    public void setFarPlane(float farPlane) {
        this.farPlane = farPlane;
    }
}