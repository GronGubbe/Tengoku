package net.grongubbe.tengoku.client.asset.loaders;

import net.grongubbe.tengoku.client.asset.assets.TextureAsset;
import net.grongubbe.tengoku.client.enums.texture.ColorSpace;
import net.grongubbe.tengoku.client.enums.texture.MagFilter;
import net.grongubbe.tengoku.client.enums.texture.MinFilter;
import net.grongubbe.tengoku.client.enums.texture.WrapMode;
import net.grongubbe.tengoku.client.image.ImageDecoder;
import net.grongubbe.tengoku.common.io.ResourceLoader;

import java.io.IOException;
import java.util.Objects;

public final class TextureLoader {
    public static TextureAsset load(String path, ColorSpace colorSpace) {
        return load(path, colorSpace, MagFilter.LINEAR, MinFilter.LINEAR_MIPMAP_LINEAR, WrapMode.REPEAT, WrapMode.REPEAT);
    }

    public static TextureAsset load(String path, ColorSpace colorSpace, MagFilter magFilter, MinFilter minFilter, WrapMode horizontalWrap, WrapMode verticalWrap) {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(colorSpace, "colorSpace");

        ImageDecoder.DecodedImage image;

        try {
            image = ImageDecoder.decodeImage(ResourceLoader.readBytes(path));
        } catch (IOException e) {
            throw new RuntimeException("Failed to load texture " + path, e);
        }

        return TextureAsset.builder()
                .width(image.width())
                .height(image.height())
                .pixelData(image.pixelData())
                .colorSpace(colorSpace)
                .magFilter(magFilter)
                .minFilter(minFilter)
                .horizontalWrap(horizontalWrap)
                .verticalWrap(verticalWrap)
                .build();
    }
}
