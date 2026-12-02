package net.grongubbe.tengoku.client.image;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

public final class ImageDecoder {
    public static DecodedImage decodeImage(byte[] imageData) {
        ByteArrayInputStream input = new ByteArrayInputStream(imageData);
        BufferedImage image;

        try {
            image = ImageIO.read(input);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        if (image == null) {
            throw new IllegalArgumentException("Unsupported or invalid image format");
        }

        int width = image.getWidth();
        int height = image.getHeight();

        ByteBuffer pixelBuffer = ByteBuffer.allocate(Math.multiplyExact(Math.multiplyExact(width, height), 4));

        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                int pixel = image.getRGB(column, row);

                int blue = pixel & 0xFF;
                int green = (pixel >>> 8) & 0xFF;
                int red = (pixel >>> 16) & 0xFF;
                int alpha = (pixel >>> 24) & 0xFF;

                pixelBuffer.put((byte) red);
                pixelBuffer.put((byte) green);
                pixelBuffer.put((byte) blue);
                pixelBuffer.put((byte) alpha);
            }
        }

        byte[] pixelData = pixelBuffer.array();
        return new DecodedImage(width, height, pixelData);
    }

    public record DecodedImage(int width, int height, byte[] pixelData) {
    }
}
