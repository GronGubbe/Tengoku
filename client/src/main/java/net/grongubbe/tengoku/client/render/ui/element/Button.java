package net.grongubbe.tengoku.client.render.ui.element;

import net.grongubbe.tengoku.client.render.ui.draw.IUiDrawCommand;
import net.grongubbe.tengoku.client.render.ui.draw.RectCommand;
import net.grongubbe.tengoku.client.render.ui.UiElement;
import org.joml.Vector4f;

import java.util.List;

public final class Button extends UiElement {
    private final Vector4f color;
    private final Vector4f hoverColor;
    private final Runnable action;

    public Button(Vector4f color, Vector4f hoverColor, Runnable action) {
        this.color = new Vector4f(color);
        this.hoverColor = new Vector4f(hoverColor);
        this.action = action;
    }

    @Override
    protected void drawSelf(List<IUiDrawCommand> commands) {
        commands.add(new RectCommand(x(), y(), width(), height(), isHovered() ? hoverColor : color));
    }

    @Override
    protected boolean onClick() {
        action.run();
        return true;
    }
}