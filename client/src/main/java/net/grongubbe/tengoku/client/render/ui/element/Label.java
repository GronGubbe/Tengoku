package net.grongubbe.tengoku.client.render.ui.element;

import net.grongubbe.tengoku.client.render.ui.text.Font;
import net.grongubbe.tengoku.client.render.ui.draw.IUiDrawCommand;
import net.grongubbe.tengoku.client.render.ui.draw.TextCommand;
import net.grongubbe.tengoku.client.render.ui.UiElement;
import org.joml.Vector4f;

import java.util.List;
import java.util.Objects;

public final class Label extends UiElement {
    private final Font font;
    private final Vector4f color;
    private final int scale;
    private String text;

    public Label(String text, Font font, int scale, Vector4f color) {
        this.font = Objects.requireNonNull(font, "font");
        this.scale = scale;
        this.color = new Vector4f(color);

        setHitTestable(false);
        setText(text);
    }

    public final void setText(String text) {
        this.text = Objects.requireNonNull(text, "text");
        setSize(font.textWidth(text) * scale, font.glyphHeight() * scale);
    }

    @Override
    protected void drawSelf(List<IUiDrawCommand> commands) {
        commands.add(new TextCommand(Math.round(x()), Math.round(y()), text, font, scale, color));
    }
}