package net.grongubbe.tengoku.client.render.ui.draw;

import net.grongubbe.tengoku.client.render.ui.text.Font;
import org.joml.Vector4f;

public record TextCommand(float x, float y, String text, Font font, int scale, Vector4f color) implements IUiDrawCommand {
}