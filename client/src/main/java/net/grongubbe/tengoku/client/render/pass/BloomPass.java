package net.grongubbe.tengoku.client.render.pass;

import net.grongubbe.tengoku.client.asset.assets.ShaderAsset;
import net.grongubbe.tengoku.client.options.Options;
import net.grongubbe.tengoku.client.render.RenderConstants;
import net.grongubbe.tengoku.client.render.gpu.GpuResourceCache;
import net.grongubbe.tengoku.client.render.gpu.RenderTarget;
import net.grongubbe.tengoku.client.render.gpu.glObjects.VertexArrayObject;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuShader;
import net.grongubbe.tengoku.client.render.gpu.shader.Uniforms;

import java.util.ArrayList;
import java.util.List;

import static org.lwjgl.opengl.GL11C.*;

public final class BloomPass implements AutoCloseable {
    private final List<RenderTarget> targets = new ArrayList<>();
    private RenderTarget output;

    private final GpuShader downsampleShader;
    private final GpuShader upsampleShader;
    private final GpuShader compositeShader;

    private final VertexArrayObject vao;
    private final int levels;

    public BloomPass(ShaderAsset downsampleShader, ShaderAsset upsampleShader, ShaderAsset compositeShader, GpuResourceCache gpuResourceCache, int levels) {
        this.downsampleShader = gpuResourceCache.getOrCreate(downsampleShader, GpuShader.class, GpuShader::fromAsset);
        this.upsampleShader = gpuResourceCache.getOrCreate(upsampleShader, GpuShader.class, GpuShader::fromAsset);
        this.compositeShader = gpuResourceCache.getOrCreate(compositeShader, GpuShader.class, GpuShader::fromAsset);

        vao = new VertexArrayObject();
        this.levels = levels;
    }

    public void resize(int width, int height) {
        if (output == null) {
            output = new RenderTarget(width, height, true, false);
        } else {
            output.resize(width, height);
        }

        for (int i = 0; i < levels; i++) {
            int w = Math.max(width >> (i + 1), 1);
            int h = Math.max(height >> (i + 1), 1);

            if (i < targets.size()) {
                targets.get(i).resize(w, h);
            } else {
                targets.add(new RenderTarget(w, h, true, false));
            }
        }
    }

    public RenderTarget render(RenderTarget source) {
        int unit = RenderConstants.SOURCE_TEXTURE_UNIT;
        int bloomUnit = RenderConstants.BLOOM_TEXTURE_UNIT;

        vao.bind();

        downsampleShader.bind();
        downsampleShader.setUniform(Uniforms.SOURCE, unit);

        RenderTarget current = source;
        for (RenderTarget target : targets) {
            draw(current, target, unit);
            current = target;
        }

        upsampleShader.bind();
        upsampleShader.setUniform(Uniforms.SOURCE, unit);

        glEnable(GL_BLEND);
        glBlendFunc(GL_ONE, GL_ONE);
        for (int i = levels - 1; i > 0; i--) {
            draw(targets.get(i), targets.get(i - 1), unit);
        }
        glDisable(GL_BLEND);

        compositeShader.bind();
        compositeShader.setUniform(Uniforms.SOURCE, unit);
        compositeShader.setUniform(Uniforms.BLOOM, bloomUnit);
        compositeShader.setUniform(Uniforms.BLOOM_LEVELS, levels);
        compositeShader.setUniform(Uniforms.BLOOM_STRENGTH, Options.BLOOM_STRENGTH.getValue());

        targets.getFirst().bindColorTexture(bloomUnit);
        draw(source, output, unit);

        compositeShader.unbind();
        vao.unbind();

        return output;
    }

    private void draw(RenderTarget source, RenderTarget destination, int unit) {
        destination.bind();
        glViewport(0, 0, destination.getWidth(), destination.getHeight());
        source.bindColorTexture(unit);
        glDrawArrays(GL_TRIANGLES, 0, 3);
    }

    @Override
    public void close() {
        vao.close();

        if (output != null) {
            output.close();
        }

        for (RenderTarget target : targets) {
            target.close();
        }

        targets.clear();
    }
}