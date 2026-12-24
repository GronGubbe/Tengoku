package net.grongubbe.tengoku.client.render.pass;

import net.grongubbe.tengoku.client.asset.assets.ShaderAsset;
import net.grongubbe.tengoku.client.render.RenderConstants;
import net.grongubbe.tengoku.client.render.gpu.GpuResourceCache;
import net.grongubbe.tengoku.client.render.gpu.RenderTarget;
import net.grongubbe.tengoku.client.render.gpu.glObjects.FrameBufferObject;
import net.grongubbe.tengoku.client.render.gpu.glObjects.VertexArrayObject;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuShader;
import net.grongubbe.tengoku.client.render.gpu.shader.Uniforms;
import org.joml.Vector2f;

import java.util.Objects;

import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL30C.GL_FRAMEBUFFER_SRGB;

public final class FullscreenPass implements AutoCloseable {
    private final GpuShader shader;
    private final VertexArrayObject vao;

    private RenderTarget output;

    public FullscreenPass(ShaderAsset shader, GpuResourceCache gpuResourceCache) {
        this.shader = gpuResourceCache.getOrCreate(shader, GpuShader.class, GpuShader::fromAsset);

        vao = new VertexArrayObject();
    }

    public void resize(int width, int height) {
        if (output == null) {
            output = new RenderTarget(width, height, true, false);
        } else {
            output.resize(width, height);
        }
    }

    public RenderTarget render(RenderTarget source) {
        output.bind();
        glDisable(GL_DEPTH_TEST);

        draw(source);

        return output;
    }

    public void renderToWindow(RenderTarget source, int width, int height) {
        FrameBufferObject.unbind();
        glViewport(0, 0, width, height);
        glDisable(GL_DEPTH_TEST);
        glDisable(GL_FRAMEBUFFER_SRGB);

        draw(source);
    }

    private void draw(RenderTarget source) {
        shader.bind();

        int unit = RenderConstants.SOURCE_TEXTURE_UNIT;
        source.bindColorTexture(unit);
        shader.setUniform(Uniforms.SOURCE, unit);
        shader.setUniform(Uniforms.TEXEL_SIZE, new Vector2f(1.0f / source.getWidth(), 1.0f / source.getHeight()));

        vao.bind();
        glDrawArrays(GL_TRIANGLES, 0, 3);
        vao.unbind();

        shader.unbind();
    }

    @Override
    public void close() {
        shader.unbind();
        vao.close();

        if (output != null) {
            output.close();
        }
    }
}