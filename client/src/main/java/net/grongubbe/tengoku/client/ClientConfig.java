package net.grongubbe.tengoku.client;

import net.grongubbe.tengoku.common.io.ResourceLoader;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ClientConfig {
    private final int targetTps;
    private final int windowWidth;
    private final int windowHeight;

    public ClientConfig(String resourcePath) {
        Properties properties = new Properties();

        try (InputStream stream = ResourceLoader.openStream(resourcePath)) {
            properties.load(stream);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load game properties: resources/" + resourcePath, e);
        }

        targetTps = getPositiveInteger(properties, "targetTps");
        windowWidth = getPositiveInteger(properties, "width");
        windowHeight = getPositiveInteger(properties, "height");
    }

    public int getTargetTps() {
        return targetTps;
    }

    public int getWindowWidth() {
        return windowWidth;
    }

    public int getWindowHeight() {
        return windowHeight;
    }

    private int getPositiveInteger(Properties properties, String key) {
        String value = properties.getProperty(key);

        if (value == null) {
            throw new IllegalStateException("Missing required property: " + key);
        }

        int parsedValue;

        try {
            parsedValue = Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Property " + key + " must be an integer: " + value, e);
        }

        if (parsedValue <= 0) {
            throw new IllegalStateException("Property " + key + " must be greater than zero.");
        }

        return parsedValue;
    }
}
