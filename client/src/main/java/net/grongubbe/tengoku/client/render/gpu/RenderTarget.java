package net.grongubbe.tengoku.client.render.gpu;

import net.grongubbe.tengoku.client.render.gpu.glObjects.FrameBufferObject;
import net.grongubbe.tengoku.client.render.gpu.glObjects.GLTexture;

import java.nio.ByteBuffer;

import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL12C.GL_CLAMP_TO_EDGE;
import static org.lwjgl.opengl.GL14C.*;
import static org.lwjgl.opengl.GL30C.*;

public final class RenderTarget implements AutoCloseable {
    private final FrameBufferObject fbo;

    private final GLTexture colorTexture;
    private final GLTexture depthTexture;

    private int width;
    private int height;

    public RenderTarget(int width, int height) {
        this.fbo = new FrameBufferObject();

        this.width = width;
        this.height = height;

        try {
            colorTexture = new GLTexture(width, height, GL_TEXTURE_2D, GL_RGBA16F, GL_RGBA, GL_FLOAT, null);
            depthTexture = new GLTexture(width, height, GL_TEXTURE_2D, GL_DEPTH_COMPONENT24, GL_DEPTH_COMPONENT, GL_FLOAT, null);

            depthTexture.bind();
            depthTexture.setFilter(GL_NEAREST, GL_NEAREST);

            fbo.bind();

            fbo.attachTexture2D(GL_COLOR_ATTACHMENT0, colorTexture.id());
            fbo.attachTexture2D(GL_DEPTH_ATTACHMENT, depthTexture.id());

            fbo.setDrawBuffers(GL_COLOR_ATTACHMENT0);
            fbo.checkComplete();

            fbo.unbind();
            depthTexture.unbind();
        } catch (RuntimeException | Error e) {
            close();
            throw e;
        }
    }

    public void resize(int width, int height) {
        this.width = width;
        this.height = height;

        colorTexture.bind();
        colorTexture.resize(width, height);
        depthTexture.bind();
        depthTexture.resize(width, height);
    }

    public void bind() {
        glViewport(0, 0, width, height);
        fbo.bind();
    }

    public void bindColorTexture(int unit) {
        glActiveTexture(GL_TEXTURE0 + unit);
        colorTexture.bind();
    }

    @Override
    public void close() {
        if (depthTexture != null) {
            depthTexture.close();
        }

        if (colorTexture != null) {
            colorTexture.close();
        }

        fbo.close();
    }
}
