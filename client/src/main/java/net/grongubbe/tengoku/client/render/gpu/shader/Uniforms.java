package net.grongubbe.tengoku.client.render.gpu.shader;

public final class Uniforms {
    public static final String MODEL_MATRIX = "uModelMatrix";
    public static final String VIEW_MATRIX = "uViewMatrix";
    public static final String PROJECTION_MATRIX = "uProjectionMatrix";
    public static final String NORMAL_MATRIX = "uNormalMatrix";

    public static final String CAMERA_POSITION = "uCameraPosition";

    public static final String POINT_LIGHTS = "uPointLights";
    public static final String POINT_LIGHT_COUNT = "uPointLightCount";
    public static final String AMBIENT_INTENSITY = "uAmbientIntensity";

    public static final String BASE_COLOR_FACTOR = "uBaseColorFactor";
    public static final String BASE_COLOR_TEXTURE = "uBaseColorTexture";
    public static final String METALLIC_FACTOR = "uMetallicFactor";
    public static final String ROUGHNESS_FACTOR = "uRoughnessFactor";
    public static final String METALLIC_ROUGHNESS_TEXTURE = "uMetallicRoughnessTexture";
    public static final String NORMAL_TEXTURE = "uNormalTexture";
    public static final String NORMAL_SCALE = "uNormalScale";

    public static final String SHADOW_MAP = "uShadowMap";
    public static final String SOURCE = "uSource";
    public static final String BLOOM = "uBloom";

    public static final String SHADOW_FAR_PLANE = "uShadowFarPlane";

    public static final String SHADOWS_ENABLED = "uShadowsEnabled";
    public static final String SHADOW_MAP_SIZE = "uShadowMapSize";
    public static final String SHADOW_FILTER_RADIUS = "uShadowFilterRadius";
    public static final String SHADOW_SOFTNESS = "uShadowSoftness";
    public static final String SHADOW_SAMPLE_COUNT = "uShadowSampleCount";

    public static final String LIGHT_POSITION = "uLightPosition";
    public static final String LIGHT_MATRIX = "uLightMatrix";

    public static final String TEXEL_SIZE = "uTexelSize";

    public static final String BLOOM_LEVELS = "uLevels";
    public static final String BLOOM_STRENGTH = "uBloomStrength";

    public static final String WINDOW_SIZE = "uWindowSize";
    public static final String COLOR = "uColor";
    public static final String UI_TEXTURE = "uTexture";

    private Uniforms() {
    }
}