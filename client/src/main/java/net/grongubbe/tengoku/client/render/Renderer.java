package net.grongubbe.tengoku.client.render;

import net.grongubbe.tengoku.client.asset.AssetCache;
import net.grongubbe.tengoku.client.asset.assets.ShaderAsset;
import net.grongubbe.tengoku.client.asset.loaders.ShaderLoader;
import net.grongubbe.tengoku.client.options.Options;
import net.grongubbe.tengoku.client.render.gpu.GpuResourceCache;
import net.grongubbe.tengoku.client.render.gpu.RenderTarget;
import net.grongubbe.tengoku.client.render.pass.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL;

import java.io.IOException;
import java.io.UncheckedIOException;

import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL32C.GL_TEXTURE_CUBE_MAP_SEAMLESS;

public final class Renderer implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger(Renderer.class);

    private final ShadowPass shadowPass;
    private final ScenePass scenePass;
    private final BloomPass bloomPass;
    private final FullscreenPass tonemapPass;
    private final FullscreenPass encodePass;
    private final FullscreenPass fxaaPass;
    private final FullscreenPass ditherPass;

    private int width;
    private int height;

    private RenderTarget sceneTarget;

    public Renderer(AssetCache assetCache, GpuResourceCache gpuResourceCache, int shadowMapSize) {
        GL.createCapabilities();
        glEnable(GL_TEXTURE_CUBE_MAP_SEAMLESS);
        glClearColor(0.0f, 0.0f, 0.0f, 1.0f);

        ShaderAsset depthShader;
        ShaderAsset sceneShader;
        ShaderAsset bloomShader;
        ShaderAsset bloomUpsampleShader;
        ShaderAsset bloomCompositeShader;
        ShaderAsset tonemapShader;
        ShaderAsset encodeShader;
        ShaderAsset fxaaShader;
        ShaderAsset ditherShader;

        try {
            depthShader = assetCache.load("shaders/depth", ShaderAsset.class, ShaderLoader::load);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load depth shader", e);
        }

        try {
            sceneShader = assetCache.load("shaders/scene", ShaderAsset.class, ShaderLoader::load);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load scene shader", e);
        }

        try {
            bloomShader = assetCache.load("shaders/bloom", ShaderAsset.class, ShaderLoader::load);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load bloom shader", e);
        }

        try {
            bloomUpsampleShader = assetCache.load("shaders/bloomUpsample", ShaderAsset.class, ShaderLoader::load);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load bloomUpsample shader", e);
        }

        try {
            bloomCompositeShader = assetCache.load("shaders/bloomComposite", ShaderAsset.class, ShaderLoader::load);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load bloomComposite shader", e);
        }

        try {
            tonemapShader = assetCache.load("shaders/tonemap", ShaderAsset.class, ShaderLoader::load);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load tonemap shader", e);
        }

        try {
            encodeShader = assetCache.load("shaders/encode", ShaderAsset.class, ShaderLoader::load);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load encode shader", e);
        }

        try {
            fxaaShader = assetCache.load("shaders/fxaa", ShaderAsset.class, ShaderLoader::load);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load fxaa shader", e);
        }

        try {
            ditherShader = assetCache.load("shaders/dither", ShaderAsset.class, ShaderLoader::load);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load dither shader", e);
        }

        shadowPass = new ShadowPass(depthShader, gpuResourceCache, shadowMapSize);
        scenePass = new ScenePass(sceneShader, gpuResourceCache);
        bloomPass = new BloomPass(bloomShader, bloomUpsampleShader, bloomCompositeShader, gpuResourceCache, 5);
        tonemapPass = new FullscreenPass(tonemapShader,  gpuResourceCache);
        encodePass = new FullscreenPass(encodeShader, gpuResourceCache);
        fxaaPass = new FullscreenPass(fxaaShader, gpuResourceCache);
        ditherPass = new FullscreenPass(ditherShader, gpuResourceCache);
    }

    public void render(RenderFrame renderFrame) {
        if (sceneTarget == null) {
            LOGGER.warn("Tried to render without sceneTarget created");
            return;
        }

        shadowPass.render(renderFrame);
        scenePass.render(renderFrame, shadowPass.getShadowMap(), sceneTarget);

        RenderTarget image = sceneTarget;

        if (Options.BLOOM_ENABLED.getValue()) {
            image = bloomPass.render(image);
        }

        if (Options.TONEMAPPING_ENABLED.getValue()) {
            image = tonemapPass.render(image);
        }

        image = encodePass.render(image);

        if (Options.FXAA_ENABLED.getValue()) {
            image = fxaaPass.render(image);
        }

        ditherPass.renderToWindow(image, width, height);
    }

    public void resize(int width, int height) {
        if (width == 0 || height == 0) {
            return;
        }

        this.width = width;
        this.height = height;

        int targetWidth = Math.round(Math.max(width * Options.RENDER_SCALE.getValue(), 1));
        int targetHeight = Math.round(Math.max(height * Options.RENDER_SCALE.getValue(), 1));

        if (sceneTarget == null) {
            sceneTarget = new RenderTarget(targetWidth, targetHeight, true, true);
        } else {
            sceneTarget.resize(targetWidth, targetHeight);
        }

        bloomPass.resize(targetWidth, targetHeight);
        tonemapPass.resize(targetWidth, targetHeight);
        encodePass.resize(targetWidth, targetHeight);
        fxaaPass.resize(targetWidth, targetHeight);
    }

    @Override
    public void close() {
        shadowPass.close();
        scenePass.close();
        bloomPass.close();
        tonemapPass.close();
        encodePass.close();
        fxaaPass.close();
        ditherPass.close();

        if (sceneTarget != null) {
            sceneTarget.close();
        }
    }
}
