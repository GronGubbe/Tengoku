package net.grongubbe.tengoku.client.render.gpu.glObjects;

import java.nio.ByteBuffer;

import static org.lwjgl.opengl.GL30C.*;

public final class GLTexture implements AutoCloseable {
    private static final int[] CUBE_MAP_FACES = {
            GL_TEXTURE_CUBE_MAP_POSITIVE_X,
            GL_TEXTURE_CUBE_MAP_NEGATIVE_X,
            GL_TEXTURE_CUBE_MAP_POSITIVE_Y,
            GL_TEXTURE_CUBE_MAP_NEGATIVE_Y,
            GL_TEXTURE_CUBE_MAP_POSITIVE_Z,
            GL_TEXTURE_CUBE_MAP_NEGATIVE_Z
    };

    private int texture;

    private final int target;
    private final int internalFormat;
    private final int format;
    private final int type;

    private int width;
    private int height;

    public GLTexture(int width, int height, int target, int internalFormat, int format, int type, ByteBuffer data) {
        if (target != GL_TEXTURE_2D && target != GL_TEXTURE_CUBE_MAP) {
            throw new IllegalArgumentException("Unsupported texture target");
        }

        if (target == GL_TEXTURE_CUBE_MAP && width != height) {
            throw new IllegalArgumentException("Cubemap faces must be square");
        }

        if (target == GL_TEXTURE_CUBE_MAP && data != null) {
            throw new IllegalArgumentException("Cubemap with data provided isn't supported");
        }

        this.target = target;
        this.internalFormat = internalFormat;
        this.format = format;
        this.type = type;

        this.width = width;
        this.height = height;

        texture = glGenTextures();

        if (texture == 0) {
            throw new IllegalStateException("Failed to generate texture");
        }

        try {
            bind();

            try {
                if (target == GL_TEXTURE_2D) {
                    glTexImage2D(target, 0, internalFormat, width, height, 0, format, type, data);
                } else {
                    for (int face : CUBE_MAP_FACES) {
                        glTexImage2D(face, 0, internalFormat, width, height, 0, format, type, (ByteBuffer) null);
                    }
                }

                glTexParameteri(target, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
                glTexParameteri(target, GL_TEXTURE_MAG_FILTER, GL_LINEAR);

                glTexParameteri(target, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
                glTexParameteri(target, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);

                if (target == GL_TEXTURE_CUBE_MAP) {
                    glTexParameteri(target, GL_TEXTURE_WRAP_R, GL_CLAMP_TO_EDGE);
                }
            } finally {
                unbind();
            }

        } catch (RuntimeException | Error e) {
            close();
            throw e;
        }
    }

    public void bind() {
        glBindTexture(target, texture);
    }

    public void unbind() {
        glBindTexture(target, 0);
    }

    public void resize(int width, int height) {
        if (target == GL_TEXTURE_CUBE_MAP && width != height) {
            throw new IllegalArgumentException("Cubemap faces must be square.");
        }

        if (target == GL_TEXTURE_2D) {
            glTexImage2D(target, 0, internalFormat, width, height, 0, format, type, (ByteBuffer) null);
        } else {
            for (int face : CUBE_MAP_FACES) {
                glTexImage2D(face, 0, internalFormat, width, height, 0, format, type, (ByteBuffer) null);
            }
        }

        this.width = width;
        this.height = height;
    }

    public void upload(ByteBuffer data) {
        if (target != GL_TEXTURE_2D) {
            throw new IllegalStateException("Texture is a cubemap");
        }

        glTexSubImage2D(target, 0, 0, 0, width, height, format, type, data);
    }

    public void setFilter(int mag, int min) {
        glTexParameteri(target, GL_TEXTURE_MAG_FILTER, mag);
        glTexParameteri(target, GL_TEXTURE_MIN_FILTER, min);
    }

    public void setWrap(int s, int t) {
        if (target == GL_TEXTURE_CUBE_MAP) {
            throw new IllegalStateException("Call setWrap(int s, int t, int r) instead, r is needed on a cubemap");
        }

        glTexParameteri(target, GL_TEXTURE_WRAP_S, s);
        glTexParameteri(target, GL_TEXTURE_WRAP_T, t);
    }

    public void setWrap(int s, int t, int r) {
        if (target == GL_TEXTURE_2D) {
            throw new IllegalStateException("Call setWrap(int s, int t) instead, r is not valid for a 2d texture");
        }

        glTexParameteri(target, GL_TEXTURE_WRAP_S, s);
        glTexParameteri(target, GL_TEXTURE_WRAP_T, t);
        glTexParameteri(target, GL_TEXTURE_WRAP_R, r);
    }

    public void setParameter(int name, int value) {
        glTexParameteri(target, name, value);
    }

    public void generateMipmaps() {
        glGenerateMipmap(target);
    }

    public int id() {
        return texture;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    @Override
    public void close() {
        if (texture == 0) {
            return;
        }

        glDeleteTextures(texture);
        texture = 0;
    }
}
