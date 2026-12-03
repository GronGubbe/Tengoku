package net.grongubbe.tengoku.client;

import net.grongubbe.tengoku.client.asset.AssetCache;
import net.grongubbe.tengoku.client.asset.assets.ModelAsset;
import net.grongubbe.tengoku.client.ecs.ISystem;
import net.grongubbe.tengoku.client.ecs.components.*;
import net.grongubbe.tengoku.client.ecs.Entity;
import net.grongubbe.tengoku.client.ecs.World;
import net.grongubbe.tengoku.client.ecs.systems.FreeFlyCameraSystem;
import net.grongubbe.tengoku.client.gltf.GlbLoader;
import net.grongubbe.tengoku.client.input.Input;
import net.grongubbe.tengoku.client.input.KeyCode;
import net.grongubbe.tengoku.client.options.Options;
import net.grongubbe.tengoku.client.options.OptionsManager;
import net.grongubbe.tengoku.client.platform.GLFWContext;
import net.grongubbe.tengoku.client.platform.GLFWInput;
import net.grongubbe.tengoku.client.platform.Window;
import net.grongubbe.tengoku.client.render.*;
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
    private final Time time;
    private final GLFWContext glfw;
    private final Window window;
    private final Renderer renderer;
    private final Input input;
    private final GLFWInput glfwInput;
    private final World world;
    private final RenderExtractor renderExtractor;
    private final AssetCache assetCache;
    private final GlbLoader glbLoader;

    private final List<ISystem> systems = new ArrayList<>();

    private boolean initialized = false;

    public Tengoku() {
        Path appDirectory = AppPaths.getAppDirectory();

        try {
            Files.createDirectories(appDirectory);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to create application directory: " + appDirectory, e);
        }

        optionsManager = new OptionsManager(appDirectory.resolve("options.json"));

        time = new Time(Options.TPS.getValue());
        glfw = new GLFWContext();
        window = new Window("Tengoku", Options.WINDOW_WIDTH.getValue(), Options.WINDOW_HEIGHT.getValue(), Options.VSYNC.getValue());
        renderer = new Renderer();
        window.setFramebufferSizeCallback((_, width, height) -> renderer.resize(width, height));
        window.hideCursor();
        renderer.resize(window.getFramebufferWidth(), window.getFramebufferHeight());
        input = new Input();
        glfwInput = new GLFWInput(window.getHandle(), input);
        world = new World();
        renderExtractor = new RenderExtractor();
        assetCache = new AssetCache();
        glbLoader = new GlbLoader();

        systems.add(new FreeFlyCameraSystem(world, input));

        createCamera();
        createObject();

        createLight(new Vector3f(0.0f, 0.25f, 2.0f), new Vector3f(1.0f, 1.0f, 1.0f));
//        createLight(new Vector3f(-2.0f, 2.0f, 0.0f), new Vector3f(1.0f, 1.0f, 1.0f));
    }

    private void createCamera() {
        Entity entity = world.createEntity();

        TransformComponent transform = new TransformComponent();
        transform.setPosition(0.0f, 0.25f, 1.0f);

        CameraComponent camera = new CameraComponent();

        FreeFlyControllerComponent freeFlyControllerComponent = new FreeFlyControllerComponent();

        world.addComponent(entity, transform);
        world.addComponent(entity, camera);
        world.addComponent(entity, freeFlyControllerComponent);
    }

    private void createObject() {
        ModelAsset modelAsset;

        try {
            modelAsset = assetCache.load("models/goblet.glb", ModelAsset.class, glbLoader::load);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Entity entity = world.createEntity();

        TransformComponent transform = new TransformComponent();

        transform.setPosition(0.0f, -0.25f, 0.0f);
        transform.setScale(0.25f);

        world.addComponent(entity, transform);
        world.addComponent(entity, new ModelComponent(modelAsset));
    }

    private void createLight(Vector3f position, Vector3f color) {
        Entity entity = world.createEntity();

        TransformComponent transform = new TransformComponent();
        transform.setPosition(position);

        PointLightComponent light = new PointLightComponent(new Vector3f(1.0f, 1.0f, 1.0f), 10.0f);
        light.setColor(color);

        world.addComponent(entity, transform);
        world.addComponent(entity, light);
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

            glfw.pollEvents();

            for (ISystem system : systems) {
                if (system instanceof FreeFlyCameraSystem freeFlyCameraSystem) {
                    freeFlyCameraSystem.updateMouseLook();
                }
            }

            while (time.shouldTick()) {
                for (Entity entity : world.query(TransformComponent.class)) {
                    TransformComponent transformComponent = world.getComponent(entity, TransformComponent.class);

                    transformComponent.savePreviousState();
                }

                for (ISystem system : systems) {
                    system.update((float) time.getFixedDeltaTime());
                }

                world.getComponent(world.getEntity(1), TransformComponent.class).rotate(
                        new Quaternionf().rotationY((float) (1.0f * time.getFixedDeltaTime()))
                );

                if (input.isKeyPressed(KeyCode.ESCAPE)) {
                    window.requestClose();
                }

                time.completeTick();

                input.endTick();
            }

            int width = window.getFramebufferWidth();
            int height = window.getFramebufferHeight();

            if (width > 0 && height > 0) {
                float aspectRatio = (float) width / height;

                RenderFrame renderFrame = renderExtractor.extract(world, aspectRatio, time.getAlpha());
                renderer.render(renderFrame);
            }

            window.swapBuffers();

            input.endFrame();
            time.endFrame();
        }
    }

    @Override
    public void close() {
        LOGGER.debug("Closing Tengoku");

        initialized = false;

        renderExtractor.close();
        renderer.close();
        glfwInput.close();
        window.close();
        glfw.close();
    }
}
