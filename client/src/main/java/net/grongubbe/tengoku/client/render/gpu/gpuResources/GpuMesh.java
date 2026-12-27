package net.grongubbe.tengoku.client.render.gpu.gpuResources;

import net.grongubbe.tengoku.client.asset.assets.MeshAsset;
import net.grongubbe.tengoku.client.enums.mesh.PrimitiveMode;
import net.grongubbe.tengoku.client.render.gpu.IGpuResource;
import net.grongubbe.tengoku.client.render.gpu.glObjects.ElementBufferObject;
import net.grongubbe.tengoku.client.render.gpu.glObjects.VertexArrayObject;
import net.grongubbe.tengoku.client.render.gpu.glObjects.VertexBufferObject;
import org.lwjgl.system.MemoryUtil;

import java.nio.FloatBuffer;

import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL15C.GL_STATIC_DRAW;
import static org.lwjgl.opengl.GL20C.glEnableVertexAttribArray;
import static org.lwjgl.opengl.GL20C.glVertexAttribPointer;

public final class GpuMesh implements IGpuResource<MeshAsset> {
    private final VertexArrayObject vao;
    private final VertexBufferObject vbo;
    private final ElementBufferObject ebo;

    private final boolean hasIndices;

    private final int vertexCount;
    private final int indexCount;

    private final int primitiveMode;

    private GpuMesh(float[] positions, float[] normals, float[] texCoords, float[] tangents, int[] indices, PrimitiveMode primitiveMode) {
        if (positions.length % 3 != 0) {
            throw new IllegalArgumentException("Positions length must be a multiple of 3");
        }

        this.vertexCount = positions.length / 3;

        if (normals.length != positions.length) {
            throw new IllegalArgumentException("Normals length must be equal to positions.length");
        }

        if (texCoords.length != vertexCount * 2) {
            throw new IllegalArgumentException("Texture coordinates length must be equal to (positions.length / 3) * 2");
        }

        if (tangents.length != vertexCount * 4) {
            throw new IllegalArgumentException("Tangents length must be equal to vertexCount * 4");
        }

        vao = new VertexArrayObject();
        vbo = new VertexBufferObject();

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

        vbo.bind();
        vbo.upload(buffer, GL_STATIC_DRAW);

        MemoryUtil.memFree(buffer);

        vao.bind();

        glVertexAttribPointer(0, 3, GL_FLOAT, false, 12 * Float.BYTES, 0L);
        glVertexAttribPointer(1, 3, GL_FLOAT, false, 12 * Float.BYTES, 3L * Float.BYTES);
        glVertexAttribPointer(2, 2, GL_FLOAT, false, 12 * Float.BYTES, 6L * Float.BYTES);
        glVertexAttribPointer(3, 4, GL_FLOAT, false, 12 * Float.BYTES, 8L * Float.BYTES);
        glEnableVertexAttribArray(0);
        glEnableVertexAttribArray(1);
        glEnableVertexAttribArray(2);
        glEnableVertexAttribArray(3);

        if (indices != null) {
            hasIndices = true;

            ebo = new ElementBufferObject(indices);
            indexCount = indices.length;
        } else {
            hasIndices = false;

            ebo = null;
            indexCount = 0;
        }

        vao.unbind();
        vbo.unbind();

        this.primitiveMode = switch (primitiveMode) {
            case POINTS -> GL_POINTS;
            case LINES -> GL_LINES;
            case LINE_LOOP -> GL_LINE_LOOP;
            case LINE_STRIP -> GL_LINE_STRIP;
            case TRIANGLES -> GL_TRIANGLES;
            case TRIANGLE_STRIP -> GL_TRIANGLE_STRIP;
            case TRIANGLE_FAN -> GL_TRIANGLE_FAN;
        };
    }

    public static GpuMesh fromAsset(MeshAsset meshAsset) {
        return new GpuMesh(
                meshAsset.getPositions(),
                meshAsset.getNormals(),
                meshAsset.getTextureCoordinates().get(0),
                meshAsset.getTangents(),
                meshAsset.getIndices(),
                meshAsset.getPrimitiveMode()
        );
    }

    public void bind() {
        vao.bind();
    }

    public void unbind() {
        vao.unbind();
    }

    public void draw() {
        bind();

        if (hasIndices) {
            glDrawElements(primitiveMode, indexCount, GL_UNSIGNED_INT, 0L);
        } else {
            glDrawArrays(primitiveMode, 0, vertexCount);
        }

        unbind();
    }

    @Override
    public void close() {
        vao.close();
        vbo.close();

        if (hasIndices) {
            ebo.close();
        }
    }
}
