package net.grongubbe.tengoku.client.render.gpu;

public final class Uniforms {
    public static final String MODEL = "uModel";
    public static final String VIEW = "uView";
    public static final String PROJECTION = "uProjection";
    public static final String CAMERA_POSITION = "uCameraPosition";
    public static final String NORMAL_MATRIX = "uNormalMatrix";

    public static final String LIGHT_POSITION = "uLightPosition";
    public static final String LIGHT_COLOR = "uLightColor";
    public static final String LIGHT_INTENSITY = "uLightIntensity";
    public static final String AMBIENT_INTENSITY = "uAmbientIntensity";

    public static final String BASE_COLOR_FACTOR = "uBaseColorFactor";
    public static final String BASE_COLOR_TEXTURE = "uBaseColorTexture";

    private Uniforms() {
    }
}