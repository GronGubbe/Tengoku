package net.grongubbe.tengoku.client.render;

import net.grongubbe.tengoku.client.asset.assets.ShaderAsset;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuMaterial;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuMesh;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuShader;
import net.grongubbe.tengoku.client.render.gpu.shader.Uniforms;
import net.grongubbe.tengoku.common.io.FileIO;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.joml.Matrix3f;
import org.lwjgl.opengl.GL;

import java.io.IOException;
import java.util.List;

import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL30C.GL_FRAMEBUFFER_SRGB;

public final class Renderer implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger(Renderer.class);
    private static final int MAX_POINT_LIGHTS = 16;

    private final GpuShader shader;

    public Renderer() {
        GL.createCapabilities();
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_FRAMEBUFFER_SRGB);
        glClearColor(0.0f, 0.0f, 0.0f, 1.0f);

        ShaderAsset shaderAsset;

        try {
            shaderAsset = new ShaderAsset(
                    null,
                    FileIO.readString("C:\\Users\\Test\\Desktop\\Tengoku\\client\\src\\main\\resources\\shaders\\default.vert"),
                    FileIO.readString("C:\\Users\\Test\\Desktop\\Tengoku\\client\\src\\main\\resources\\shaders\\default.frag")
            );
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        shader = GpuShader.fromShaderAsset(shaderAsset);
    }

    public void render(RenderFrame renderFrame) {
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        shader.bind();

        shader.setUniform(Uniforms.VIEW, renderFrame.cameraData().viewMatrix());
        shader.setUniform(Uniforms.PROJECTION, renderFrame.cameraData().projectionMatrix());
        shader.setUniform(Uniforms.CAMERA_POSITION, renderFrame.cameraData().position());

        List<PointLightData> lights = renderFrame.pointLightData();
        int lightCount = Math.min(lights.size(), MAX_POINT_LIGHTS);

        if (lights.size() > lightCount) {
            LOGGER.warn("Lights in frame exceeded maximum {} ({})", MAX_POINT_LIGHTS, lights.size());
        }

        shader.setUniform(Uniforms.POINT_LIGHT_COUNT, lightCount);

        for (int i = 0; i < lightCount; i++) {
            PointLightData light = lights.get(i);

            String prefix = Uniforms.POINT_LIGHTS + "[" + i + "]";
            shader.setUniform(prefix + ".position", light.position());
            shader.setUniform(prefix + ".color", light.color());
            shader.setUniform(prefix + ".intensity", light.intensity());
        }

        shader.setUniform(Uniforms.AMBIENT_INTENSITY, 0.015f);

        for (RenderInstance renderInstance : renderFrame.renderInstances()) {
            GpuMesh gpuMesh = renderInstance.gpuMesh();
            GpuMaterial gpuMaterial = renderInstance.gpuMaterial();

            shader.setUniform(Uniforms.MODEL, renderInstance.modelMatrix());
            shader.setUniform(Uniforms.NORMAL_MATRIX, new Matrix3f(renderInstance.modelMatrix()).invert().transpose());

            gpuMaterial.bind(shader);
            gpuMesh.bind();

            if (gpuMesh.hasIndices()) {
                glDrawElements(gpuMesh.getPrimitiveMode(), gpuMesh.getIndexCount(), GL_UNSIGNED_INT, 0L);
            } else {
                glDrawArrays(gpuMesh.getPrimitiveMode(), 0, gpuMesh.getVertexCount());
            }

            gpuMesh.unbind();
        }

        shader.unbind();
    }

    public void resize(int width, int height) {
        glViewport(0, 0, width, height);
    }

    @Override
    public void close() {
        shader.unbind();

        shader.close();
    }
}
