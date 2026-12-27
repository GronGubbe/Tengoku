package net.grongubbe.tengoku.client.render.ui.draw;

import org.joml.Vector4f;

public record RectCommand(float x, float y, float width, float height, Vector4f color) implements IUiDrawCommand {
}