package net.grongubbe.tengoku.client.options;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Options {
    public static final Option<Boolean> FULLSCREEN = new Option<>("fullscreen", false);
    public static final Option<Boolean> VSYNC = new Option<>("vsync", true);

    public static final Option<Boolean> SHADOWS_ENABLED = new Option<>("shadowsEnabled", true);
    public static final Option<Integer> SHADOW_MAP_SIZE = new Option<>("shadowMapSize", 1024, List.of(512, 1024, 2048, 4096));
    public static final Option<Integer> SHADOW_FILTER_RADIUS = new Option<>("shadowFilterRadius", 2, new Option.Range(0, 4));
    public static final Option<Float> SHADOW_SOFTNESS = new Option<>("shadowSoftness", 1.0f, new Option.Range(0.0, 3.0));
    public static final Option<Integer> SHADOW_SAMPLE_COUNT = new Option<>("shadowSamples", 32, new Option.Range(4, 64));

    public static final Option<Float> RENDER_SCALE = new Option<>("renderScale", 1.0f, new Option.Range(0.25f, 2.0f));

    public static final Option<Boolean> FXAA_ENABLED = new Option<>("fxaaEnabled", true);
    public static final Option<Boolean> BLOOM_ENABLED = new Option<>("bloomEnabled", true);
    public static final Option<Boolean> TONEMAPPING_ENABLED = new Option<>("tonemappingEnabled", false);

    public static final Option<Float> BLOOM_STRENGTH = new Option<>("bloomStrength", 0.122f);

    public static final Map<String, Option<?>> OPTIONS;

    static {
        Map<String, Option<?>> options = new LinkedHashMap<>();

        options.put(FULLSCREEN.getName(), FULLSCREEN);
        options.put(VSYNC.getName(), VSYNC);

        options.put(SHADOWS_ENABLED.getName(), SHADOWS_ENABLED);
        options.put(SHADOW_MAP_SIZE.getName(), SHADOW_MAP_SIZE);
        options.put(SHADOW_FILTER_RADIUS.getName(), SHADOW_FILTER_RADIUS);
        options.put(SHADOW_SOFTNESS.getName(), SHADOW_SOFTNESS);
        options.put(SHADOW_SAMPLE_COUNT.getName(), SHADOW_SAMPLE_COUNT);

        options.put(RENDER_SCALE.getName(), RENDER_SCALE);

        options.put(FXAA_ENABLED.getName(), FXAA_ENABLED);
        options.put(BLOOM_ENABLED.getName(), BLOOM_ENABLED);
        options.put(TONEMAPPING_ENABLED.getName(), TONEMAPPING_ENABLED);

        options.put(BLOOM_STRENGTH.getName(), BLOOM_STRENGTH);

        OPTIONS = Collections.unmodifiableMap(options);
    }
}
