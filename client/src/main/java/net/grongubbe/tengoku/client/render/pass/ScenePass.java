package net.grongubbe.tengoku.client.render.pass;

import net.grongubbe.tengoku.client.asset.assets.ShaderAsset;
import net.grongubbe.tengoku.client.options.Options;
import net.grongubbe.tengoku.client.render.PointLightData;
import net.grongubbe.tengoku.client.render.RenderConstants;
import net.grongubbe.tengoku.client.render.RenderFrame;
import net.grongubbe.tengoku.client.render.RenderInstance;
import net.grongubbe.tengoku.client.render.gpu.GpuResourceCache;
import net.grongubbe.tengoku.client.render.gpu.RenderTarget;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuMaterial;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuMesh;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuShader;
import net.grongubbe.tengoku.client.render.gpu.shader.Uniforms;
import net.grongubbe.tengoku.client.render.gpu.shadow.ShadowMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.joml.Matrix3f;

import java.util.List;

import static org.lwjgl.opengl.GL11C.*;

public final class ScenePass implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger(ScenePass.class);
    private final GpuShader shader;

    public ScenePass(ShaderAsset shader, GpuResourceCache gpuResourceCache) {
        this.shader = gpuResourceCache.getOrCreate(shader, GpuShader.class, GpuShader::fromAsset);
    }

    public void render(RenderFrame frame, ShadowMap shadowMap, RenderTarget target) {
        target.bind();
        glEnable(GL_DEPTH_TEST);
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        shader.bind();

        shader.setUniform(Uniforms.VIEW_MATRIX, frame.cameraData().viewMatrix());
        shader.setUniform(Uniforms.PROJECTION_MATRIX, frame.cameraData().projectionMatrix());
        shader.setUniform(Uniforms.CAMERA_POSITION, frame.cameraData().position());

        List<PointLightData> lights = frame.pointLightData();
        int lightCount = Math.min(lights.size(), RenderConstants.MAX_POINT_LIGHTS);

        if (lights.size() > lightCount) {
            LOGGER.warn("Lights in frame exceeded maximum {} ({})", RenderConstants.MAX_POINT_LIGHTS, lights.size());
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

        int shadowTextureUnit = RenderConstants.SHADOW_MAP_TEXTURE_UNIT;
        shadowMap.bindTexture(shadowTextureUnit);
        shader.setUniform(Uniforms.SHADOW_MAP, shadowTextureUnit);

        shader.setUniform(Uniforms.SHADOW_FAR_PLANE, RenderConstants.SHADOW_FAR_PLANE);

        shader.setUniform(Uniforms.SHADOWS_ENABLED, Options.SHADOWS_ENABLED.getValue());
        shader.setUniform(Uniforms.SHADOW_MAP_SIZE, shadowMap.getSize());
        shader.setUniform(Uniforms.SHADOW_FILTER_RADIUS, Options.SHADOW_FILTER_RADIUS.getValue());
        shader.setUniform(Uniforms.SHADOW_SOFTNESS, Options.SHADOW_SOFTNESS.getValue());
        shader.setUniform(Uniforms.SHADOW_SAMPLE_COUNT, Options.SHADOW_SAMPLE_COUNT.getValue());

        glEnable(GL_CULL_FACE);
        glCullFace(GL_BACK);

        for (RenderInstance renderInstance : frame.renderInstances()) {
            GpuMesh gpuMesh = renderInstance.gpuMesh();
            GpuMaterial gpuMaterial = renderInstance.gpuMaterial();

            if (gpuMaterial.isDoubleSided()) {
                glDisable(GL_CULL_FACE);
            } else {
                glEnable(GL_CULL_FACE);
            }

            shader.setUniform(Uniforms.MODEL_MATRIX, renderInstance.modelMatrix());
            shader.setUniform(Uniforms.NORMAL_MATRIX, new Matrix3f(renderInstance.modelMatrix()).invert().transpose());

            gpuMaterial.bind(shader);
            gpuMesh.draw();
        }

        glEnable(GL_CULL_FACE);
        shader.unbind();
    }

    @Override
    public void close() {
        shader.unbind();
    }
}
