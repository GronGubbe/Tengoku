package net.grongubbe.tengoku.client.ecs.systems;

import net.grongubbe.tengoku.client.ecs.Entity;
import net.grongubbe.tengoku.client.ecs.ISystem;
import net.grongubbe.tengoku.client.ecs.World;
import net.grongubbe.tengoku.client.ecs.components.CameraComponent;
import net.grongubbe.tengoku.client.ecs.components.FreeFlyControllerComponent;
import net.grongubbe.tengoku.client.ecs.components.HierarchyComponent;
import net.grongubbe.tengoku.client.ecs.components.TransformComponent;
import net.grongubbe.tengoku.client.input.Input;
import net.grongubbe.tengoku.client.input.KeyCode;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

public final class FreeFlyControllerSystem implements ISystem {
    private static final float MAX_PITCH = (float) Math.toRadians(89.0);

    private final World world;
    private final Input input;

    public FreeFlyControllerSystem(World world, Input input) {
        this.world = world;
        this.input = input;
    }

    public void updateMouseLook() {
        List<Entity> entities = world.query(TransformComponent.class, FreeFlyControllerComponent.class);

        if (entities.isEmpty()) {
            return;
        }

        Entity entity = entities.getFirst();

        TransformComponent transform = world.getComponent(entity, TransformComponent.class);
        FreeFlyControllerComponent controller = world.getComponent(entity, FreeFlyControllerComponent.class);

        float mouseDeltaX = (float) input.getMouseDeltaX();
        float mouseDeltaY = (float) input.getMouseDeltaY();

        if (mouseDeltaX == 0.0f && mouseDeltaY == 0.0f) {
            return;
        }

        float yawDelta = -mouseDeltaX * controller.getMouseSensitivity();
        float pitchDelta = -mouseDeltaY * controller.getMouseSensitivity();

        Vector3f forward = new Vector3f(0.0f, 0.0f, -1.0f);
        transform.rotation().transform(forward);

        Quaternionf yawRotation = new Quaternionf().rotationY((float) Math.atan2(-forward.x, -forward.z) + yawDelta);
        Quaternionf pitchRotation = new Quaternionf().rotationX(Math.clamp((float) Math.asin(Math.clamp(forward.y, -1.0f, 1.0f)) + pitchDelta, -MAX_PITCH, MAX_PITCH));

        Quaternionf newRotation = new Quaternionf(yawRotation).mul(pitchRotation);

        transform.setRotation(newRotation);
    }

    @Override
    public void update(float deltaTime) {
        List<Entity> entities = world.query(TransformComponent.class, CameraComponent.class, FreeFlyControllerComponent.class);

        if (entities.isEmpty()) {
            return;
        }

        Entity entity = entities.getFirst();

        TransformComponent transform = world.getComponent(entity, TransformComponent.class);
        FreeFlyControllerComponent controller = world.getComponent(entity, FreeFlyControllerComponent.class);

        Quaternionf rotation = transform.rotation();

        Vector3f forward = new Vector3f(0.0f, 0.0f, -1.0f);
        rotation.transform(forward);

        Vector3f right = new Vector3f(1.0f, 0.0f, 0.0f);
        rotation.transform(right);

        forward.y = 0.0f;
        right.y = 0.0f;

        Vector3f up = new Vector3f(0.0f, 1.0f, 0.0f);

        forward.normalize();
        right.normalize();

        Vector3f movement = new Vector3f();

        if (input.isKeyDown(KeyCode.W)) {
            movement.add(forward);
        }

        if (input.isKeyDown(KeyCode.A)) {
            movement.sub(right);
        }

        if (input.isKeyDown(KeyCode.S)) {
            movement.sub(forward);
        }

        if (input.isKeyDown(KeyCode.D)) {
            movement.add(right);
        }

        if (input.isKeyDown(KeyCode.SPACE)) {
            movement.add(up);
        }

        if (input.isKeyDown(KeyCode.L_CONTROL)) {
            movement.sub(up);
        }

        if (movement.x == 0 && movement.y == 0 && movement.z == 0) {
            return;
        }

        movement.normalize();

        Matrix4f parentWorldMatrix = new Matrix4f();

        if (world.hasComponent(entity, HierarchyComponent.class)) {
            Entity parent = world.getComponent(entity, HierarchyComponent.class).getParent();

            if (parent != null) {
                TransformComponent parentTransform = world.getComponent(parent, TransformComponent.class);
                parentTransform.worldMatrix(parentWorldMatrix);
            }
        }

        if (Math.abs(parentWorldMatrix.determinant()) < 1.0e-8f) {
            throw new IllegalStateException("Cannot move an entity under a parent with a non-invertible world matrix");
        }

        Vector3f worldMovement = new Vector3f(movement);

        parentWorldMatrix.transformDirection(worldMovement);
        worldMovement.normalize();
        worldMovement.mul(controller.getMoveSpeed() * deltaTime);

        Vector3f localMovement = new Matrix4f(parentWorldMatrix).invert().transformDirection(worldMovement);

        transform.translate(localMovement);
    }
}
