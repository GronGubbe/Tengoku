package net.grongubbe.tengoku.client.render;

import net.grongubbe.tengoku.client.asset.assets.ShaderAsset;
import net.grongubbe.tengoku.client.options.Options;
import net.grongubbe.tengoku.client.render.gpu.GpuResourceCache;
import net.grongubbe.tengoku.client.render.gpu.RenderTarget;
import net.grongubbe.tengoku.client.render.pass.*;
import org.lwjgl.opengl.GL;

import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL32C.GL_TEXTURE_CUBE_MAP_SEAMLESS;

public final class Renderer implements AutoCloseable {
    private final ShadowPass shadowPass;
    private final ScenePass scenePass;
    private final EncodePass encodePass;
    private final FxaaPass fxaaPass;
    private final FinalPass finalPass;

    private int width;
    private int height;

    private RenderTarget sceneTarget;
    private RenderTarget encodedTarget;
    private RenderTarget fxaaTarget;

    public Renderer(ShaderAsset sceneShader, ShaderAsset depthShader, ShaderAsset encodeShader, ShaderAsset fxaaShader, ShaderAsset finalShader, GpuResourceCache gpuResourceCache, int shadowMapSize) {
        GL.createCapabilities();
        glEnable(GL_TEXTURE_CUBE_MAP_SEAMLESS);
        glClearColor(0.0f, 0.0f, 0.0f, 1.0f);

        shadowPass = new ShadowPass(depthShader, gpuResourceCache, shadowMapSize);
        scenePass = new ScenePass(sceneShader, gpuResourceCache);
        encodePass = new EncodePass(encodeShader, gpuResourceCache);
        fxaaPass = new FxaaPass(fxaaShader, gpuResourceCache);
        finalPass = new FinalPass(finalShader, gpuResourceCache);
    }

    public void render(RenderFrame renderFrame) {
        if (sceneTarget == null || encodedTarget == null || fxaaTarget == null) {
            return;
        }

        shadowPass.render(renderFrame);
        scenePass.render(renderFrame, shadowPass.getShadowMap(), sceneTarget);
        encodePass.render(sceneTarget, encodedTarget);

        RenderTarget finalSource = encodedTarget;

        if (Options.FXAA_ENABLED.getValue()) {
            fxaaPass.render(encodedTarget, fxaaTarget);
            finalSource = fxaaTarget;
        }

        finalPass.render(finalSource, width, height);
    }

    public void resize(int width, int height) {
        if (width == 0 || height == 0) {
            return;
        }

        this.width = width;
        this.height = height;

        int targetWidth = Math.round(Math.max(width * Options.RENDER_SCALE.getValue(), 1));
        int targetHeight = Math.round(Math.max(height * Options.RENDER_SCALE.getValue(), 1));

        if (encodedTarget == null) {
            encodedTarget = new RenderTarget(targetWidth, targetHeight);
        } else {
            encodedTarget.resize(targetWidth, targetHeight);
        }

        if (sceneTarget == null) {
            sceneTarget = new RenderTarget(targetWidth, targetHeight);
        } else {
            sceneTarget.resize(targetWidth, targetHeight);
        }

        if (fxaaTarget == null) {
            fxaaTarget = new RenderTarget(targetWidth, targetHeight);
        } else  {
            fxaaTarget.resize(targetWidth, targetHeight);
        }
    }

    @Override
    public void close() {
        shadowPass.close();
        scenePass.close();
        encodePass.close();
        fxaaPass.close();
        finalPass.close();

        if (encodedTarget != null) {
            encodedTarget.close();
        }

        if (sceneTarget != null) {
            sceneTarget.close();
        }

        if (fxaaTarget != null) {
            fxaaTarget.close();
        }
    }
}
