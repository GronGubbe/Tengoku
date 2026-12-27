package net.grongubbe.tengoku.client.render.ui.text;

import net.grongubbe.tengoku.client.asset.assets.TextureAsset;

public record Font(TextureAsset texture, int glyphWidth, int glyphHeight) {
    public int columns() {
        return texture.getWidth() / glyphWidth;
    }

    public int rows() {
        return texture.getHeight() / glyphHeight;
    }

    public int textWidth(String text) {
        return text.length() * glyphWidth;
    }

    public int glyphIndex(char c) {
        boolean supported = (c >= 32 && c <= 126) || (c >= 160 && c <= 255);
        return (supported ? c : '?') - 32;
    }
}