package net.grongubbe.tengoku.client.render.gpu.shadow;

import net.grongubbe.tengoku.client.render.gpu.glObjects.FrameBufferObject;
import net.grongubbe.tengoku.client.render.gpu.glObjects.GLTexture;

import java.nio.ByteBuffer;

import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL12C.*;
import static org.lwjgl.opengl.GL13C.*;
import static org.lwjgl.opengl.GL14C.GL_DEPTH_COMPONENT24;
import static org.lwjgl.opengl.GL30C.*;

public final class ShadowMap implements AutoCloseable {
    private final FrameBufferObject fbo;
    private final GLTexture depthTexture;

    private final int size;

    public ShadowMap(int size) {
        fbo = new FrameBufferObject();
        depthTexture = new GLTexture(size, size, GL_TEXTURE_CUBE_MAP, GL_DEPTH_COMPONENT24, GL_DEPTH_COMPONENT, GL_FLOAT, null);

        this.size = size;

        depthTexture.bind();
        depthTexture.setParameter(GL_TEXTURE_COMPARE_MODE, GL_COMPARE_REF_TO_TEXTURE);
        depthTexture.setParameter(GL_TEXTURE_COMPARE_FUNC, GL_LEQUAL);

        try {
            fbo.bind();

            fbo.attachCubeFace(GL_DEPTH_ATTACHMENT, depthTexture.id(), 0);

            fbo.setDrawBuffers();
            fbo.setReadBuffer(GL_NONE);

            fbo.checkComplete();

            fbo.unbind();
        } catch (RuntimeException | Error e) {
            close();
            throw e;
        }
    }

    public void beginPass() {
        fbo.bind();
        glViewport(0, 0, size, size);
    }

    public void selectFace(int face) {
        fbo.attachCubeFace(GL_DEPTH_ATTACHMENT, depthTexture.id(), face);

        glClear(GL_DEPTH_BUFFER_BIT);
    }

    public void endPass() {
        fbo.unbind();
    }

    public void bindTexture(int textureUnit) {
        glActiveTexture(GL_TEXTURE0 + textureUnit);
        depthTexture.bind();
    }

    public int getSize() {
        return size;
    }

    @Override
    public void close() {
        depthTexture.close();
        fbo.close();
    }
}
