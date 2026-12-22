package net.grongubbe.tengoku.client.render.pass;

import net.grongubbe.tengoku.client.asset.assets.ShaderAsset;
import net.grongubbe.tengoku.client.render.RenderConstants;
import net.grongubbe.tengoku.client.render.gpu.GpuResourceCache;
import net.grongubbe.tengoku.client.render.gpu.RenderTarget;
import net.grongubbe.tengoku.client.render.gpu.glObjects.FrameBufferObject;
import net.grongubbe.tengoku.client.render.gpu.glObjects.VertexArrayObject;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuShader;
import net.grongubbe.tengoku.client.render.gpu.shader.Uniforms;

import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL30C.GL_FRAMEBUFFER_SRGB;

public final class FinalPass implements AutoCloseable {
    private final GpuShader shader;
    private final VertexArrayObject fullscreenVao;

    public FinalPass(ShaderAsset shader, GpuResourceCache gpuResourceCache) {
        this.shader = gpuResourceCache.getOrCreate(shader, GpuShader.class, GpuShader::fromAsset);
        fullscreenVao = new VertexArrayObject();
    }

    public void render(RenderTarget source, int width, int height) {
        FrameBufferObject.unbind();
        glViewport(0, 0, width, height);
        glDisable(GL_DEPTH_TEST);
        glDisable(GL_FRAMEBUFFER_SRGB);

        shader.bind();

        int sourceColorTextureUnit = RenderConstants.SOURCE_COLOR_TEXTURE_UNIT;
        source.bindColorTexture(sourceColorTextureUnit);
        shader.setUniform(Uniforms.SOURCE_COLOR, sourceColorTextureUnit);

        fullscreenVao.bind();
        glDrawArrays(GL_TRIANGLES, 0, 3);
        fullscreenVao.unbind();

        shader.unbind();
    }

    @Override
    public void close() {
        shader.unbind();
        fullscreenVao.close();
    }
}