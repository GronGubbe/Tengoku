package net.grongubbe.tengoku.client.options;

import java.util.Map;

public final class Options {
    public static final Option<Boolean> FULLSCREEN = new Option<>("fullscreen", false);
    public static final Option<Boolean> VSYNC = new Option<>("vsync", true);

    public static final Map<String, Option<?>> OPTIONS = Map.of(
            FULLSCREEN.getName(), FULLSCREEN,
            VSYNC.getName(), VSYNC
    );
}