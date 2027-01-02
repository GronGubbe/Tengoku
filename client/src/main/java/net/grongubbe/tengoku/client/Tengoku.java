package net.grongubbe.tengoku.client;

import net.grongubbe.tengoku.client.asset.AssetCache;
import net.grongubbe.tengoku.client.asset.assets.ModelAsset;
import net.grongubbe.tengoku.client.asset.assets.TextureAsset;
import net.grongubbe.tengoku.client.asset.assets.TextureDefaults;
import net.grongubbe.tengoku.client.asset.loaders.TextureLoader;
import net.grongubbe.tengoku.client.ecs.Entity;
import net.grongubbe.tengoku.client.ecs.ISystem;
import net.grongubbe.tengoku.client.ecs.World;
import net.grongubbe.tengoku.client.ecs.components.*;
import net.grongubbe.tengoku.client.ecs.systems.EntityHierarchy;
import net.grongubbe.tengoku.client.ecs.systems.FreeFlyControllerSystem;
import net.grongubbe.tengoku.client.ecs.transform.TransformService;
import net.grongubbe.tengoku.client.enums.texture.ColorSpace;
import net.grongubbe.tengoku.client.enums.texture.MagFilter;
import net.grongubbe.tengoku.client.enums.texture.MinFilter;
import net.grongubbe.tengoku.client.enums.texture.WrapMode;
import net.grongubbe.tengoku.client.gltf.GlbLoader;
import net.grongubbe.tengoku.client.input.Input;
import net.grongubbe.tengoku.client.input.KeyCode;
import net.grongubbe.tengoku.client.networking.Client;
import net.grongubbe.tengoku.client.networking.RemotePlayer;
import net.grongubbe.tengoku.client.options.Options;
import net.grongubbe.tengoku.client.options.OptionsManager;
import net.grongubbe.tengoku.client.platform.GLFWContext;
import net.grongubbe.tengoku.client.platform.GLFWInput;
import net.grongubbe.tengoku.client.platform.Window;
import net.grongubbe.tengoku.client.render.RenderExtractor;
import net.grongubbe.tengoku.client.render.Renderer;
import net.grongubbe.tengoku.client.render.gpu.GpuResourceCache;
import net.grongubbe.tengoku.client.render.ui.*;
import net.grongubbe.tengoku.client.render.ui.text.Font;
import net.grongubbe.tengoku.client.render.ui.draw.IUiDrawCommand;
import net.grongubbe.tengoku.client.render.ui.screen.MainMenuScreen;
import net.grongubbe.tengoku.client.render.ui.screen.PauseScreen;
import net.grongubbe.tengoku.client.render.ui.screen.Screen;
import net.grongubbe.tengoku.common.io.AppPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.joml.Quaternionf;
import org.joml.Vector3dc;
import org.joml.Vector3f;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.lwjgl.glfw.GLFW.GLFW_CURSOR_DISABLED;
import static org.lwjgl.glfw.GLFW.GLFW_CURSOR_NORMAL;

public final class Tengoku implements Runnable, AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger(Tengoku.class);

    private final Client client;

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
    private final UiRoot uiRoot;

    private final MainMenuScreen mainMenuScreen;
    private final PauseScreen pauseScreen;

    private final Entity player;
    private final Map<Integer, Entity> remoteEntities = new HashMap<>();

    private final List<ISystem> systems = new ArrayList<>();

    private boolean initialized = false;

    private static final boolean ORBIT_LIGHT = false;
    private float lightOrbitAngle = 0.0f;

    public Tengoku() {
        client = new Client();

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

        TextureDefaults textureDefaults;

        renderer = new Renderer(assetCache, gpuResourceCache, Options.SHADOW_MAP_SIZE.getValue());
        window.setFramebufferSizeCallback((_, width, height) -> renderer.resize(width, height));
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
        uiRoot = new UiRoot();

        TextureAsset fontTexture;

        try {
            fontTexture = assetCache.load("fonts/lucida_large.png", TextureAsset.class, path -> TextureLoader.load(path, ColorSpace.Linear, MagFilter.NEAREST, MinFilter.NEAREST, WrapMode.CLAMP_TO_EDGE, WrapMode.CLAMP_TO_EDGE));
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load font", e);
        }

        Font font = new Font(fontTexture, 16, 29);

        mainMenuScreen = new MainMenuScreen(font, window::requestClose, () -> setScreen(null));
        pauseScreen = new PauseScreen(font, window::requestClose, () -> setScreen(null));

        uiRoot.setScreen(mainMenuScreen);

        world.setEntityRemovingCallback(entityHierarchy::onEntityRemoving);
        world.setComponentRemovingCallback(entityHierarchy::onComponentRemoving);

        systems.add(new FreeFlyControllerSystem(world, input));

        Entity camera = createCamera();
        player = createPlayer();

        entityHierarchy.setParent(player, camera, false);

        createLight(new Vector3f(0.0f, 1.6f, 1.0f), new Vector3f(1.0f, 1.0f, 1.0f));
        createObject(new Vector3f(-2.0f, 0.049f, 0.0f), new Vector3f(0.25f), "models/goblet.glb");

        createObject(new Vector3f(0.0f, -0.05f, 0.0f), new Vector3f(6.0f, 0.1f, 6.0f), "models/mid_gray_cube.glb");
        createObject(new Vector3f(0.0f, 1.5f, -3.05f), new Vector3f(6.2f, 3.0f, 0.1f), "models/light_gray_cube.glb");
        createObject(new Vector3f(-3.05f, 1.5f, 0.0f), new Vector3f(0.1f, 3.0f, 6.0f), "models/light_gray_cube.glb");

        createRow(-1.0f, 0.5f, -1.4f, 0.3f, "white", "light_gray", "mid_gray", "dark_gray", "black");
        createRow(-1.4f, 0.4f, -0.7f, 0.25f, "red", "green", "blue", "yellow", "cyan", "magenta", "orange", "skin");
    }

    private void createRow(float startX, float spacing, float z, float size, String... colors) {
        for (int i = 0; i < colors.length; i++) {
            createObject(new Vector3f(startX + i * spacing, size / 2.0f, z), new Vector3f(size), "models/" + colors[i] + "_cube.glb");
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

    private Entity createPlayer() {
        ModelAsset modelAsset;

        try {
            modelAsset = assetCache.load("models/player.glb", ModelAsset.class, glbLoader::load);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Entity entity = world.createEntity();

        TransformComponent transform = new TransformComponent(entity, transformService);

        transform.setScale(0.10f);

        world.addComponent(entity, transform);
        world.addComponent(entity, new ModelComponent(modelAsset, false));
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
        try {
            client.connect("127.0.0.1", 5000, "Tester " + UUID.randomUUID());
        } catch (IOException e) {
            LOGGER.warn("Failed to connect to server", e);
        }

        for (Entity entity : world.query(TransformComponent.class)) {
            TransformComponent transform = world.getComponent(entity, TransformComponent.class);
            transform.savePreviousState();
        }

        initialized = true;
    }

    public void setScreen(Screen screen) {
        if (screen != null) {
            uiRoot.setScreen(screen);
            window.setCursorMode(GLFW_CURSOR_NORMAL);
            return;
        }

        uiRoot.setScreen(null);
        window.setCursorMode(GLFW_CURSOR_DISABLED);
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

        if (uiRoot.getScreen() != null) {
            int windowWidth = window.getWidth();
            int windowHeight = window.getHeight();

            if (windowWidth > 0 && windowHeight > 0) {
                float scaleX = (float) window.getFramebufferWidth() / windowWidth;
                float scaleY = (float) window.getFramebufferHeight() / windowHeight;
                uiRoot.handleInput(input, scaleX, scaleY);
            }
        } else {
            for (ISystem system : systems) {
                if (system instanceof FreeFlyControllerSystem controllerSystem) {
                    controllerSystem.updateMouseLook();
                }
            }
        }
    }

    private void tick() {
        for (Entity entity : world.query(TransformComponent.class)) {
            TransformComponent transform = world.getComponent(entity, TransformComponent.class);
            transform.savePreviousState();
        }

        client.update();
        syncRemotePlayers();

        for (ISystem system : systems) {
            system.update((float) time.getFixedDeltaTime());
        }

        if (ORBIT_LIGHT) {
            lightOrbitAngle += 0.5f * (float) time.getFixedDeltaTime();

            world.getComponent(world.getEntity(1), TransformComponent.class).setPosition(
                    1.2f * (float) Math.cos(lightOrbitAngle),
                    1.6f,
                    1.2f * (float) Math.sin(lightOrbitAngle)
            );
        }

        if (input.isKeyPressed(KeyCode.ESCAPE) && uiRoot.getScreen() != mainMenuScreen) {
            if (uiRoot.getScreen() == pauseScreen) {
                setScreen(null);
            } else {
                setScreen(pauseScreen);
            }
        }

        TransformComponent transform = Objects.requireNonNull(world.getComponent(player, TransformComponent.class));
        Vector3f position = transform.worldPosition();
        Vector3f angles = transform.worldRotation().getEulerAnglesYXZ(new Vector3f());

        client.sendPosition(position.x, position.y, position.z, angles.y, angles.x);

        time.completeTick();
        input.endTick();
    }

    private void render() {
        int width = window.getFramebufferWidth();
        int height = window.getFramebufferHeight();

        if (width > 0 && height > 0) {
            float aspectRatio = (float) width / height;

            List<IUiDrawCommand> uiCommands = new ArrayList<>();
            uiRoot.update(width, height, uiCommands);
            renderer.render(renderExtractor.extract(world, aspectRatio, time.getAlpha(), uiCommands));
        }
    }

    private void syncRemotePlayers() {
        Map<Integer, RemotePlayer> players = client.getPlayers();

        removeMissingPlayers(players);

        for (int id : players.keySet()) {
            updateRemotePlayer(id, players.get(id));
        }
    }

    private void removeMissingPlayers(Map<Integer, RemotePlayer> players) {
        for (int id : List.copyOf(remoteEntities.keySet())) {
            if (!players.containsKey(id)) {
                world.removeEntity(remoteEntities.remove(id));
            }
        }
    }

    private void updateRemotePlayer(int id, RemotePlayer player) {
        Entity entity = remoteEntities.get(id);
        boolean isNew = entity == null;

        if (isNew) {
            entity = createPlayer();
            remoteEntities.put(id, entity);
        }

        Vector3dc position = player.getPosition();
        TransformComponent transform = world.getComponent(entity, TransformComponent.class);
        assert transform != null;
        transform.setPosition((float) position.x(), (float) position.y(), (float) position.z());
        transform.setRotation(new Quaternionf().rotationY(player.getYaw()).rotateX(player.getPitch()));

        if (isNew) {
            transform.savePreviousState();
        }
    }

    @Override
    public void close() {
        LOGGER.debug("Closing Tengoku");

        initialized = false;

        client.close();

        optionsManager.write();
        renderer.close();
        gpuResourceCache.close();
        glfwInput.close();
        window.close();
        glfw.close();
    }
}
