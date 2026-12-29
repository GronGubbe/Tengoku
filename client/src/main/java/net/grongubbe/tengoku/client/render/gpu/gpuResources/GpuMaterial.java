package net.grongubbe.tengoku.client.render.gpu.gpuResources;

import net.grongubbe.tengoku.client.asset.assets.MaterialAsset;
import net.grongubbe.tengoku.client.asset.assets.TextureAsset;
import net.grongubbe.tengoku.client.asset.assets.TextureDefaults;
import net.grongubbe.tengoku.client.enums.material.AlphaMode;
import net.grongubbe.tengoku.client.render.gpu.GpuResourceCache;
import net.grongubbe.tengoku.client.render.gpu.IGpuResource;
import net.grongubbe.tengoku.client.render.gpu.shader.Uniforms;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class GpuMaterial implements IGpuResource<MaterialAsset> {
    private final Vector4f baseColorFactor;
    private final GpuTexture baseColorTexture;
    private final int baseColorTexCoord;

    private final float metallicFactor;
    private final float roughnessFactor;
    private final GpuTexture metallicRoughnessTexture;
    private final int metallicRoughnessTexCoord;

    private final GpuTexture normalTexture;
    private final int normalTexCoord;
    private final float normalScale;

    private final GpuTexture occlusionTexture;
    private final int occlusionTexCoord;
    private final float occlusionStrength;

    private final Vector3f emissiveFactor;
    private final GpuTexture emissiveTexture;
    private final int emissiveTexCoord;

    private final AlphaMode alphaMode;
    private final float alphaCutoff;
    private final boolean doubleSided;

    private GpuMaterial(
            Vector4f baseColorFactor,
            GpuTexture baseColorTexture,
            int baseColorTexCoord,
            float metallicFactor,
            float roughnessFactor,
            GpuTexture metallicRoughnessTexture,
            int metallicRoughnessTexCoord,
            GpuTexture normalTexture,
            int normalTexCoord,
            float normalScale,
            GpuTexture occlusionTexture,
            int occlusionTexCoord,
            float occlusionStrength,
            Vector3f emissiveFactor,
            GpuTexture emissiveTexture,
            int emissiveTexCoord,
            AlphaMode alphaMode,
            float alphaCutoff,
            boolean doubleSided
    ) {
        this.baseColorFactor = new Vector4f(baseColorFactor);
        this.baseColorTexture = baseColorTexture;
        this.baseColorTexCoord = baseColorTexCoord;

        this.metallicFactor = metallicFactor;
        this.roughnessFactor = roughnessFactor;
        this.metallicRoughnessTexture = metallicRoughnessTexture;
        this.metallicRoughnessTexCoord = metallicRoughnessTexCoord;

        this.normalTexture = normalTexture;
        this.normalTexCoord = normalTexCoord;
        this.normalScale = normalScale;

        this.occlusionTexture = occlusionTexture;
        this.occlusionTexCoord = occlusionTexCoord;
        this.occlusionStrength = occlusionStrength;

        this.emissiveFactor = new Vector3f(emissiveFactor);
        this.emissiveTexture = emissiveTexture;
        this.emissiveTexCoord = emissiveTexCoord;

        this.alphaMode = alphaMode;
        this.alphaCutoff = alphaCutoff;
        this.doubleSided = doubleSided;
    }

    public static GpuMaterial fromAsset(MaterialAsset materialAsset, GpuResourceCache gpuResourceCache, TextureDefaults defaults) {
        GpuTexture baseColorTexture = getTexture(materialAsset.getBaseColorTexture(), defaults.baseColor(), gpuResourceCache);
        GpuTexture metallicRoughnessTexture = getTexture(materialAsset.getMetallicRoughnessTexture(), defaults.metallicRoughness(), gpuResourceCache);
        GpuTexture normalTexture = getTexture(materialAsset.getNormalTexture(), defaults.normal(), gpuResourceCache);
        GpuTexture occlusionTexture = getTexture(materialAsset.getOcclusionTexture(), defaults.occlusion(), gpuResourceCache);
        GpuTexture emissiveTexture = getTexture(materialAsset.getEmissiveTexture(), defaults.emissive(), gpuResourceCache);

        return new GpuMaterial(
                materialAsset.getBaseColorFactor(),
                baseColorTexture,
                materialAsset.getBaseColorTexCoord(),

                materialAsset.getMetallicFactor(),
                materialAsset.getRoughnessFactor(),
                metallicRoughnessTexture,
                materialAsset.getMetallicRoughnessTexCoord(),

                normalTexture,
                materialAsset.getNormalTexCoord(),
                materialAsset.getNormalScale(),

                occlusionTexture,
                materialAsset.getOcclusionTexCoord(),
                materialAsset.getOcclusionStrength(),

                materialAsset.getEmissiveFactor(),
                emissiveTexture,
                materialAsset.getEmissiveTexCoord(),

                materialAsset.getAlphaMode(),
                materialAsset.getAlphaCutoff(),
                materialAsset.isDoubleSided()
        );
    }

    private static GpuTexture getTexture(TextureAsset texture, TextureAsset defaultTexture, GpuResourceCache gpuResourceCache) {
        TextureAsset resolvedTexture = texture != null ? texture : defaultTexture;
        return gpuResourceCache.getOrCreate(resolvedTexture, GpuTexture.class, GpuTexture::fromAsset);
    }

    public void bind(GpuShader shader) {
        shader.setUniform(Uniforms.BASE_COLOR_FACTOR, baseColorFactor);
        shader.setUniform(Uniforms.BASE_COLOR_TEXTURE, 0);
        baseColorTexture.bind(0);

        shader.setUniform(Uniforms.METALLIC_FACTOR, metallicFactor);
        shader.setUniform(Uniforms.ROUGHNESS_FACTOR, roughnessFactor);
        shader.setUniform(Uniforms.METALLIC_ROUGHNESS_TEXTURE, 1);
        metallicRoughnessTexture.bind(1);

        shader.setUniform(Uniforms.NORMAL_TEXTURE, 2);
        normalTexture.bind(2);
        shader.setUniform(Uniforms.NORMAL_SCALE, normalScale);
    }

    public boolean isDoubleSided() {
        return doubleSided;
    }

    @Override
    public void close() {
    }
}
