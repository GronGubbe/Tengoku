package net.grongubbe.tengoku.client.gltf;

import net.grongubbe.tengoku.client.asset.assets.ModelAsset;
import net.grongubbe.tengoku.common.io.ResourceLoader;

import java.io.IOException;

public final class GlbLoader {
    private final GlbReader reader = new GlbReader();
    private final GltfImporter importer = new GltfImporter();

    public ModelAsset load(String path) throws IOException {
        GlbData data = reader.read(ResourceLoader.readBytes(path));

        try {
            return importer.importModel(data);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Failed to import model '" + path + "': " + exception.getMessage(), exception);
        }
    }
}
