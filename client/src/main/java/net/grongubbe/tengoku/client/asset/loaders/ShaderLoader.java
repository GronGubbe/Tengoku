package net.grongubbe.tengoku.client.asset.loaders;

import net.grongubbe.tengoku.client.asset.assets.ShaderAsset;
import net.grongubbe.tengoku.common.io.ResourceLoader;

import java.io.IOException;
import java.util.Objects;

public final class ShaderLoader {
    public static ShaderAsset load(String vert, String frag) throws IOException {
        Objects.requireNonNull(vert, "vert");
        Objects.requireNonNull(frag, "frag");

        return new ShaderAsset(null, ResourceLoader.readString(vert), ResourceLoader.readString(frag));
    }
}
