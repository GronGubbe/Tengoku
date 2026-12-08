package net.grongubbe.tengoku.client.ecs.systems;

import net.grongubbe.tengoku.client.ecs.Entity;
import net.grongubbe.tengoku.client.ecs.IComponent;
import net.grongubbe.tengoku.client.ecs.World;
import net.grongubbe.tengoku.client.ecs.components.HierarchyComponent;
import net.grongubbe.tengoku.client.ecs.components.TransformComponent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class EntityHierarchy {
    private static final Logger LOGGER = LogManager.getLogger(EntityHierarchy.class);

    private final World world;

    public EntityHierarchy(World world) {
        this.world = world;
    }

    public void setParent(Entity child, Entity parent) {
        setParent(child, parent, true);
    }

    public void setParent(Entity child, Entity parent, boolean preserveWorldTransform) {
        HierarchyComponent childHierarchy = world.getComponent(child, HierarchyComponent.class);
        HierarchyComponent parentHierarchy = world.getComponent(parent, HierarchyComponent.class);
        TransformComponent childTransform = world.getComponent(child, TransformComponent.class);
        TransformComponent parentTransform = world.getComponent(parent, TransformComponent.class);

        if (childHierarchy == null || parentHierarchy == null) {
            throw new IllegalArgumentException("Both entities must have a HierarchyComponent");
        }

        if (childTransform == null || parentTransform == null) {
            throw new IllegalArgumentException("Both entities must have a TransformComponent");
        }

        Entity oldParent = childHierarchy.getParent();

        if (parent.equals(oldParent)) {
            return;
        }

        if (wouldCreateCycle(child, parent)) {
            LOGGER.warn("Tried to set parent resulting in a circular hierarchy");
            return;
        }

        Vector3f newLocalPosition = null;
        Quaternionf newLocalRotation = null;
        Vector3f newLocalScale = null;

        if (preserveWorldTransform) {
            Matrix4f childWorldMatrix = childTransform.worldMatrix();
            Matrix4f parentWorldMatrix = parentTransform.worldMatrix();

            if (Math.abs(parentWorldMatrix.determinant()) < 1.0e-8f) {
                throw new IllegalStateException("Cannot preserve world transform under a parent with a non-invertible world matrix");
            }

            Matrix4f newLocalMatrix = parentWorldMatrix.invert().mul(childWorldMatrix);

            newLocalPosition = new Vector3f();
            newLocalRotation = new Quaternionf();
            newLocalScale = new Vector3f();

            newLocalMatrix.getTranslation(newLocalPosition);
            newLocalMatrix.getUnnormalizedRotation(newLocalRotation);
            newLocalMatrix.getScale(newLocalScale);
        }

        if (oldParent != null) {
            HierarchyComponent oldParentComponent = world.getComponent(oldParent, HierarchyComponent.class);
            oldParentComponent.removeChild(child);
        }

        childHierarchy.setParent(parent);
        parentHierarchy.addChild(child);

        if (preserveWorldTransform) {
            childTransform.setPosition(newLocalPosition);
            childTransform.setRotation(newLocalRotation);
            childTransform.setScale(newLocalScale);

            childTransform.savePreviousState();
        }
    }

    public void removeParent(Entity child) {
        HierarchyComponent childHierarchy = world.getComponent(child, HierarchyComponent.class);
        TransformComponent childTransform = world.getComponent(child, TransformComponent.class);

        if (childHierarchy == null) {
            LOGGER.warn("Tried to remove the parent of an entity that doesn't have a HierarchyComponent");
            return;
        }

        if (childTransform == null) {
            LOGGER.warn("Tried to remove the parent of an entity that doesn't have a TransformComponent");
            return;
        }

        Entity parent = childHierarchy.getParent();

        if (parent == null) {
            LOGGER.warn("Tried to remove the parent of an entity that doesn't have a parent");
            return;
        }

        Matrix4f worldMatrix = childTransform.worldMatrix();

        Vector3f worldPosition = new Vector3f();
        Quaternionf worldRotation = new Quaternionf();
        Vector3f worldScale = new Vector3f();

        worldMatrix.getTranslation(worldPosition);
        worldMatrix.getUnnormalizedRotation(worldRotation);
        worldMatrix.getScale(worldScale);

        HierarchyComponent parentHierarchy = world.getComponent(parent, HierarchyComponent.class);

        childHierarchy.setParent(null);

        if (parentHierarchy != null) {
            parentHierarchy.removeChild(child);
        }

        childTransform.setPosition(worldPosition);
        childTransform.setRotation(worldRotation);
        childTransform.setScale(worldScale);

        childTransform.savePreviousState();
    }

    private boolean wouldCreateCycle(Entity child, Entity newParent) {
        Set<Entity> visited = new HashSet<>();

        Entity current = newParent;

        while (current != null) {
            if (current.equals(child)) {
                return true;
            }

            if (!visited.add(current)) {
                throw new IllegalStateException("Existing hierarchy already contains a cycle");
            }

            HierarchyComponent hierarchy = world.getComponent(current, HierarchyComponent.class);

            if (hierarchy == null) {
                throw new IllegalStateException("Entity in parent chain has no HierarchyComponent: " + current);
            }

            current = hierarchy.getParent();
        }

        return false;
    }

    public void onEntityRemoving(Entity entity) {
        HierarchyComponent hierarchy = world.getComponent(entity, HierarchyComponent.class);

        if (hierarchy == null) {
            return;
        }

        detachChildren(entity, hierarchy);

        Entity parent = hierarchy.getParent();

        if (parent != null) {
            HierarchyComponent parentHierarchy = world.getComponent(parent, HierarchyComponent.class);

            if (parentHierarchy != null) {
                parentHierarchy.removeChild(entity);
            }

            hierarchy.setParent(null);
        }
    }

    public void onComponentRemoving(Entity entity, Class<? extends IComponent> componentType) {
        if (componentType != HierarchyComponent.class && componentType != TransformComponent.class) {
            return;
        }

        HierarchyComponent hierarchy = world.getComponent(entity, HierarchyComponent.class);

        if (hierarchy == null) {
            return;
        }

        detachChildren(entity, hierarchy);

        Entity parent = hierarchy.getParent();

        if (parent == null) {
            return;
        }

        if (componentType == HierarchyComponent.class && world.hasComponent(entity, TransformComponent.class)) {
            removeParent(entity);

        } else {
            HierarchyComponent parentHierarchy = world.getComponent(parent, HierarchyComponent.class);

            if (parentHierarchy != null) {
                parentHierarchy.removeChild(entity);
            }

            hierarchy.setParent(null);
        }
    }

    private void detachChildren(Entity parent, HierarchyComponent hierarchy) {
        for (Entity child : List.copyOf(hierarchy.getChildren())) {
            HierarchyComponent childHierarchy = world.getComponent(child, HierarchyComponent.class);

            if (childHierarchy == null || !parent.equals(childHierarchy.getParent())) {
                hierarchy.removeChild(child);
                continue;
            }

            boolean canPreserveWorldTransform = world.hasComponent(parent, TransformComponent.class) && world.hasComponent(child, TransformComponent.class);

            if (canPreserveWorldTransform) {
                removeParent(child);
            } else {
                childHierarchy.setParent(null);
                hierarchy.removeChild(child);

                LOGGER.warn("Could not preserve world transform when detaching child {}", child);
            }
        }
    }
}
