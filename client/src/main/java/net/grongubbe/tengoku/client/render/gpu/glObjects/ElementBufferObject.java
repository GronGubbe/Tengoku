package net.grongubbe.tengoku.client.render.gpu.glObjects;

import static org.lwjgl.opengl.GL15C.*;

public final class ElementBufferObject implements AutoCloseable {
    private final int ebo;

    public ElementBufferObject(int[] indices) {
        int buffer = glGenBuffers();

        try {
            glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, buffer);
            glBufferData(GL_ELEMENT_ARRAY_BUFFER, indices, GL_STATIC_DRAW);
        } catch (RuntimeException | Error e) {
            glDeleteBuffers(buffer);
            throw e;
        }

        ebo = buffer;
    }

    @Override
    public void close() {
        glDeleteBuffers(ebo);
    }
}
