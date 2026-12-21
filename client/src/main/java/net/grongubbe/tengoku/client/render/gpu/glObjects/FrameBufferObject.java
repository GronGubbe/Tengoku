package net.grongubbe.tengoku.client.render.gpu.glObjects;

import static org.lwjgl.opengl.GL30C.*;

public final class FrameBufferObject implements AutoCloseable {
    private int id;

    public FrameBufferObject() {
        id = glGenFramebuffers();

        if (id == 0) {
            throw new IllegalStateException("Failed to create framebuffer");
        }
    }

    public int getId() {
        return id;
    }

    public void bind() {
        glBindFramebuffer(GL_FRAMEBUFFER, id);
    }

    public static void unbind() {
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
    }

    public void attachTexture(int attachment, int textureTarget, int textureId, int level) {
        glFramebufferTexture2D(GL_FRAMEBUFFER, attachment, textureTarget, textureId, level);
    }

    public void attachTexture2D(int attachment, int textureId) {
        attachTexture(attachment, GL_TEXTURE_2D, textureId, 0);
    }

    public void attachCubeFace(int attachment, int cubeTextureId, int face) {
        if (face < 0 || face >= 6) {
            throw new IllegalArgumentException("Invalid cubemap face: " + face);
        }

        attachTexture(attachment, GL_TEXTURE_CUBE_MAP_POSITIVE_X + face, cubeTextureId, 0);
    }

    public void setDrawBuffers(int... buffers) {
        if (buffers.length == 0) {
            glDrawBuffer(GL_NONE);
        } else {
            glDrawBuffers(buffers);
        }
    }

    public void setReadBuffer(int buffer) {
        glReadBuffer(buffer);
    }

    public void checkComplete() {
        int status = glCheckFramebufferStatus(GL_FRAMEBUFFER);

        if (status != GL_FRAMEBUFFER_COMPLETE) {
            throw new IllegalStateException("Incomplete framebuffer: 0x" + Integer.toHexString(status));
        }
    }

    @Override
    public void close() {
        if (id != 0) {
            glDeleteFramebuffers(id);
            id = 0;
        }
    }
}