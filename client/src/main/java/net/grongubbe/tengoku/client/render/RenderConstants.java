package net.grongubbe.tengoku.client.render;

import org.joml.Vector3f;

public final class RenderConstants {
    static final int MAX_POINT_LIGHTS = 16;

    public static final float SHADOW_NEAR_PLANE = 0.1f;
    public static final float SHADOW_FAR_PLANE = 25.0f;

    public static final int SHADOW_MAP_TEXTURE_UNIT = 8;

    static final Vector3f[] FACE_DIRECTIONS = {
            new Vector3f( 1, 0, 0),
            new Vector3f(-1, 0, 0),
            new Vector3f( 0, 1, 0),
            new Vector3f( 0,-1, 0),
            new Vector3f( 0, 0, 1),
            new Vector3f( 0, 0,-1)
    };

    static final Vector3f[] FACE_UPS = {
            new Vector3f(0,-1, 0),
            new Vector3f(0,-1, 0),
            new Vector3f(0, 0, 1),
            new Vector3f(0, 0,-1),
            new Vector3f(0,-1, 0),
            new Vector3f(0,-1, 0)
    };
}
