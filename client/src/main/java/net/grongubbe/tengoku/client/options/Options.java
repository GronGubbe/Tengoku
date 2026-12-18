package net.grongubbe.tengoku.client.options;

import java.util.Map;

public final class Options {
    public static final Option<Boolean> FULLSCREEN = new Option<>("fullscreen", false);
    public static final Option<Boolean> VSYNC = new Option<>("vsync", true);
    public static final Option<Integer> SHADOW_MAP_RESOLUTION = new Option<>("shadow resolution", 2048);

    public static final Map<String, Option<?>> OPTIONS = Map.of(
            FULLSCREEN.getName(), FULLSCREEN,
            VSYNC.getName(), VSYNC,
            SHADOW_MAP_RESOLUTION.getName(), SHADOW_MAP_RESOLUTION
    );
}