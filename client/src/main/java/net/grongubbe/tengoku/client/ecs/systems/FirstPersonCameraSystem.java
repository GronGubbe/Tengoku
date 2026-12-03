package net.grongubbe.tengoku.client.ecs.systems;

import net.grongubbe.tengoku.client.ecs.Entity;
import net.grongubbe.tengoku.client.ecs.ISystem;
import net.grongubbe.tengoku.client.ecs.World;
import net.grongubbe.tengoku.client.ecs.components.CameraComponent;
import net.grongubbe.tengoku.client.ecs.components.FirstPersonCameraComponent;
import net.grongubbe.tengoku.client.ecs.components.TransformComponent;
import net.grongubbe.tengoku.client.input.Input;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

public final class FirstPersonCameraSystem implements ISystem {
    private static final float MAX_PITCH = (float) Math.toRadians(89.0);

    private final World world;
    private final Input input;

    public FirstPersonCameraSystem(World world, Input input) {
        this.world = world;
        this.input = input;
    }

    @Override
    public void update(float deltaTime) {
        List<Entity> cameras = world.query(TransformComponent.class, CameraComponent.class, FirstPersonCameraComponent.class);

        if (cameras.isEmpty()) {
            return;
        }

        Entity camera = cameras.getFirst();

        TransformComponent transform = world.getComponent(camera, TransformComponent.class);
        FirstPersonCameraComponent controller = world.getComponent(camera, FirstPersonCameraComponent.class);

        float mouseDeltaX = (float) input.getMouseDeltaX();
        float mouseDeltaY = (float) input.getMouseDeltaY();

        if (mouseDeltaX == 0.0f && mouseDeltaY == 0.0f) {
            return;
        }

        float yawDelta = -mouseDeltaX * controller.getMouseSensitivity();
        float pitchDelta = -mouseDeltaY * controller.getMouseSensitivity();

        Quaternionf currentRotation = transform.rotation();

        Vector3f forward = new Vector3f(0.0f, 0.0f, -1.0f);
        currentRotation.transform(forward);

        float currentPitch = (float) Math.asin(Math.clamp(forward.y, -1.0f, 1.0f));
        float newPitch = Math.clamp(currentPitch + pitchDelta, -MAX_PITCH, MAX_PITCH);
        float clampedPitchDelta = newPitch - currentPitch;

        Quaternionf yawRotation = new Quaternionf().rotationY(yawDelta);
        Quaternionf pitchRotation = new Quaternionf().rotationX(clampedPitchDelta);

        Quaternionf newRotation = new Quaternionf(yawRotation).mul(currentRotation).mul(pitchRotation);

        transform.setRotation(newRotation);
    }
}