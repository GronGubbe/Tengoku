package net.grongubbe.tengoku.client.render.pass;

import net.grongubbe.tengoku.client.asset.assets.ShaderAsset;
import net.grongubbe.tengoku.client.render.RenderConstants;
import net.grongubbe.tengoku.client.render.gpu.GpuResourceCache;
import net.grongubbe.tengoku.client.render.gpu.RenderTarget;
import net.grongubbe.tengoku.client.render.gpu.glObjects.VertexArrayObject;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuShader;
import net.grongubbe.tengoku.client.render.gpu.shader.Uniforms;

import static org.lwjgl.opengl.GL11C.*;

public final class EncodePass implements AutoCloseable {
    private final GpuShader shader;
    private final VertexArrayObject fullscreenVao;

    public EncodePass(ShaderAsset shader, GpuResourceCache gpuResourceCache) {
        this.shader = gpuResourceCache.getOrCreate(shader, GpuShader.class, GpuShader::fromAsset);
        fullscreenVao = new VertexArrayObject();
    }

    public void render(RenderTarget source, RenderTarget target) {
        target.bind();
        glDisable(GL_DEPTH_TEST);

        shader.bind();

        int sceneColorTextureUnit = RenderConstants.SCENE_COLOR_TEXTURE_UNIT;
        source.bindColorTexture(sceneColorTextureUnit);
        shader.setUniform(Uniforms.SCENE_COLOR, sceneColorTextureUnit);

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
