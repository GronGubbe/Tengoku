package net.grongubbe.tengoku.client.render;

import net.grongubbe.tengoku.client.asset.assets.ShaderAsset;
import net.grongubbe.tengoku.client.options.Options;
import net.grongubbe.tengoku.client.render.gpu.GpuResourceCache;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuMaterial;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuMesh;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuShader;
import net.grongubbe.tengoku.client.render.gpu.shader.Uniforms;
import net.grongubbe.tengoku.client.render.gpu.shadow.ShadowMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL;

import java.util.List;

import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL30C.GL_FRAMEBUFFER_SRGB;
import static org.lwjgl.opengl.GL32C.GL_TEXTURE_CUBE_MAP_SEAMLESS;

public final class Renderer implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger(Renderer.class);

    private final ShadowMap shadowMap;

    private final GpuShader depthShader;
    private final GpuShader mainShader;

    private int width;
    private int height;

    public Renderer(ShaderAsset mainShader, ShaderAsset depthShader, GpuResourceCache gpuResourceCache, int shadowMapSize) {
        GL.createCapabilities();
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_FRAMEBUFFER_SRGB);
        glEnable(GL_TEXTURE_CUBE_MAP_SEAMLESS);
        glClearColor(0.0f, 0.0f, 0.0f, 1.0f);

        shadowMap = new ShadowMap(shadowMapSize);

        this.depthShader = gpuResourceCache.getOrCreate(depthShader, GpuShader.class, GpuShader::fromAsset);
        this.mainShader = gpuResourceCache.getOrCreate(mainShader, GpuShader.class, GpuShader::fromAsset);
    }

    public void render(RenderFrame renderFrame) {
        renderShadowPass(renderFrame);
        renderMainPass(renderFrame);
    }

    private void renderShadowPass(RenderFrame renderFrame) {
        if (!Options.SHADOWS_ENABLED.getValue() || renderFrame.pointLightData().isEmpty()) {
            return;
        }

        Vector3f lightPos = renderFrame.pointLightData().getFirst().position();

        depthShader.bind();

        depthShader.setUniform(Uniforms.LIGHT_POSITION, lightPos);
        depthShader.setUniform(Uniforms.FAR_PLANE, RenderConstants.SHADOW_FAR_PLANE);

        shadowMap.beginPass();

        for (int i = 0; i < 6; i++) {
            Matrix4f lightMatrix = new Matrix4f()
                    .perspective((float) Math.toRadians(90), 1.0f, RenderConstants.SHADOW_NEAR_PLANE, RenderConstants.SHADOW_FAR_PLANE)
                    .lookAt(lightPos, new Vector3f(lightPos).add(RenderConstants.FACE_DIRECTIONS[i]), RenderConstants.FACE_UPS[i]);

            shadowMap.selectFace(i);

            depthShader.setUniform(Uniforms.LIGHT_MATRIX, lightMatrix);

            for (RenderInstance renderInstance : renderFrame.renderInstances()) {
                depthShader.setUniform(Uniforms.MODEL_MATRIX, renderInstance.modelMatrix());
                drawMesh(renderInstance.gpuMesh());
            }
        }

        shadowMap.endPass();
        depthShader.unbind();
    }

    private void renderMainPass(RenderFrame renderFrame) {
        glViewport(0, 0, width, height);
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        mainShader.bind();

        int shadowTextureUnit = RenderConstants.SHADOW_MAP_TEXTURE_UNIT;

        shadowMap.bindTexture(shadowTextureUnit);

        mainShader.setUniform(Uniforms.SHADOW_MAP, shadowTextureUnit);
        mainShader.setUniform(Uniforms.FAR_PLANE, RenderConstants.SHADOW_FAR_PLANE);
        mainShader.setUniform(Uniforms.SHADOWS_ENABLED, Options.SHADOWS_ENABLED.getValue() ? 1 : 0);
        mainShader.setUniform(Uniforms.SHADOW_MAP_SIZE, shadowMap.getSize());
        mainShader.setUniform(Uniforms.SHADOW_FILTER_RADIUS, Options.SHADOW_FILTER_RADIUS.getValue());
        mainShader.setUniform(Uniforms.SHADOW_SOFTNESS, Options.SHADOW_SOFTNESS.getValue());
        mainShader.setUniform(Uniforms.SHADOW_ROTATE_SAMPLES, Options.SHADOW_ROTATE_SAMPLES.getValue() ? 1 : 0);

        mainShader.setUniform(Uniforms.VIEW_MATRIX, renderFrame.cameraData().viewMatrix());
        mainShader.setUniform(Uniforms.PROJECTION_MATRIX, renderFrame.cameraData().projectionMatrix());
        mainShader.setUniform(Uniforms.CAMERA_POSITION, renderFrame.cameraData().position());

        List<PointLightData> lights = renderFrame.pointLightData();
        int lightCount = Math.min(lights.size(), RenderConstants.MAX_POINT_LIGHTS);

        if (lights.size() > lightCount) {
            LOGGER.warn("Lights in frame exceeded maximum {} ({})", RenderConstants.MAX_POINT_LIGHTS, lights.size());
        }

        mainShader.setUniform(Uniforms.POINT_LIGHT_COUNT, lightCount);

        for (int i = 0; i < lightCount; i++) {
            PointLightData light = lights.get(i);

            String prefix = Uniforms.POINT_LIGHTS + "[" + i + "]";
            mainShader.setUniform(prefix + ".position", light.position());
            mainShader.setUniform(prefix + ".color", light.color());
            mainShader.setUniform(prefix + ".intensity", light.intensity());
        }

        mainShader.setUniform(Uniforms.AMBIENT_INTENSITY, 0.015f);

        for (RenderInstance renderInstance : renderFrame.renderInstances()) {
            GpuMesh gpuMesh = renderInstance.gpuMesh();
            GpuMaterial gpuMaterial = renderInstance.gpuMaterial();

            mainShader.setUniform(Uniforms.MODEL_MATRIX, renderInstance.modelMatrix());
            mainShader.setUniform(Uniforms.NORMAL_MATRIX, new Matrix3f(renderInstance.modelMatrix()).invert().transpose());

            gpuMaterial.bind(mainShader);
            drawMesh(gpuMesh);
        }

        mainShader.unbind();
    }

    private void drawMesh(GpuMesh gpuMesh) {
        gpuMesh.bind();

        if (gpuMesh.hasIndices()) {
            glDrawElements(gpuMesh.getPrimitiveMode(), gpuMesh.getIndexCount(), GL_UNSIGNED_INT, 0L);
        } else {
            glDrawArrays(gpuMesh.getPrimitiveMode(), 0, gpuMesh.getVertexCount());
        }

        gpuMesh.unbind();
    }

    public void resize(int width, int height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public void close() {
        depthShader.unbind();
        mainShader.unbind();

        shadowMap.close();
    }
}
