package net.grongubbe.tengoku.client.asset.loaders;

import net.grongubbe.tengoku.client.asset.assets.TextureAsset;
import net.grongubbe.tengoku.client.enums.texture.ColorSpace;
import net.grongubbe.tengoku.client.image.ImageDecoder;
import net.grongubbe.tengoku.common.io.ResourceLoader;

import java.io.IOException;
import java.util.Objects;

public final class TextureLoader {
    public static TextureAsset load(String path, ColorSpace colorSpace) {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(colorSpace, "colorSpace");

        ImageDecoder.DecodedImage decodedImage;

        try {
            decodedImage = ImageDecoder.decodeImage(ResourceLoader.readBytes(path));
        } catch (IOException e) {
            throw new RuntimeException("Failed to load texture " + path, e);
        }

        return TextureAsset.builder()
                .width(decodedImage.width())
                .height(decodedImage.height())
                .pixelData(decodedImage.pixelData())
                .colorSpace(colorSpace)
                .build();
    }
}
