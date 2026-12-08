package net.grongubbe.tengoku.client.ecs.components;

import net.grongubbe.tengoku.client.ecs.IComponent;

public final class FreeFlyControllerComponent implements IComponent {
    private float moveSpeed = 1.0f;
    private float mouseSensitivity = 0.0025f;

    public float getMoveSpeed() {
        return moveSpeed;
    }

    public float getMouseSensitivity() {
        return mouseSensitivity;
    }
}
