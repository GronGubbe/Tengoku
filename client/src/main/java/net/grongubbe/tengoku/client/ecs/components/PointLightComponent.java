package net.grongubbe.tengoku.client.ecs.components;

import net.grongubbe.tengoku.client.ecs.IComponent;
import org.joml.Vector3f;

public final class PointLightComponent implements IComponent {
    private final Vector3f color;
    private float intensity;

    public PointLightComponent(Vector3f color, float intensity) {
        this.color = new Vector3f(color);
        this.intensity = intensity;
    }

    public Vector3f color() {
        return new Vector3f(color);
    }

    public float intensity() {
        return intensity;
    }

    public void setColor(Vector3f color) {
        this.color.set(color);
    }

    public void setIntensity(float intensity) {
        this.intensity = intensity;
    }
}
