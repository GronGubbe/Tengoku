package net.grongubbe.tengoku.client.ecs.components;

import net.grongubbe.tengoku.client.ecs.IComponent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.Objects;

public final class TransformComponent implements IComponent {
    private final Vector3f position = new Vector3f();
    private final Quaternionf rotation = new Quaternionf();
    private final Vector3f scale = new Vector3f(1.0f);

    private final Vector3f previousPosition = new Vector3f();
    private final Quaternionf previousRotation = new Quaternionf();
    private final Vector3f previousScale = new Vector3f(1.0f);

    private final Matrix4f matrix = new Matrix4f();

    private boolean dirty = true;

    public Matrix4f matrix(Matrix4f destination) {
        Objects.requireNonNull(destination, "destination");

        if (dirty) {
            rebuildMatrix();
        }

        return destination.set(matrix);
    }

    public Vector3f position(Vector3f destination) {
        Objects.requireNonNull(destination, "destination");
        return destination.set(position);
    }

    public Vector3f position() {
        return new Vector3f(position);
    }

    public Quaternionf rotation(Quaternionf destination) {
        Objects.requireNonNull(destination, "destination");
        return destination.set(rotation);
    }

    public Quaternionf rotation() {
        return new Quaternionf(rotation);
    }

    public Vector3f scale(Vector3f destination) {
        Objects.requireNonNull(destination, "destination");
        return destination.set(scale);
    }

    public Vector3f scale() {
        return new Vector3f(scale);
    }

    public Vector3f interpolatedPosition(float alpha, Vector3f destination) {
        return previousPosition.lerp(position, alpha, destination);
    }

    public Quaternionf interpolatedRotation(float alpha, Quaternionf destination) {
        return previousRotation.slerp(rotation, alpha, destination);
    }

    public Vector3f interpolatedScale(float alpha, Vector3f destination) {
        return previousScale.lerp(scale, alpha, destination);
    }

    public void setPosition(float x, float y, float z) {
        position.set(x, y, z);
        markDirty();
    }

    public void setPosition(Vector3f position) {
        this.position.set(position);
        markDirty();
    }

    public void translate(float x, float y, float z) {
        position.add(x, y, z);
        markDirty();
    }

    public void translate(Vector3fc translation) {
        Objects.requireNonNull(translation, "translation");

        position.add(translation);
        markDirty();
    }

    public void setRotation(Quaternionf rotation) {
        Objects.requireNonNull(rotation, "rotation");

        this.rotation.set(rotation);
        markDirty();
    }

    public void rotate(Quaternionf rotation) {
        Objects.requireNonNull(rotation, "rotation");

        this.rotation.mul(rotation);
        markDirty();
    }

    public void setScale(float x, float y, float z) {
        scale.set(x, y, z);
        markDirty();
    }

    public void setScale(float scale) {
        this.scale.set(scale, scale, scale);
        markDirty();
    }

    public void savePreviousState() {
        previousPosition.set(position);
        previousRotation.set(rotation);
        previousScale.set(scale);
    }

    private void rebuildMatrix() {
        matrix.identity().translate(position).rotate(rotation).scale(scale);

        dirty = false;
    }

    private void markDirty() {
        dirty = true;
    }
}