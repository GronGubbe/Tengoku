package net.grongubbe.tengoku.client.ecs.components;

import net.grongubbe.tengoku.client.ecs.Entity;
import net.grongubbe.tengoku.client.ecs.IComponent;
import net.grongubbe.tengoku.client.ecs.transform.TransformService;
import org.joml.*;

import java.util.Objects;

public final class TransformComponent implements IComponent {
    private final Vector3f position = new Vector3f();
    private final Quaternionf rotation = new Quaternionf();
    private final Vector3f scale = new Vector3f(1.0f);

    private final Vector3f previousPosition = new Vector3f();
    private final Quaternionf previousRotation = new Quaternionf();
    private final Vector3f previousScale = new Vector3f(1.0f);

    private final Matrix4f localMatrix = new Matrix4f();

    private final Entity entity;
    private final TransformService transformService;

    private long localVersion = 0L;

    private final Matrix4f cachedWorldMatrix = new Matrix4f();

    private long cachedLocalVersion = Long.MIN_VALUE;
    private long cachedParentWorldVersion = Long.MIN_VALUE;
    private long cachedWorldVersion = Long.MIN_VALUE;

    private boolean dirty = true;

    public TransformComponent(Entity entity, TransformService transformService) {
        this.entity = entity;
        this.transformService = transformService;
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

    public Matrix4f localMatrix(Matrix4f destination) {
        Objects.requireNonNull(destination, "destination");

        if (dirty) {
            rebuildLocalMatrix();
        }

        return destination.set(localMatrix);
    }

    public void setPosition(float x, float y, float z) {
        position.set(x, y, z);
        markDirty();
    }

    public void setPosition(Vector3fc position) {
        Objects.requireNonNull(position, "position");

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

    public void setRotation(Quaternionfc rotation) {
        Objects.requireNonNull(rotation, "rotation");

        this.rotation.set(rotation);
        markDirty();
    }

    public void rotate(Quaternionfc rotation) {
        Objects.requireNonNull(rotation, "rotation");

        this.rotation.mul(rotation);
        markDirty();
    }

    public void setScale(float scale) {
        this.scale.set(scale, scale, scale);
        markDirty();
    }

    public void setScale(Vector3fc scale) {
        Objects.requireNonNull(scale, "scale");

        this.scale.set(scale);
        markDirty();
    }

    public Matrix4f worldMatrix(Matrix4f destination) {
        Objects.requireNonNull(destination, "destination");
        return transformService.getWorldMatrix(entity, destination);
    }

    public Matrix4f worldMatrix() {
        return worldMatrix(new Matrix4f());
    }

    public Vector3f worldPosition(Vector3f destination) {
        Objects.requireNonNull(destination, "destination");
        return transformService.getWorldPosition(entity, destination);
    }

    public Vector3f worldPosition() {
        return worldPosition(new Vector3f());
    }

    public Quaternionf worldRotation(Quaternionf destination) {
        Objects.requireNonNull(destination, "destination");
        return transformService.getWorldRotation(entity, destination);
    }

    public Quaternionf worldRotation() {
        return worldRotation(new Quaternionf());
    }

    public Vector3f worldScale(Vector3f destination) {
        Objects.requireNonNull(destination, "destination");
        return transformService.getWorldScale(entity, destination);
    }

    public Vector3f worldScale() {
        return worldScale(new Vector3f());
    }

    public Vector3f interpolatedPosition(float alpha, Vector3f destination) {
        Objects.requireNonNull(destination, "destination");
        return previousPosition.lerp(position, alpha, destination);
    }

    public Quaternionf interpolatedRotation(float alpha, Quaternionf destination) {
        Objects.requireNonNull(destination, "destination");
        return previousRotation.slerp(rotation, alpha, destination);
    }

    public Vector3f interpolatedScale(float alpha, Vector3f destination) {
        Objects.requireNonNull(destination, "destination");
        return previousScale.lerp(scale, alpha, destination);
    }

    public Matrix4f interpolatedWorldMatrix(float alpha, Matrix4f destination) {
        return transformService.getInterpolatedWorldMatrix(entity, alpha, destination);
    }

    public void savePreviousState() {
        previousPosition.set(position);
        previousRotation.set(rotation);
        previousScale.set(scale);
    }

    public long localVersion() {
        return localVersion;
    }

    public boolean needsWorldTransformUpdate(long parentWorldVersion) {
        return cachedLocalVersion != localVersion || cachedParentWorldVersion != parentWorldVersion;
    }

    public Matrix4f cachedWorldMatrix(Matrix4f destination) {
        return destination.set(cachedWorldMatrix);
    }

    public Vector3f cachedWorldPosition(Vector3f destination) {
        return cachedWorldMatrix.getTranslation(destination);
    }

    public Quaternionf cachedWorldRotation(Quaternionf destination) {
        return cachedWorldMatrix.getUnnormalizedRotation(destination);
    }

    public Vector3f cachedWorldScale(Vector3f destination) {
        return cachedWorldMatrix.getScale(destination);
    }

    public long cachedWorldVersion() {
        return cachedWorldVersion;
    }

    public void updateWorldTransform(Matrix4fc worldMatrix, long parentWorldVersion, long worldVersion) {
        cachedWorldMatrix.set(worldMatrix);
        cachedLocalVersion = localVersion;
        cachedParentWorldVersion = parentWorldVersion;
        this.cachedWorldVersion = worldVersion;
    }

    private void rebuildLocalMatrix() {
        localMatrix.identity().translate(position).rotate(rotation).scale(scale);

        dirty = false;
    }

    private void markDirty() {
        dirty = true;
        localVersion++;
    }
}
