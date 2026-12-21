package net.grongubbe.tengoku.client.render;

import net.grongubbe.tengoku.client.asset.assets.ShaderAsset;
import net.grongubbe.tengoku.client.render.gpu.GpuResourceCache;
import net.grongubbe.tengoku.client.render.gpu.RenderTarget;
import net.grongubbe.tengoku.client.render.pass.PostPass;
import net.grongubbe.tengoku.client.render.pass.ScenePass;
import net.grongubbe.tengoku.client.render.pass.ShadowPass;
import org.lwjgl.opengl.GL;

import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL30C.GL_FRAMEBUFFER_SRGB;
import static org.lwjgl.opengl.GL32C.GL_TEXTURE_CUBE_MAP_SEAMLESS;

public final class Renderer implements AutoCloseable {
    private final ShadowPass shadowPass;
    private final ScenePass scenePass;
    private final PostPass postPass;

    private int width;
    private int height;

    private RenderTarget renderTarget;

    public Renderer(ShaderAsset sceneShader, ShaderAsset depthShader, ShaderAsset postShader, GpuResourceCache gpuResourceCache, int shadowMapSize) {
        GL.createCapabilities();
        glEnable(GL_FRAMEBUFFER_SRGB);
        glEnable(GL_TEXTURE_CUBE_MAP_SEAMLESS);
        glClearColor(0.0f, 0.0f, 0.0f, 1.0f);

        shadowPass = new ShadowPass(depthShader, gpuResourceCache, shadowMapSize);
        scenePass = new ScenePass(sceneShader, gpuResourceCache);
        postPass = new PostPass(postShader, gpuResourceCache);
    }

    public void render(RenderFrame renderFrame) {
        if (renderTarget == null) {
            return;
        }

        shadowPass.render(renderFrame);
        scenePass.render(renderFrame, shadowPass.getShadowMap(), renderTarget);
        postPass.render(renderTarget, width, height);
    }

    public void resize(int width, int height) {
        if (width == 0 || height == 0) {
            return;
        }

        this.width = width;
        this.height = height;

        if (renderTarget == null) {
            renderTarget = new RenderTarget(width, height);
        } else {
            renderTarget.resize(width, height);
        }
    }

    @Override
    public void close() {
        shadowPass.close();
        scenePass.close();
        postPass.close();

        if (renderTarget != null) {
            renderTarget.close();
        }
    }
}
