package net.grongubbe.tengoku.client.asset.assets;

import java.util.Objects;

public record TextureDefaults(
        TextureAsset baseColor,
        TextureAsset metallicRoughness,
        TextureAsset normal,
        TextureAsset occlusion,
        TextureAsset emissive
) {
    public TextureDefaults {
        Objects.requireNonNull(baseColor, "baseColor");
        Objects.requireNonNull(metallicRoughness, "metallicRoughness");
        Objects.requireNonNull(normal, "normal");
        Objects.requireNonNull(occlusion, "occlusion");
        Objects.requireNonNull(emissive, "emissive");
    }
}
