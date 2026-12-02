package net.grongubbe.tengoku.client.render.gpu.shader;

public final class Uniforms {
    public static final String MODEL = "uModel";
    public static final String VIEW = "uView";
    public static final String PROJECTION = "uProjection";
    public static final String CAMERA_POSITION = "uCameraPosition";
    public static final String NORMAL_MATRIX = "uNormalMatrix";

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

    private Uniforms() {
    }
}