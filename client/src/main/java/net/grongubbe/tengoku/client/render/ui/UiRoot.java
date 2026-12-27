package net.grongubbe.tengoku.client.render.ui;

import net.grongubbe.tengoku.client.input.Input;
import net.grongubbe.tengoku.client.input.MouseButton;
import net.grongubbe.tengoku.client.render.ui.draw.IUiDrawCommand;
import net.grongubbe.tengoku.client.render.ui.screen.Screen;

import java.util.List;

public final class UiRoot {
    private Screen screen;

    private UiElement hovered;
    private boolean wasDown;

    public void setScreen(Screen screen) {
        if (hovered != null) {
            hovered.setHovered(false);
            hovered = null;
        }

        this.screen = screen;
    }

    public void update(int windowWidth, int windowHeight, List<IUiDrawCommand> commands) {
        if (screen == null) {
            return;
        }

        screen.setSize(windowWidth, windowHeight);
        screen.layout(0, 0, windowWidth, windowHeight);
        screen.draw(commands);
    }

    public Screen getScreen() {
        return screen;
    }

    public void handleInput(Input input, float scaleX, float scaleY) {
        if (screen == null) {
            return;
        }

        UiElement target = screen.findElementAt((float) (input.getMouseX() * scaleX), (float) (input.getMouseY() * scaleY));

        if (hovered != null) {
            hovered.setHovered(false);
        }

        hovered = target;

        if (hovered != null) {
            hovered.setHovered(true);
        }

        boolean down = input.isMouseButtonDown(MouseButton.MB1);

        if (down && !wasDown) {
            for (UiElement e = target; e != null; e = e.parent()) {
                if (e.onClick()) {
                    break;
                }
            }
        }

        wasDown = down;
    }
}
