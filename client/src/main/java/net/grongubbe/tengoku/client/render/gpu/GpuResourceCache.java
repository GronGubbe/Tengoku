package net.grongubbe.tengoku.client.render.gpu;

import net.grongubbe.tengoku.client.asset.IAsset;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public final class GpuResourceCache implements AutoCloseable {
    private final Map<Class<? extends IGpuResource<?>>, IdentityHashMap<IAsset, IGpuResource<?>>> resources = new HashMap<>();

    public <A extends IAsset, G extends IGpuResource<A>> G getOrCreate(A asset, Class<G> resourceType, Function<? super A, ? extends G> factory) {
        Objects.requireNonNull(asset, "asset");
        Objects.requireNonNull(resourceType, "resourceType");
        Objects.requireNonNull(factory, "factory");

        IdentityHashMap<IAsset, IGpuResource<?>> resourceMap = resources.computeIfAbsent(resourceType, _ -> new IdentityHashMap<>());

        IGpuResource<?> existing = resourceMap.get(asset);

        if (existing != null) {
            return resourceType.cast(existing);
        }

        G created = factory.apply(asset);
        resourceMap.put(asset, created);

        return created;
    }

    @Override
    public void close() {
        for (IdentityHashMap<IAsset, IGpuResource<?>> resourceMap : resources.values()) {
            for (IGpuResource<?> gpuResource : resourceMap.values()) {
                gpuResource.close();
            }
        }

        resources.clear();
    }
}
