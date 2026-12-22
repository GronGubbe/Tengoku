package net.grongubbe.tengoku.client;

import net.grongubbe.tengoku.client.asset.AssetCache;
import net.grongubbe.tengoku.client.asset.assets.ModelAsset;
import net.grongubbe.tengoku.client.asset.assets.ShaderAsset;
import net.grongubbe.tengoku.client.asset.assets.TextureAsset;
import net.grongubbe.tengoku.client.asset.assets.TextureDefaults;
import net.grongubbe.tengoku.client.asset.loaders.ShaderLoader;
import net.grongubbe.tengoku.client.asset.loaders.TextureLoader;
import net.grongubbe.tengoku.client.ecs.Entity;
import net.grongubbe.tengoku.client.ecs.ISystem;
import net.grongubbe.tengoku.client.ecs.World;
import net.grongubbe.tengoku.client.ecs.components.*;
import net.grongubbe.tengoku.client.ecs.systems.EntityHierarchy;
import net.grongubbe.tengoku.client.ecs.systems.FreeFlyControllerSystem;
import net.grongubbe.tengoku.client.ecs.transform.TransformService;
import net.grongubbe.tengoku.client.enums.texture.ColorSpace;
import net.grongubbe.tengoku.client.gltf.GlbLoader;
import net.grongubbe.tengoku.client.input.Input;
import net.grongubbe.tengoku.client.input.KeyCode;
import net.grongubbe.tengoku.client.options.Options;
import net.grongubbe.tengoku.client.options.OptionsManager;
import net.grongubbe.tengoku.client.platform.GLFWContext;
import net.grongubbe.tengoku.client.platform.GLFWInput;
import net.grongubbe.tengoku.client.platform.Window;
import net.grongubbe.tengoku.client.render.RenderExtractor;
import net.grongubbe.tengoku.client.render.Renderer;
import net.grongubbe.tengoku.client.render.gpu.GpuResourceCache;
import net.grongubbe.tengoku.common.io.AppPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class Tengoku implements Runnable, AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger(Tengoku.class);

    private final OptionsManager optionsManager;
    private final ClientConfig clientConfig;
    private final Time time;
    private final GLFWContext glfw;
    private final Window window;
    private final Renderer renderer;
    private final Input input;
    private final GLFWInput glfwInput;
    private final World world;
    private final RenderExtractor renderExtractor;
    private final AssetCache assetCache;
    private final GpuResourceCache gpuResourceCache;
    private final GlbLoader glbLoader;
    private final TransformService transformService;
    private final EntityHierarchy entityHierarchy;

    private final List<ISystem> systems = new ArrayList<>();

    private boolean initialized = false;

    private static final boolean ORBIT_LIGHT = true;
    private float lightOrbitAngle = 0.0f;

    public Tengoku() {
        Path appDirectory = AppPaths.getAppDirectory();

        try {
            Files.createDirectories(appDirectory);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to create application directory: " + appDirectory, e);
        }

        optionsManager = new OptionsManager(appDirectory.resolve("options.json"));
        clientConfig = new ClientConfig("properties.properties");

        time = new Time(clientConfig.getTargetTps());
        glfw = new GLFWContext();
        window = new Window("Tengoku", clientConfig.getWindowWidth(), clientConfig.getWindowHeight(), Options.VSYNC.getValue());
        assetCache = new AssetCache();
        gpuResourceCache = new GpuResourceCache();

        ShaderAsset sceneShader;
        ShaderAsset depthShader;
        ShaderAsset encodeShader;
        ShaderAsset fxaaShader;
        ShaderAsset finalShader;

        TextureDefaults textureDefaults;

        try {
            sceneShader = assetCache.load("shaders/scene", ShaderAsset.class, ShaderLoader::load);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load scene shader", e);
        }

        try {
            depthShader = assetCache.load("shaders/depth", ShaderAsset.class, ShaderLoader::load);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load depth shader", e);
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
            finalShader = assetCache.load("shaders/final", ShaderAsset.class, ShaderLoader::load);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load final shader", e);
        }

        renderer = new Renderer(sceneShader, depthShader, encodeShader, fxaaShader, finalShader, gpuResourceCache, Options.SHADOW_MAP_SIZE.getValue());
        window.setFramebufferSizeCallback((_, width, height) -> renderer.resize(width, height));
        window.hideCursor();
        renderer.resize(window.getFramebufferWidth(), window.getFramebufferHeight());
        input = new Input();
        glfwInput = new GLFWInput(window.getHandle(), input);
        world = new World();

        try {
            textureDefaults = new TextureDefaults(
                    assetCache.load("textures/defaultBaseColorTexture.png", TextureAsset.class, path -> TextureLoader.load(path, ColorSpace.SRGB)),
                    assetCache.load("textures/defaultMetallicRoughnessTexture.png", TextureAsset.class, path -> TextureLoader.load(path, ColorSpace.Linear)),
                    assetCache.load("textures/defaultNormalTexture.png", TextureAsset.class, path -> TextureLoader.load(path, ColorSpace.Linear)),
                    assetCache.load("textures/defaultOcclusionTexture.png", TextureAsset.class, path -> TextureLoader.load(path, ColorSpace.Linear)),
                    assetCache.load("textures/defaultEmissiveTexture.png", TextureAsset.class, path -> TextureLoader.load(path, ColorSpace.SRGB))
            );
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load default material textures", e);
        }

        renderExtractor = new RenderExtractor(gpuResourceCache, textureDefaults);
        glbLoader = new GlbLoader();
        transformService = new TransformService(world);
        entityHierarchy = new EntityHierarchy(world);

        world.setEntityRemovingCallback(entityHierarchy::onEntityRemoving);
        world.setComponentRemovingCallback(entityHierarchy::onComponentRemoving);

        systems.add(new FreeFlyControllerSystem(world, input));

        createCamera();
        createLight(new Vector3f(0.0f, 1.6f, 1.0f), new Vector3f(1.0f, 1.0f, 1.0f));
        createObject(new Vector3f(0.0f, 0.049f, 0.0f), new Vector3f(0.25f), "models/goblet.glb");

        createObject(new Vector3f(0.0f, -0.05f, 0.0f), new Vector3f(6.0f, 0.1f, 6.0f), "models/cube.glb");
        createObject(new Vector3f(0.0f, 1.5f, -3.05f), new Vector3f(6.2f, 3.0f, 0.1f), "models/cube.glb");
        createObject(new Vector3f(-3.05f, 1.5f, 0.0f), new Vector3f(0.1f, 3.0f, 6.0f), "models/cube.glb");

        createObject(new Vector3f(-1.2f, 0.25f, -0.8f), new Vector3f(0.5f), "models/cube.glb");
        createObject(new Vector3f(0.9f, 1.0f, -0.6f), new Vector3f(0.3f), "models/cube.glb");

        createObject(new Vector3f(1.5f, 0.3f, 0.5f), new Vector3f(0.02f, 0.6f, 0.6f), "models/cube.glb");

        for (int i = 0; i < 5; i++) {
            createObject(new Vector3f(-2.0f + i, 0.075f, -2.2f), new Vector3f(0.15f), "models/cube.glb");
        }
    }

    private Entity createCamera() {
        Entity entity = world.createEntity();

        TransformComponent transform = new TransformComponent(entity, transformService);
        transform.setPosition(0.0f, 1.0f, 2.8f);

        CameraComponent camera = new CameraComponent();

        FreeFlyControllerComponent freeFlyControllerComponent = new FreeFlyControllerComponent();

        world.addComponent(entity, transform);
        world.addComponent(entity, camera);
        world.addComponent(entity, freeFlyControllerComponent);
        world.addComponent(entity, new HierarchyComponent());

        return entity;
    }

    private void createObject(Vector3f position, Vector3f scale, String path) {
        ModelAsset modelAsset;

        try {
            modelAsset = assetCache.load(path, ModelAsset.class, glbLoader::load);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Entity entity = world.createEntity();

        TransformComponent transform = new TransformComponent(entity, transformService);

        transform.setPosition(position);
        transform.setScale(scale);

        world.addComponent(entity, transform);
        world.addComponent(entity, new ModelComponent(modelAsset));
        world.addComponent(entity, new HierarchyComponent());
    }

    private Entity createLight(Vector3f position, Vector3f color) {
        Entity entity = world.createEntity();

        TransformComponent transform = new TransformComponent(entity, transformService);
        transform.setPosition(position);

        PointLightComponent light = new PointLightComponent(new Vector3f(1.0f, 1.0f, 1.0f), 5.0f);
        light.setColor(color);

        world.addComponent(entity, transform);
        world.addComponent(entity, light);
        world.addComponent(entity, new HierarchyComponent());

        return entity;
    }

    public void init() {
        for (Entity entity : world.query(TransformComponent.class)) {
            TransformComponent transform = world.getComponent(entity, TransformComponent.class);
            transform.savePreviousState();
        }

        initialized = true;
    }

    @Override
    public void run() {
        if (!initialized) {
            LOGGER.warn("Attempted to run Tengoku before it was initialized.");
            return;
        }

        while (!window.shouldClose()) {
            time.startFrame();

            updateFrame();

            while (time.shouldTick()) {
                tick();
            }

            render();

            window.swapBuffers();

            input.endFrame();
            time.endFrame();

            window.setTitle("Tengoku (" + time.getFps() + " fps)");
        }
    }

    private void updateFrame() {
        glfw.pollEvents();

        for (ISystem system : systems) {
            if (system instanceof FreeFlyControllerSystem controllerSystem) {
                controllerSystem.updateMouseLook();
            }
        }
    }

    private void tick() {
        for (Entity entity : world.query(TransformComponent.class)) {
            TransformComponent transform = world.getComponent(entity, TransformComponent.class);
            transform.savePreviousState();
        }

        for (ISystem system : systems) {
            system.update((float) time.getFixedDeltaTime());
        }

        world.getComponent(world.getEntity(2), TransformComponent.class).rotate(
                new Quaternionf().rotationY((float) (1.0f * time.getFixedDeltaTime()))
        );

        if (ORBIT_LIGHT) {
            lightOrbitAngle += 0.5f * (float) time.getFixedDeltaTime();

            world.getComponent(world.getEntity(1), TransformComponent.class).setPosition(
                    1.2f * (float) Math.cos(lightOrbitAngle),
                    1.6f,
                    1.2f * (float) Math.sin(lightOrbitAngle)
            );
        }

        if (input.isKeyPressed(KeyCode.ESCAPE)) {
            window.requestClose();
        }

        time.completeTick();
        input.endTick();
    }

    private void render() {
        int width = window.getFramebufferWidth();
        int height = window.getFramebufferHeight();

        if (width > 0 && height > 0) {
            float aspectRatio = (float) width / height;

            renderer.render(renderExtractor.extract(world, aspectRatio, time.getAlpha()));
        }
    }

    @Override
    public void close() {
        LOGGER.debug("Closing Tengoku");

        initialized = false;

        optionsManager.write();
        renderer.close();
        gpuResourceCache.close();
        glfwInput.close();
        window.close();
        glfw.close();
    }
}
