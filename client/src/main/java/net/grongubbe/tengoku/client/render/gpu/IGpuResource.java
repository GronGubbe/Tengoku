package net.grongubbe.tengoku.client.render.gpu;

import net.grongubbe.tengoku.client.asset.IAsset;

public interface IGpuResource<A extends IAsset> extends AutoCloseable {
    @Override
    void close();
}