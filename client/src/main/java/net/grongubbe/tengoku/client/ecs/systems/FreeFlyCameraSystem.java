package net.grongubbe.tengoku.client.ecs.systems;

import net.grongubbe.tengoku.client.ecs.Entity;
import net.grongubbe.tengoku.client.ecs.ISystem;
import net.grongubbe.tengoku.client.ecs.World;
import net.grongubbe.tengoku.client.ecs.components.CameraComponent;
import net.grongubbe.tengoku.client.ecs.components.FreeFlyControllerComponent;
import net.grongubbe.tengoku.client.ecs.components.TransformComponent;
import net.grongubbe.tengoku.client.input.Input;
import net.grongubbe.tengoku.client.input.KeyCode;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

public final class FreeFlyCameraSystem implements ISystem {
    private static final float MAX_PITCH = (float) Math.toRadians(89.0);

    private final World world;
    private final Input input;

    public FreeFlyCameraSystem(World world, Input input) {
        this.world = world;
        this.input = input;
    }

    public void updateMouseLook() {
        List<Entity> cameras = world.query(TransformComponent.class, CameraComponent.class, FreeFlyControllerComponent.class);

        if (cameras.isEmpty()) {
            return;
        }

        Entity camera = cameras.getFirst();

        TransformComponent transform = world.getComponent(camera, TransformComponent.class);
        FreeFlyControllerComponent controller = world.getComponent(camera, FreeFlyControllerComponent.class);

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
        List<Entity> cameras = world.query(TransformComponent.class, CameraComponent.class, FreeFlyControllerComponent.class);

        if (cameras.isEmpty()) {
            return;
        }

        Entity camera = cameras.getFirst();

        TransformComponent transform = world.getComponent(camera, TransformComponent.class);
        FreeFlyControllerComponent controller = world.getComponent(camera, FreeFlyControllerComponent.class);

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

        if (input.isKeyDown(KeyCode.L_SHIFT)) {
            movement.add(up);
        }

        if (input.isKeyDown(KeyCode.L_CONTROL)) {
            movement.sub(up);
        }

        if (movement.x == 0 && movement.y == 0 && movement.z == 0) {
            return;
        }

        movement.normalize();
        movement.mul(controller.getMoveSpeed() * deltaTime);
        transform.translate(movement);
    }
}