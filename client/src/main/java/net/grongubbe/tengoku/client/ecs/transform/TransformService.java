package net.grongubbe.tengoku.client.ecs.transform;

import net.grongubbe.tengoku.client.ecs.Entity;
import net.grongubbe.tengoku.client.ecs.World;
import net.grongubbe.tengoku.client.ecs.components.HierarchyComponent;
import net.grongubbe.tengoku.client.ecs.components.TransformComponent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.*;

public final class TransformService {
    private final World world;

    private long nextWorldVersion = 1L;

    public TransformService(World world) {
        this.world = world;
    }

    public Matrix4f getWorldMatrix(Entity entity, Matrix4f destination) {
        return updateWorldTransform(entity, new HashSet<>()).cachedWorldMatrix(destination);
    }

    public Vector3f getWorldPosition(Entity entity, Vector3f destination) {
        return updateWorldTransform(entity, new HashSet<>()).cachedWorldPosition(destination);
    }

    public Quaternionf getWorldRotation(Entity entity, Quaternionf destination) {
        return updateWorldTransform(entity, new HashSet<>()).cachedWorldRotation(destination);
    }

    public Vector3f getWorldScale(Entity entity, Vector3f destination) {
        return updateWorldTransform(entity, new HashSet<>()).cachedWorldScale(destination);
    }

    public Matrix4f getInterpolatedWorldMatrix(Entity entity, float alpha, Matrix4f destination) {
        return getInterpolatedWorldMatrix(entity, alpha, destination, new HashSet<>());
    }

    private Matrix4f getInterpolatedWorldMatrix(Entity entity, float alpha, Matrix4f destination, Set<Entity> ancestry) {
        if (!ancestry.add(entity)) {
            throw new IllegalStateException("Circular hierarchy detected while calculating interpolated world transform");
        }

        try {
            if (!world.hasComponent(entity, TransformComponent.class)) {
                throw new IllegalStateException("Entity doesn't have a TransformComponent");
            }

            TransformComponent transform = world.getComponent(entity, TransformComponent.class);

            Vector3f position = transform.interpolatedPosition(alpha, new Vector3f());
            Quaternionf rotation = transform.interpolatedRotation(alpha, new Quaternionf());
            Vector3f scale = transform.interpolatedScale(alpha, new Vector3f());

            Matrix4f localMatrix = new Matrix4f().translationRotateScale(position, rotation, scale);

            if (!world.hasComponent(entity, HierarchyComponent.class)) {
                return destination.set(localMatrix);
            }

            Entity parent = world.getComponent(entity, HierarchyComponent.class).getParent();

            if (parent == null) {
                return destination.set(localMatrix);
            }

            Matrix4f parentMatrix = getInterpolatedWorldMatrix(parent, alpha, new Matrix4f(), ancestry);

            return parentMatrix.mul(localMatrix, destination);
        } finally {
            ancestry.remove(entity);
        }
    }

    private TransformComponent updateWorldTransform(Entity entity, Set<Entity> ancestry) {
        if (!ancestry.add(entity)) {
            throw new IllegalStateException("Circular hierarchy detected while calculating world transform");
        }

        try {
            if (!world.hasComponent(entity, TransformComponent.class)) {
                throw new IllegalStateException("Entity doesn't have a TransformComponent");
            }

            TransformComponent transform = world.getComponent(entity, TransformComponent.class);

            TransformComponent parentTransform = null;
            long parentWorldVersion = 0L;

            if (world.hasComponent(entity, HierarchyComponent.class)) {
                Entity parent = world.getComponent(entity, HierarchyComponent.class).getParent();

                if (parent != null) {
                    parentTransform = updateWorldTransform(parent, ancestry);
                    parentWorldVersion = parentTransform.cachedWorldVersion();
                }
            }

            if (transform.needsWorldTransformUpdate(parentWorldVersion)) {
                Matrix4f worldMatrix = transform.localMatrix(new Matrix4f());

                if (parentTransform != null) {
                    Matrix4f parentWorldMatrix = parentTransform.cachedWorldMatrix(new Matrix4f());
                    parentWorldMatrix.mul(worldMatrix, worldMatrix);
                }

                transform.updateWorldTransform(worldMatrix, parentWorldVersion, nextWorldVersion++);
            }

            return transform;
        } finally {
            ancestry.remove(entity);
        }
    }
}
