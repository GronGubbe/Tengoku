package net.grongubbe.tengoku.client.render.gpu.glObjects;

import org.lwjgl.system.MemoryUtil;

import java.nio.FloatBuffer;

import static org.lwjgl.opengl.GL15C.*;

public final class VertexBufferObject implements AutoCloseable {
    private final int vbo;

    public VertexBufferObject(float[] positions, float[] normals, float[] texCoords, float[] tangents) {
        vbo = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vbo);

        int vertexCount = positions.length / 3;

        FloatBuffer buffer = MemoryUtil.memAllocFloat(vertexCount * 12);

        for (int i = 0; i < vertexCount; i++) {
            int positionIndex = i * 3;
            int normalIndex = i * 3;
            int texCoordIndex = i * 2;
            int tangentIndex = i * 4;

            buffer.put(positions[positionIndex]);
            buffer.put(positions[positionIndex + 1]);
            buffer.put(positions[positionIndex + 2]);

            buffer.put(normals[normalIndex]);
            buffer.put(normals[normalIndex + 1]);
            buffer.put(normals[normalIndex + 2]);

            buffer.put(texCoords[texCoordIndex]);
            buffer.put(texCoords[texCoordIndex + 1]);

            buffer.put(tangents[tangentIndex]);
            buffer.put(tangents[tangentIndex + 1]);
            buffer.put(tangents[tangentIndex + 2]);
            buffer.put(tangents[tangentIndex + 3]);
        }

        buffer.flip();

        glBufferData(GL_ARRAY_BUFFER, buffer, GL_STATIC_DRAW);
        MemoryUtil.memFree(buffer);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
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
