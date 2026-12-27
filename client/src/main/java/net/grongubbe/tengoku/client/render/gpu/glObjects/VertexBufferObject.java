package net.grongubbe.tengoku.client.render.gpu.glObjects;

import java.nio.FloatBuffer;

import static org.lwjgl.opengl.GL15C.*;

public final class VertexBufferObject implements AutoCloseable {
    private final int vbo;

    public VertexBufferObject() {
        vbo = glGenBuffers();
    }

    public void upload(float[] data, int usage) {
        glBufferData(GL_ARRAY_BUFFER, data, usage);
    }

    public void upload(FloatBuffer data, int usage) {
        glBufferData(GL_ARRAY_BUFFER, data, usage);
    }

    public void bind() {
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
    }

    public void unbind() {
        glBindBuffer(GL_ARRAY_BUFFER, 0);
    }

    @Override
    public void close() {
        glDeleteBuffers(vbo);
    }
}
