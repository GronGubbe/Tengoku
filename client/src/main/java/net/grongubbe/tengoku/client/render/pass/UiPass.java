package net.grongubbe.tengoku.client.render.pass;

import net.grongubbe.tengoku.client.asset.assets.ShaderAsset;
import net.grongubbe.tengoku.client.render.RenderConstants;
import net.grongubbe.tengoku.client.render.gpu.GpuResourceCache;
import net.grongubbe.tengoku.client.render.gpu.glObjects.ElementBufferObject;
import net.grongubbe.tengoku.client.render.gpu.glObjects.GLTexture;
import net.grongubbe.tengoku.client.render.gpu.glObjects.VertexArrayObject;
import net.grongubbe.tengoku.client.render.gpu.glObjects.VertexBufferObject;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuShader;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuTexture;
import net.grongubbe.tengoku.client.render.gpu.shader.Uniforms;
import net.grongubbe.tengoku.client.render.ui.text.Font;
import net.grongubbe.tengoku.client.render.ui.draw.IUiDrawCommand;
import net.grongubbe.tengoku.client.render.ui.draw.RectCommand;
import net.grongubbe.tengoku.client.render.ui.draw.TextCommand;
import org.joml.Vector2f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;

import java.nio.ByteBuffer;
import java.util.List;

import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL13C.GL_TEXTURE0;
import static org.lwjgl.opengl.GL13C.glActiveTexture;
import static org.lwjgl.opengl.GL15C.GL_DYNAMIC_DRAW;
import static org.lwjgl.opengl.GL20C.glEnableVertexAttribArray;
import static org.lwjgl.opengl.GL20C.glVertexAttribPointer;
import static org.lwjgl.opengl.GL30C.GL_FRAMEBUFFER;
import static org.lwjgl.opengl.GL30C.glBindFramebuffer;

public final class UiPass implements AutoCloseable {
    private final GpuShader shader;

    private final VertexArrayObject vao;
    private final VertexBufferObject vbo;
    private final ElementBufferObject ebo;

    private final GLTexture whiteTexture;

    private final GpuResourceCache gpuResourceCache;

    public UiPass(ShaderAsset shader, GpuResourceCache gpuResourceCache) {
        this.shader = gpuResourceCache.getOrCreate(shader, GpuShader.class, GpuShader::fromAsset);
        this.gpuResourceCache = gpuResourceCache;

        vao = new VertexArrayObject();
        vbo = new VertexBufferObject();
        vao.bind();
        vbo.bind();

        try (MemoryStack stack = MemoryStack.stackPush()) {
            ByteBuffer white = stack.bytes((byte) 255, (byte) 255, (byte) 255, (byte) 255);
            whiteTexture = new GLTexture(1, 1, GL_TEXTURE_2D, GL_RGBA8, GL_RGBA, GL_UNSIGNED_BYTE, white);
        }

        glVertexAttribPointer(0, 2, GL_FLOAT, false, 4 * Float.BYTES, 0);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, 4 * Float.BYTES, 2L * Float.BYTES);
        glEnableVertexAttribArray(1);

        ebo = new ElementBufferObject(new int[] {0, 1, 2, 2, 1, 3});

        vao.unbind();
        vbo.unbind();
    }

    public void render(int width, int height, List<IUiDrawCommand> commands) {
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
        glViewport(0, 0, width, height);

        glDisable(GL_DEPTH_TEST);
        glDisable(GL_CULL_FACE);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        shader.bind();
        vao.bind();

        shader.setUniform(Uniforms.WINDOW_SIZE, new Vector2f(width, height));
        shader.setUniform(Uniforms.UI_TEXTURE, RenderConstants.UI_TEXTURE_UNIT);

        glActiveTexture(GL_TEXTURE0 + RenderConstants.UI_TEXTURE_UNIT);

        for (IUiDrawCommand command : commands) {
            if (command instanceof RectCommand rect) {
                whiteTexture.bind();
                drawQuad(rect.x(), rect.y(), rect.width(), rect.height(), 0, 0, 1, 1, rect.color());
            }

            if (command instanceof TextCommand text) {
                drawText(text.font(), text.scale(), text.text(), text.x(), text.y(), text.color());
            }
        }

        vao.unbind();

        glDisable(GL_BLEND);
    }

    private void drawText(Font font, int scale, String text, float x, float y, Vector4f color) {
        gpuResourceCache.getOrCreate(font.texture(), GpuTexture.class, GpuTexture::fromAsset).bind(RenderConstants.UI_TEXTURE_UNIT);

        float w = font.glyphWidth() * scale;
        float h = font.glyphHeight() * scale;
        float columns = font.columns();
        float rows = font.rows();

        for (int i = 0; i < text.length(); i++) {
            int index = font.glyphIndex(text.charAt(i));
            int column = index % font.columns();
            int row = index / font.columns();

            drawQuad(x + i * w, y, w, h, column / columns, row / rows, (column + 1) / columns, (row + 1) / rows, color);
        }
    }

    private void drawQuad(float x, float y, float w, float h, float u0, float v0, float u1, float v1, Vector4f color) {
        float[] vertices = {
                x + w, y,     u1, v0,
                x,     y,     u0, v0,
                x + w, y + h, u1, v1,
                x,     y + h, u0, v1
        };

        vbo.bind();
        vbo.upload(vertices, GL_DYNAMIC_DRAW);
        shader.setUniform(Uniforms.COLOR, color);
        glDrawElements(GL_TRIANGLES, 6, GL_UNSIGNED_INT, 0L);
    }

    @Override
    public void close() {
        vao.close();
        vbo.close();
        ebo.close();

        whiteTexture.close();
    }
}
