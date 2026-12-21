package net.grongubbe.tengoku.client.render.gpu.gpuResources;

import net.grongubbe.tengoku.client.asset.assets.TextureAsset;
import net.grongubbe.tengoku.client.render.gpu.IGpuResource;
import net.grongubbe.tengoku.client.render.gpu.glObjects.GLTexture;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
import java.util.Objects;

import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL12C.GL_CLAMP_TO_EDGE;
import static org.lwjgl.opengl.GL13C.GL_TEXTURE0;
import static org.lwjgl.opengl.GL13C.glActiveTexture;
import static org.lwjgl.opengl.GL14C.GL_MIRRORED_REPEAT;
import static org.lwjgl.opengl.GL21C.GL_SRGB8_ALPHA8;

public final class GpuTexture implements IGpuResource<TextureAsset> {
    private final GLTexture texture;

    private GpuTexture(byte[] pixelData, int width, int height, int magFilter, int minFilter, int wrapS, int wrapT, int internalFormat) {
        GLTexture glTexture = null;
        ByteBuffer pixelBuffer = MemoryUtil.memAlloc(pixelData.length);

        try {
            pixelBuffer.put(pixelData).flip();

            glTexture = new GLTexture(width, height, GL_TEXTURE_2D, internalFormat, GL_RGBA, GL_UNSIGNED_BYTE, pixelBuffer);

            glTexture.bind();

            try {
                glTexture.setFilter(magFilter,  minFilter);
                glTexture.setWrap(wrapS, wrapT);

                switch (minFilter) {
                    case GL_NEAREST_MIPMAP_NEAREST,
                         GL_LINEAR_MIPMAP_NEAREST,
                         GL_NEAREST_MIPMAP_LINEAR,
                         GL_LINEAR_MIPMAP_LINEAR -> glTexture.generateMipmaps();

                    case GL_NEAREST, GL_LINEAR -> {
                    }

                    default -> throw new IllegalArgumentException("Unknown minification filter: " + minFilter);
                }
            } finally {
                glTexture.unbind();
            }

            texture = glTexture;

        } catch (RuntimeException | Error e) {
            if (glTexture != null) {
                glTexture.close();
            }

            throw e;
        } finally {
            MemoryUtil.memFree(pixelBuffer);
        }
    }

    public static GpuTexture fromAsset(TextureAsset textureAsset) {
        Objects.requireNonNull(textureAsset, "textureAsset");

        int magFilter = switch (textureAsset.getMagFilter()) {
            case NEAREST -> GL_NEAREST;
            case LINEAR -> GL_LINEAR;
        };

        int minFilter = switch (textureAsset.getMinFilter()) {
            case NEAREST -> GL_NEAREST;
            case LINEAR -> GL_LINEAR;
            case NEAREST_MIPMAP_NEAREST -> GL_NEAREST_MIPMAP_NEAREST;
            case LINEAR_MIPMAP_NEAREST -> GL_LINEAR_MIPMAP_NEAREST;
            case NEAREST_MIPMAP_LINEAR -> GL_NEAREST_MIPMAP_LINEAR;
            case LINEAR_MIPMAP_LINEAR -> GL_LINEAR_MIPMAP_LINEAR;
        };

        int wrapS = switch (textureAsset.getHorizontalWrap()) {
            case CLAMP_TO_EDGE -> GL_CLAMP_TO_EDGE;
            case MIRRORED_REPEAT -> GL_MIRRORED_REPEAT;
            case REPEAT -> GL_REPEAT;
        };

        int wrapT = switch (textureAsset.getVerticalWrap()) {
            case CLAMP_TO_EDGE -> GL_CLAMP_TO_EDGE;
            case MIRRORED_REPEAT -> GL_MIRRORED_REPEAT;
            case REPEAT -> GL_REPEAT;
        };

        int internalFormat = switch (textureAsset.getColorSpace()) {
            case SRGB -> GL_SRGB8_ALPHA8;
            case Linear -> GL_RGBA8;
        };

        return new GpuTexture(textureAsset.getPixelData(), textureAsset.getWidth(), textureAsset.getHeight(), magFilter, minFilter, wrapS, wrapT, internalFormat);
    }

    public void bind(int textureUnit) {
        glActiveTexture(GL_TEXTURE0 + textureUnit);
        texture.bind();
    }

    public void unbind(int textureUnit) {
        glActiveTexture(GL_TEXTURE0 + textureUnit);
        texture.unbind();
    }

    @Override
    public void close() {
        texture.close();
    }
}
