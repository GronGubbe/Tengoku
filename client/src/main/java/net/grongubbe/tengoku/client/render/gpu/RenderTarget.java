package net.grongubbe.tengoku.client.render.gpu;

import net.grongubbe.tengoku.client.render.gpu.glObjects.FrameBufferObject;
import net.grongubbe.tengoku.client.render.gpu.glObjects.GLTexture;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL13C.GL_TEXTURE0;
import static org.lwjgl.opengl.GL13C.glActiveTexture;
import static org.lwjgl.opengl.GL14C.GL_DEPTH_COMPONENT24;
import static org.lwjgl.opengl.GL30C.*;

public final class RenderTarget implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger(RenderTarget.class);

    private final FrameBufferObject fbo;

    private GLTexture colorTexture;
    private GLTexture depthTexture;

    private int width;
    private int height;

    public RenderTarget(int width, int height, boolean useColor, boolean useDepth) {
        this.fbo = new FrameBufferObject();

        this.width = width;
        this.height = height;

        try {
            if (useColor) {
                colorTexture = new GLTexture(width, height, GL_TEXTURE_2D, GL_RGBA16F, GL_RGBA, GL_FLOAT, null);

                fbo.bind();
                fbo.attachTexture2D(GL_COLOR_ATTACHMENT0, colorTexture.id());
            } else {
                colorTexture = null;
            }

            if (useDepth) {
                depthTexture = new GLTexture(width, height, GL_TEXTURE_2D, GL_DEPTH_COMPONENT24, GL_DEPTH_COMPONENT, GL_FLOAT, null);

                depthTexture.bind();
                depthTexture.setFilter(GL_NEAREST, GL_NEAREST);

                fbo.bind();
                fbo.attachTexture2D(GL_DEPTH_ATTACHMENT, depthTexture.id());
                depthTexture.unbind();
            } else {
                depthTexture = null;
            }

            fbo.bind();

            fbo.setDrawBuffers(useColor ? GL_COLOR_ATTACHMENT0 : GL_NONE);

            if (!useColor) {
                fbo.setReadBuffer(GL_NONE);
            }

            fbo.checkComplete();
            FrameBufferObject.unbind();

        } catch (RuntimeException | Error e) {
            close();
            throw e;
        }
    }

    public void resize(int width, int height) {
        if (this.width == width && this.height == height)  {
            return;
        }

        this.width = width;
        this.height = height;

        if (colorTexture != null) {
            colorTexture.bind();
            colorTexture.resize(width, height);
        }

        if (depthTexture != null) {
            depthTexture.bind();
            depthTexture.resize(width, height);
        }
    }

    public void bind() {
        glViewport(0, 0, width, height);
        fbo.bind();
    }

    public void bindColorTexture(int unit) {
        if (colorTexture == null) {
            LOGGER.warn("RenderTarget has no color attachment");
            return;
        }

        glActiveTexture(GL_TEXTURE0 + unit);
        colorTexture.bind();
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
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
