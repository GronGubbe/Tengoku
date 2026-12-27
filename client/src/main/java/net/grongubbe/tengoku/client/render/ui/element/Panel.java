package net.grongubbe.tengoku.client.render.ui.element;

import net.grongubbe.tengoku.client.render.ui.draw.IUiDrawCommand;
import net.grongubbe.tengoku.client.render.ui.draw.RectCommand;
import net.grongubbe.tengoku.client.render.ui.UiElement;
import org.joml.Vector4f;

import java.util.List;

public final class Panel extends UiElement {
    private final Vector4f color = new Vector4f();

    public Panel(Vector4f color) {
        this.color.set(color);
    }

    @Override
    protected void drawSelf(List<IUiDrawCommand> commands) {
        commands.add(new RectCommand(x(), y(), width(), height(), color));
    }
}
