
package net.grongubbe.tengoku.client.input;

import java.util.EnumSet;

public final class Input {
    private final EnumSet<KeyCode> keysDown = EnumSet.noneOf(KeyCode.class);
    private final EnumSet<KeyCode> keysPressed = EnumSet.noneOf(KeyCode.class);
    private final EnumSet<KeyCode> keysReleased = EnumSet.noneOf(KeyCode.class);

    private final EnumSet<MouseButton> mouseButtonsDown = EnumSet.noneOf(MouseButton.class);
    private final EnumSet<MouseButton> mouseButtonsPressed = EnumSet.noneOf(MouseButton.class);
    private final EnumSet<MouseButton> mouseButtonsReleased = EnumSet.noneOf(MouseButton.class);

    public void pressKey(KeyCode keyCode) {
        if (keysDown.add(keyCode)) {
            keysPressed.add(keyCode);
        }
    }

    public void releaseKey(KeyCode keyCode) {
        if (keysDown.remove(keyCode)) {
            keysReleased.add(keyCode);
        }
    }

    public boolean isKeyDown(KeyCode keyCode) {
        return keysDown.contains(keyCode);
    }

    public boolean isKeyPressed(KeyCode keyCode) {
        return keysPressed.contains(keyCode);
    }

    public boolean isKeyReleased(KeyCode keyCode) {
        return keysReleased.contains(keyCode);
    }

    public void pressMouseButton(MouseButton mouseButton) {
        if (mouseButtonsDown.add(mouseButton)) {
            mouseButtonsPressed.add(mouseButton);
        }
    }

    public void releaseMouseButton(MouseButton mouseButton) {
        if (mouseButtonsDown.remove(mouseButton)) {
            mouseButtonsReleased.add(mouseButton);
        }
    }

    public boolean isMouseButtonDown(MouseButton mouseButton) {
        return mouseButtonsDown.contains(mouseButton);
    }

    public boolean isMouseButtonPressed(MouseButton mouseButton) {
        return mouseButtonsPressed.contains(mouseButton);
    }

    public boolean isMouseButtonReleased(MouseButton mouseButton) {
        return mouseButtonsReleased.contains(mouseButton);
    }

    public void endTick() {
        keysPressed.clear();
        keysReleased.clear();

        mouseButtonsPressed.clear();
        mouseButtonsReleased.clear();
    }
}
