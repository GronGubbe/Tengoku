package net.grongubbe.tengoku.client.platform;

import net.grongubbe.tengoku.client.input.Input;
import net.grongubbe.tengoku.client.input.KeyCode;
import net.grongubbe.tengoku.client.input.MouseButton;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.glfw.*;

public final class GLFWInput implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger(GLFWInput.class);

    private final long windowHandle;

    private final GLFWKeyCallback keyCallback;
    private final GLFWMouseButtonCallback mouseButtonCallback;
    private final GLFWCursorPosCallback cursorPosCallback;
    private final GLFWScrollCallback scrollCallback;

    public GLFWInput(long windowHandle, Input input) {
        this.windowHandle = windowHandle;

        keyCallback = GLFWKeyCallback.create((_, key, _, action, _) -> {
            KeyCode keyCode = switch (key) {
                case GLFW.GLFW_KEY_A -> KeyCode.A; case GLFW.GLFW_KEY_B -> KeyCode.B;
                case GLFW.GLFW_KEY_C -> KeyCode.C; case GLFW.GLFW_KEY_D -> KeyCode.D;
                case GLFW.GLFW_KEY_E -> KeyCode.E; case GLFW.GLFW_KEY_F -> KeyCode.F;
                case GLFW.GLFW_KEY_G -> KeyCode.G; case GLFW.GLFW_KEY_H -> KeyCode.H;
                case GLFW.GLFW_KEY_I -> KeyCode.I; case GLFW.GLFW_KEY_J -> KeyCode.J;
                case GLFW.GLFW_KEY_K -> KeyCode.K; case GLFW.GLFW_KEY_L -> KeyCode.L;
                case GLFW.GLFW_KEY_M -> KeyCode.M; case GLFW.GLFW_KEY_N -> KeyCode.N;
                case GLFW.GLFW_KEY_O -> KeyCode.O; case GLFW.GLFW_KEY_P -> KeyCode.P;
                case GLFW.GLFW_KEY_Q -> KeyCode.Q; case GLFW.GLFW_KEY_R -> KeyCode.R;
                case GLFW.GLFW_KEY_S -> KeyCode.S; case GLFW.GLFW_KEY_T -> KeyCode.T;
                case GLFW.GLFW_KEY_U -> KeyCode.U; case GLFW.GLFW_KEY_V -> KeyCode.V;
                case GLFW.GLFW_KEY_W -> KeyCode.W; case GLFW.GLFW_KEY_X -> KeyCode.X;
                case GLFW.GLFW_KEY_Y -> KeyCode.Y; case GLFW.GLFW_KEY_Z -> KeyCode.Z;

                case GLFW.GLFW_KEY_0 -> KeyCode.NUM_0; case GLFW.GLFW_KEY_1 -> KeyCode.NUM_1;
                case GLFW.GLFW_KEY_2 -> KeyCode.NUM_2; case GLFW.GLFW_KEY_3 -> KeyCode.NUM_3;
                case GLFW.GLFW_KEY_4 -> KeyCode.NUM_4; case GLFW.GLFW_KEY_5 -> KeyCode.NUM_5;
                case GLFW.GLFW_KEY_6 -> KeyCode.NUM_6; case GLFW.GLFW_KEY_7 -> KeyCode.NUM_7;
                case GLFW.GLFW_KEY_8 -> KeyCode.NUM_8; case GLFW.GLFW_KEY_9 -> KeyCode.NUM_9;

                case GLFW.GLFW_KEY_ESCAPE -> KeyCode.ESCAPE; case GLFW.GLFW_KEY_SPACE -> KeyCode.SPACE;
                case GLFW.GLFW_KEY_ENTER -> KeyCode.ENTER; case GLFW.GLFW_KEY_TAB -> KeyCode.TAB;
                case GLFW.GLFW_KEY_BACKSPACE -> KeyCode.BACKSPACE;

                case GLFW.GLFW_KEY_LEFT_SHIFT -> KeyCode.L_SHIFT; case GLFW.GLFW_KEY_LEFT_CONTROL -> KeyCode.L_CONTROL; case GLFW.GLFW_KEY_LEFT_ALT -> KeyCode.L_ALT;
                case GLFW.GLFW_KEY_RIGHT_SHIFT -> KeyCode.R_SHIFT; case GLFW.GLFW_KEY_RIGHT_CONTROL -> KeyCode.R_CONTROL; case GLFW.GLFW_KEY_RIGHT_ALT -> KeyCode.R_ALT;

                case GLFW.GLFW_KEY_LEFT -> KeyCode.LEFT;case GLFW.GLFW_KEY_RIGHT -> KeyCode.RIGHT;
                case GLFW.GLFW_KEY_UP -> KeyCode.UP; case GLFW.GLFW_KEY_DOWN -> KeyCode.DOWN;

                case GLFW.GLFW_KEY_F1 -> KeyCode.F1;
                case GLFW.GLFW_KEY_F2 -> KeyCode.F2;
                case GLFW.GLFW_KEY_F3 -> KeyCode.F3;
                case GLFW.GLFW_KEY_F4 -> KeyCode.F4;
                case GLFW.GLFW_KEY_F5 -> KeyCode.F5;
                case GLFW.GLFW_KEY_F6 -> KeyCode.F6;
                case GLFW.GLFW_KEY_F7 -> KeyCode.F7;
                case GLFW.GLFW_KEY_F8 -> KeyCode.F8;
                case GLFW.GLFW_KEY_F9 -> KeyCode.F9;
                case GLFW.GLFW_KEY_F10 -> KeyCode.F10;
                case GLFW.GLFW_KEY_F11 -> KeyCode.F11;
                case GLFW.GLFW_KEY_F12 -> KeyCode.F12;

                default -> KeyCode.UNKNOWN;
            };

            if (action == GLFW.GLFW_PRESS) {
                if (keyCode == KeyCode.UNKNOWN) {
                    LOGGER.warn("Unknown key pressed: {}", key);
                    return;
                }

                input.pressKey(keyCode);
            } else if (action == GLFW.GLFW_RELEASE) {
                if (keyCode == KeyCode.UNKNOWN) {
                    return;
                }

                input.releaseKey(keyCode);
            }
        });

        GLFW.glfwSetKeyCallback(windowHandle, keyCallback);

        mouseButtonCallback = GLFWMouseButtonCallback.create((_, button, action, _) -> {
            MouseButton mouseButton = switch (button) {
                case GLFW.GLFW_MOUSE_BUTTON_1 -> MouseButton.MB1;
                case GLFW.GLFW_MOUSE_BUTTON_2 -> MouseButton.MB2;
                case GLFW.GLFW_MOUSE_BUTTON_3 -> MouseButton.MB3;
                case GLFW.GLFW_MOUSE_BUTTON_4 -> MouseButton.MB4;
                case GLFW.GLFW_MOUSE_BUTTON_5 -> MouseButton.MB5;
                default -> MouseButton.UNKNOWN;
            };

            if (action == GLFW.GLFW_PRESS) {
                if (mouseButton == MouseButton.UNKNOWN) {
                    LOGGER.warn("Unknown mouse button pressed: {}", button);
                    return;
                }

                input.pressMouseButton(mouseButton);
            } else if (action == GLFW.GLFW_RELEASE) {
                if (mouseButton == MouseButton.UNKNOWN) {
                    return;
                }

                input.releaseMouseButton(mouseButton);
            }
        });

        GLFW.glfwSetMouseButtonCallback(windowHandle, mouseButtonCallback);

        cursorPosCallback = GLFWCursorPosCallback.create((_, x, y) -> input.moveMouse(x, y));

        GLFW.glfwSetCursorPosCallback(windowHandle, cursorPosCallback);

        scrollCallback = GLFWScrollCallback.create((_, _, y) -> input.scrollMouse(y));

        GLFW.glfwSetScrollCallback(windowHandle, scrollCallback);
    }

    @Override
    public void close() {
        GLFW.glfwSetKeyCallback(windowHandle, null);
        GLFW.glfwSetMouseButtonCallback(windowHandle, null);
        GLFW.glfwSetCursorPosCallback(windowHandle, null);
        GLFW.glfwSetScrollCallback(windowHandle, null);

        keyCallback.close();
        mouseButtonCallback.close();
        cursorPosCallback.close();
        scrollCallback.close();
    }
}
