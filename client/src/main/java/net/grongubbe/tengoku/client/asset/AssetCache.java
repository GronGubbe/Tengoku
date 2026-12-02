package net.grongubbe.tengoku.client.asset;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class AssetCache {
    private final Map<String, IAsset> assets = new HashMap<>();

    public <T extends IAsset> T load(String path, Class<T> assetType, IAssetLoader<T> loader) throws IOException {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(assetType, "assetType");
        Objects.requireNonNull(loader, "loader");

        IAsset cached = assets.get(path);

        if (cached != null) {
            if (!assetType.isInstance(cached)) {
                throw new IllegalStateException("Asset at path '" + path + "' is already cached as " + cached.getClass().getSimpleName() + ", not " + assetType.getSimpleName());
            }

            return assetType.cast(cached);
        }

        T asset = assetType.cast(Objects.requireNonNull(loader.load(path), "Asset loader returned null"));

        assets.put(path, asset);

        return asset;
    }

    @FunctionalInterface
    public interface IAssetLoader<T extends IAsset> {
        T load(String path) throws IOException;
    }
}