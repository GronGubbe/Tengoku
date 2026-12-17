package net.grongubbe.tengoku.client.asset.loaders;

import net.grongubbe.tengoku.client.asset.assets.ShaderAsset;
import net.grongubbe.tengoku.common.io.ResourceLoader;

import java.io.IOException;
import java.util.Objects;

public final class ShaderLoader {
    public static ShaderAsset load(String path) throws IOException {
        Objects.requireNonNull(path, "path");

        return new ShaderAsset(
                path,
                ResourceLoader.readString(path + ".vert"),
                ResourceLoader.readString(path + ".frag")
        );
    }
}
