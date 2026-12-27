package net.grongubbe.tengoku.client.render;

import net.grongubbe.tengoku.client.asset.AssetCache;
import net.grongubbe.tengoku.client.asset.assets.ShaderAsset;
import net.grongubbe.tengoku.client.asset.assets.TextureAsset;
import net.grongubbe.tengoku.client.asset.loaders.ShaderLoader;
import net.grongubbe.tengoku.client.asset.loaders.TextureLoader;
import net.grongubbe.tengoku.client.enums.texture.ColorSpace;
import net.grongubbe.tengoku.client.enums.texture.MagFilter;
import net.grongubbe.tengoku.client.enums.texture.MinFilter;
import net.grongubbe.tengoku.client.enums.texture.WrapMode;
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
    private final UiPass uiPass;

    private int width;
    private int height;

    private RenderTarget sceneTarget;

    public Renderer(AssetCache assetCache, GpuResourceCache gpuResourceCache, int shadowMapSize) {
        GL.createCapabilities();
        glEnable(GL_TEXTURE_CUBE_MAP_SEAMLESS);
        glClearColor(0.0f, 0.0f, 0.0f, 1.0f);

        ShaderAsset depthShader = loadShader(assetCache, "shaders/depth", "shaders/depth.vert", "shaders/depth.frag");
        ShaderAsset sceneShader = loadShader(assetCache, "shaders/scene", "shaders/scene.vert", "shaders/scene.frag");
        ShaderAsset bloomShader = loadShader(assetCache, "shaders/bloom", "shaders/fullscreen.vert", "shaders/bloom.frag");
        ShaderAsset bloomUpsampleShader = loadShader(assetCache, "shaders/bloomUpsample", "shaders/fullscreen.vert", "shaders/bloomUpsample.frag");
        ShaderAsset bloomCompositeShader = loadShader(assetCache, "shaders/bloomComposite", "shaders/fullscreen.vert", "shaders/bloomComposite.frag");
        ShaderAsset tonemapShader = loadShader(assetCache, "shaders/tonemap", "shaders/fullscreen.vert", "shaders/tonemap.frag");
        ShaderAsset encodeShader = loadShader(assetCache, "shaders/encode", "shaders/fullscreen.vert", "shaders/encode.frag");
        ShaderAsset fxaaShader = loadShader(assetCache, "shaders/fxaa", "shaders/fullscreen.vert", "shaders/fxaa.frag");
        ShaderAsset ditherShader = loadShader(assetCache, "shaders/dither", "shaders/fullscreen.vert", "shaders/dither.frag");
        ShaderAsset uiShader = loadShader(assetCache, "shaders/ui", "shaders/ui.vert", "shaders/ui.frag");

        shadowPass = new ShadowPass(depthShader, gpuResourceCache, shadowMapSize);
        scenePass = new ScenePass(sceneShader, gpuResourceCache);
        bloomPass = new BloomPass(bloomShader, bloomUpsampleShader, bloomCompositeShader, gpuResourceCache, 5);
        tonemapPass = new FullscreenPass(tonemapShader,  gpuResourceCache);
        encodePass = new FullscreenPass(encodeShader, gpuResourceCache);
        fxaaPass = new FullscreenPass(fxaaShader, gpuResourceCache);
        ditherPass = new FullscreenPass(ditherShader, gpuResourceCache);
        uiPass = new UiPass(uiShader, gpuResourceCache);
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
        uiPass.render(width, height, renderFrame.uiCommands());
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

    private ShaderAsset loadShader(AssetCache assetCache, String key, String vert, String frag) {
        try {
            return assetCache.load(key, ShaderAsset.class, _ -> ShaderLoader.load(vert, frag));
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load shader: " + key, e);
        }
    }

    private TextureAsset loadTexture(AssetCache assetCache, String path) {
        try {
            return assetCache.load(path, TextureAsset.class, _ ->
                    TextureLoader.load(path, ColorSpace.Linear, MagFilter.NEAREST, MinFilter.NEAREST, WrapMode.CLAMP_TO_EDGE, WrapMode.CLAMP_TO_EDGE)
            );
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load texture: " + path, e);
        }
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
        uiPass.close();

        if (sceneTarget != null) {
            sceneTarget.close();
        }
    }
}
