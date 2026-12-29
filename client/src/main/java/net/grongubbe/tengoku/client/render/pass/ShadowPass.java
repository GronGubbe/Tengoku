package net.grongubbe.tengoku.client.render.pass;

import net.grongubbe.tengoku.client.asset.assets.ShaderAsset;
import net.grongubbe.tengoku.client.options.Options;
import net.grongubbe.tengoku.client.render.RenderConstants;
import net.grongubbe.tengoku.client.render.RenderFrame;
import net.grongubbe.tengoku.client.render.RenderInstance;
import net.grongubbe.tengoku.client.render.gpu.GpuResourceCache;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuMaterial;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuShader;
import net.grongubbe.tengoku.client.render.gpu.shader.Uniforms;
import net.grongubbe.tengoku.client.render.gpu.shadow.ShadowMap;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import static org.lwjgl.opengl.GL11C.*;

public final class ShadowPass implements AutoCloseable {
    private static final Vector3f[] FACE_DIRECTIONS = {
            new Vector3f( 1, 0, 0),
            new Vector3f(-1, 0, 0),
            new Vector3f( 0, 1, 0),
            new Vector3f( 0,-1, 0),
            new Vector3f( 0, 0, 1),
            new Vector3f( 0, 0,-1)
    };

    private static final Vector3f[] FACE_UPS = {
            new Vector3f(0,-1, 0),
            new Vector3f(0,-1, 0),
            new Vector3f(0, 0, 1),
            new Vector3f(0, 0,-1),
            new Vector3f(0,-1, 0),
            new Vector3f(0,-1, 0)
    };

    private final GpuShader shader;
    private final ShadowMap shadowMap;

    public ShadowPass(ShaderAsset shader, GpuResourceCache gpuResourceCache, int size) {
        this.shader = gpuResourceCache.getOrCreate(shader, GpuShader.class, GpuShader::fromAsset);
        shadowMap = new ShadowMap(size);
    }

    public void render(RenderFrame frame) {
        if (!Options.SHADOWS_ENABLED.getValue() || frame.pointLightData().isEmpty()) {
            return;
        }

        glEnable(GL_DEPTH_TEST);

        Vector3f lightPos = frame.pointLightData().getFirst().position();

        shader.bind();

        shader.setUniform(Uniforms.LIGHT_POSITION, lightPos);
        shader.setUniform(Uniforms.SHADOW_FAR_PLANE, RenderConstants.SHADOW_FAR_PLANE);

        shadowMap.beginPass();
        glEnable(GL_CULL_FACE);
        glCullFace(GL_BACK);

        for (int i = 0; i < 6; i++) {
            Matrix4f lightMatrix = new Matrix4f()
                    .perspective((float) Math.toRadians(90), 1.0f, RenderConstants.SHADOW_NEAR_PLANE, RenderConstants.SHADOW_FAR_PLANE)
                    .lookAt(lightPos, new Vector3f(lightPos).add(FACE_DIRECTIONS[i]), FACE_UPS[i]);

            shadowMap.selectFace(i);

            shader.setUniform(Uniforms.LIGHT_MATRIX, lightMatrix);

            for (RenderInstance renderInstance : frame.renderInstances()) {
                if (!renderInstance.castsShadows()) {
                    continue;
                }

                if (renderInstance.gpuMaterial().isDoubleSided()) {
                    glDisable(GL_CULL_FACE);
                } else {
                    glEnable(GL_CULL_FACE);
                }

                shader.setUniform(Uniforms.MODEL_MATRIX, renderInstance.modelMatrix());
                renderInstance.gpuMesh().draw();
            }
        }

        glEnable(GL_CULL_FACE);
        shadowMap.endPass();
        shader.unbind();
    }

    public ShadowMap getShadowMap() {
        return shadowMap;
    }

    @Override
    public void close() {
        shader.unbind();
        shadowMap.close();
    }
}
