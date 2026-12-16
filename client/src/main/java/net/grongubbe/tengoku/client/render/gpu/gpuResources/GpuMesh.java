package net.grongubbe.tengoku.client.render.gpu.gpuResources;

import net.grongubbe.tengoku.client.asset.assets.MeshAsset;
import net.grongubbe.tengoku.client.enums.mesh.PrimitiveMode;
import net.grongubbe.tengoku.client.render.gpu.GpuResourceCache;
import net.grongubbe.tengoku.client.render.gpu.IGpuResource;
import net.grongubbe.tengoku.client.render.gpu.mesh.ElementBufferObject;
import net.grongubbe.tengoku.client.render.gpu.mesh.VertexArrayObject;
import net.grongubbe.tengoku.client.render.gpu.mesh.VertexBufferObject;

import static org.lwjgl.opengl.GL11C.*;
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
        vbo = new VertexBufferObject(positions, normals, texCoords, tangents);

        vao.bind();
        vbo.bind();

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

    public boolean hasIndices() {
        return hasIndices;
    }

    public int getIndexCount() {
        return indexCount;
    }

    public int getVertexCount() {
        return vertexCount;
    }

    public int getPrimitiveMode() {
        return primitiveMode;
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
