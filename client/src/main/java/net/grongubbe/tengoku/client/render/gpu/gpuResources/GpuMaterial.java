package net.grongubbe.tengoku.client.render.gpu.gpuResources;

import net.grongubbe.tengoku.client.asset.assets.MaterialAsset;
import net.grongubbe.tengoku.client.asset.assets.TextureAsset;
import net.grongubbe.tengoku.client.image.ImageDecoder;
import net.grongubbe.tengoku.client.enums.material.AlphaMode;
import net.grongubbe.tengoku.client.render.gpu.IGpuResource;
import net.grongubbe.tengoku.client.render.gpu.shader.Uniforms;
import net.grongubbe.tengoku.common.io.ResourceLoader;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.io.IOException;

import static org.lwjgl.opengl.GL11C.GL_RGBA8;
import static org.lwjgl.opengl.GL21C.GL_SRGB8_ALPHA8;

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

    public static GpuMaterial fromMaterialAsset(MaterialAsset materialAsset) {
        GpuTexture baseColorTexture = null;
        GpuTexture metallicRoughnessTexture = null;
        GpuTexture normalTexture = null;
        GpuTexture occlusionTexture = null;
        GpuTexture emissiveTexture = null;

        try {
            baseColorTexture = materialAsset.getBaseColorTexture() != null
                    ? createTexture(materialAsset.getBaseColorTexture(), GL_SRGB8_ALPHA8)
                    : createDefaultBaseColorTexture();
            metallicRoughnessTexture = materialAsset.getMetallicRoughnessTexture() != null
                    ? createTexture(materialAsset.getMetallicRoughnessTexture(), GL_RGBA8)
                    : createMetallicRoughnessTexture();
            normalTexture = materialAsset.getNormalTexture() != null
                    ? createTexture(materialAsset.getNormalTexture(), GL_RGBA8)
                    : createNormalTexture();
            occlusionTexture = createTexture(materialAsset.getOcclusionTexture(), GL_RGBA8);
            emissiveTexture = createTexture(materialAsset.getEmissiveTexture(), GL_SRGB8_ALPHA8);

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
        } catch (RuntimeException | Error e) {
            closeTextures(emissiveTexture, occlusionTexture, normalTexture, metallicRoughnessTexture, baseColorTexture);

            throw e;
        }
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

    private static GpuTexture createTexture(TextureAsset textureAsset, int internalFormat) {
        return textureAsset == null ? null : GpuTexture.fromTextureAsset(textureAsset, internalFormat);
    }

    private static GpuTexture createDefaultBaseColorTexture() {
        ImageDecoder.DecodedImage decodedImage;

        try {
            decodedImage = ImageDecoder.decodeImage(ResourceLoader.readBytes("textures/defaultBaseColorTexture.png"));
        } catch (IOException e) {
            throw new RuntimeException("Failed to load default base color texture", e);
        }

        TextureAsset textureAsset = TextureAsset.builder().width(decodedImage.width()).height(decodedImage.height()).pixelData(decodedImage.pixelData()).build();
        return createTexture(textureAsset, GL_SRGB8_ALPHA8);
    }

    private static GpuTexture createMetallicRoughnessTexture() {
        ImageDecoder.DecodedImage decodedImage;

        try {
            decodedImage = ImageDecoder.decodeImage(ResourceLoader.readBytes("textures/defaultMetallicRoughnessTexture.png"));
        } catch (IOException e) {
            throw new RuntimeException("Failed to load default metallic roughness texture", e);
        }

        TextureAsset textureAsset = TextureAsset.builder().width(decodedImage.width()).height(decodedImage.height()).pixelData(decodedImage.pixelData()).build();
        return createTexture(textureAsset, GL_RGBA8);
    }

    private static GpuTexture createNormalTexture() {
        ImageDecoder.DecodedImage decodedImage;

        try {
            decodedImage = ImageDecoder.decodeImage(ResourceLoader.readBytes("textures/defaultNormalTexture.png"));
        } catch (IOException e) {
            throw new RuntimeException("Failed to load default normal texture", e);
        }

        TextureAsset textureAsset = TextureAsset.builder().width(decodedImage.width()).height(decodedImage.height()).pixelData(decodedImage.pixelData()).build();
        return createTexture(textureAsset, GL_RGBA8);
    }

    private static void closeTextures(GpuTexture... textures) {
        for (GpuTexture texture : textures) {
            if (texture != null) {
                texture.close();
            }
        }
    }

    @Override
    public void close() {
        closeTextures(emissiveTexture, occlusionTexture, normalTexture, metallicRoughnessTexture, baseColorTexture);
    }
}
