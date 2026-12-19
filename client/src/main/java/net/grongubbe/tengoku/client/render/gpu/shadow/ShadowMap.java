package net.grongubbe.tengoku.client.render.gpu.shadow;

import java.nio.ByteBuffer;

import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL12C.*;
import static org.lwjgl.opengl.GL13C.*;
import static org.lwjgl.opengl.GL14C.GL_DEPTH_COMPONENT24;
import static org.lwjgl.opengl.GL30C.*;

public final class ShadowMap implements AutoCloseable {
    private final int frameBufferId;
    private final int textureId;
    private final int size;

    public ShadowMap(int size) {
        this.size = size;
        frameBufferId = glGenFramebuffers();
        textureId = glGenTextures();

        try {
            if (frameBufferId == 0 || textureId == 0) {
                throw new IllegalStateException("Failed to create shadow map");
            }

            glBindTexture(GL_TEXTURE_CUBE_MAP, textureId);

            for (int face = 0; face < 6; face++) {
                glTexImage2D(GL_TEXTURE_CUBE_MAP_POSITIVE_X + face, 0, GL_DEPTH_COMPONENT24, size, size, 0, GL_DEPTH_COMPONENT, GL_FLOAT, (ByteBuffer) null);
            }

            glTexParameteri(GL_TEXTURE_CUBE_MAP, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
            glTexParameteri(GL_TEXTURE_CUBE_MAP, GL_TEXTURE_MIN_FILTER, GL_LINEAR);

            glTexParameteri(GL_TEXTURE_CUBE_MAP, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
            glTexParameteri(GL_TEXTURE_CUBE_MAP, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
            glTexParameteri(GL_TEXTURE_CUBE_MAP, GL_TEXTURE_WRAP_R, GL_CLAMP_TO_EDGE);

            glTexParameteri(GL_TEXTURE_CUBE_MAP, GL_TEXTURE_COMPARE_MODE, GL_COMPARE_REF_TO_TEXTURE);
            glTexParameteri(GL_TEXTURE_CUBE_MAP, GL_TEXTURE_COMPARE_FUNC, GL_LEQUAL);

            glBindTexture(GL_TEXTURE_CUBE_MAP, 0);
            glBindFramebuffer(GL_FRAMEBUFFER, frameBufferId);

            glFramebufferTexture2D(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_TEXTURE_CUBE_MAP_POSITIVE_X, textureId, 0);

            glDrawBuffer(GL_NONE);
            glReadBuffer(GL_NONE);

            int status = glCheckFramebufferStatus(GL_FRAMEBUFFER);
            if (status != GL_FRAMEBUFFER_COMPLETE) {
                throw new IllegalStateException("Incomplete framebuffer: 0x" + Integer.toHexString(status));
            }

            glBindFramebuffer(GL_FRAMEBUFFER, 0);
        } catch (RuntimeException | Error e) {
            close();
            throw e;
        }
    }

    public void beginPass() {
        glBindFramebuffer(GL_FRAMEBUFFER, frameBufferId);
        glViewport(0, 0, size, size);
    }

    public void selectFace(int face) {
        if (face < 0 || face >= 6) {
            throw new IllegalArgumentException("Invalid cubemap face: " + face);
        }

        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_TEXTURE_CUBE_MAP_POSITIVE_X + face, textureId, 0);

        glClear(GL_DEPTH_BUFFER_BIT);
    }

    public void endPass() {
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
    }

    public void bindTexture(int textureUnit) {
        glActiveTexture(GL_TEXTURE0 + textureUnit);
        glBindTexture(GL_TEXTURE_CUBE_MAP, textureId);
    }

    public int getSize() {
        return size;
    }

    @Override
    public void close() {
        glDeleteTextures(textureId);
        glDeleteFramebuffers(frameBufferId);
    }
}
