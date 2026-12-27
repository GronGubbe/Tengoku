package net.grongubbe.tengoku.client.render.ui;

import net.grongubbe.tengoku.client.render.ui.draw.IUiDrawCommand;
import org.joml.Vector2f;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class UiElement {
    private UiElement parent;
    private final List<UiElement> children = new ArrayList<>();

    private final Vector2f anchor = new Vector2f();
    private final Vector2f offset = new Vector2f();
    private final Vector2f size = new Vector2f();
    private boolean visible = true;

    private float x;
    private float y;
    private float width;
    private float height;

    private boolean hovered;
    private boolean hitTestable = true;

    public final void addChild(UiElement child) {
        if (child.parent != null) {
            throw new IllegalArgumentException("Child already has a parent");
        }

        child.parent = this;
        children.add(child);
    }

    public final void layout(float parentX, float parentY, float parentWidth, float parentHeight) {
        width = size.x;
        height = size.y;
        x = parentX + anchor.x * (parentWidth - width) + offset.x;
        y = parentY + anchor.y * (parentHeight - height) + offset.y;

        arrangeChildren();
    }

    protected void arrangeChildren() {
        for (UiElement child : children) {
            child.layout(x, y, width, height);
        }
    }

    public final void draw(List<IUiDrawCommand> commands) {
        if (!visible) {
            return;
        }

        drawSelf(commands);

        for (UiElement child : children) {
            child.draw(commands);
        }
    }

    protected void drawSelf(List<IUiDrawCommand> commands) {
    }

    public final List<UiElement> children() {
        return Collections.unmodifiableList(children);
    }

    public final UiElement findElementAt(float px, float py) {
        if (!visible) {
            return null;
        }

        for (int i = children.size() - 1; i >= 0; i--) {
            UiElement hit = children.get(i).findElementAt(px, py);
            if (hit != null) {
                return hit;
            }
        }

        boolean inside = px >= x && px < x + width && py >= y && py < y + height;
        return hitTestable && inside ? this : null;
    }

    public final void setAnchor(float x, float y) {
        anchor.set(x, y);
    }

    public final void setOffset(float x, float y) {
        offset.set(x, y);
    }

    public final void setSize(float width, float height) {
        size.set(width, height);
    }

    final void setHovered(boolean hovered) {
        this.hovered = hovered;
    }

    public final void setHitTestable(boolean hitTestable) {
        this.hitTestable = hitTestable;
    }

    protected final float x() {
        return x;
    }

    protected final float y() {
        return y;
    }

    protected final float width() {
        return width;
    }

    protected final float height() {
        return height;
    }

    protected boolean onClick() {
        return false;
    }

    protected final boolean isHovered() {
        return hovered;
    }

    final UiElement parent() {
        return parent;
    }
}