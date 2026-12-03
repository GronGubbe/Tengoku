package net.grongubbe.tengoku.client.render;

import net.grongubbe.tengoku.client.asset.assets.ModelAsset;
import net.grongubbe.tengoku.client.ecs.components.CameraComponent;
import net.grongubbe.tengoku.client.ecs.components.ModelComponent;
import net.grongubbe.tengoku.client.ecs.components.PointLightComponent;
import net.grongubbe.tengoku.client.ecs.components.TransformComponent;
import net.grongubbe.tengoku.client.ecs.Entity;
import net.grongubbe.tengoku.client.ecs.World;
import net.grongubbe.tengoku.client.render.gpu.GpuResourceCache;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuMaterial;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuMesh;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public final class RenderExtractor implements AutoCloseable {
    private final GpuResourceCache gpuResourceCache = new GpuResourceCache();

    public RenderFrame extract(World world, float aspectRatio) {
        CameraData cameraData;
        List<RenderInstance> renderInstances = new ArrayList<>();
        List<PointLightData> pointLightData = new ArrayList<>();

        Entity camera = world.query(TransformComponent.class, CameraComponent.class).getFirst();
        List<Entity> models = world.query(TransformComponent.class, ModelComponent.class);
        List<Entity> lights = world.query(TransformComponent.class, PointLightComponent.class);

        TransformComponent cameraTransform = world.getComponent(camera, TransformComponent.class);
        CameraComponent cameraComponent = world.getComponent(camera, CameraComponent.class);

        Matrix4f viewMatrix = cameraTransform.matrix(new Matrix4f()).invert();
        Matrix4f projectionMatrix = new Matrix4f().perspective(cameraComponent.fieldOfView(), aspectRatio, cameraComponent.nearPlane(), cameraComponent.farPlane());
        Vector3f cameraPosition = cameraTransform.position();

        cameraData = new CameraData(viewMatrix, projectionMatrix, cameraPosition);

        for (Entity entity : models) {
            TransformComponent transform = world.getComponent(entity, TransformComponent.class);
            ModelComponent model = world.getComponent(entity, ModelComponent.class);

            for (ModelAsset.ModelPart part : model.getModelAsset().getModelParts()) {
                GpuMesh gpuMesh = gpuResourceCache.getOrCreate(part.mesh(), GpuMesh.class, GpuMesh::fromMeshAsset);
                GpuMaterial gpuMaterial = gpuResourceCache.getOrCreate(part.material(), GpuMaterial.class, GpuMaterial::fromMaterialAsset);
                Matrix4f modelMatrix = new Matrix4f();
                transform.matrix(modelMatrix);
                modelMatrix.mul(part.transform());

                RenderInstance renderInstance = new RenderInstance(gpuMesh, gpuMaterial, modelMatrix);
                renderInstances.add(renderInstance);
            }
        }

        for (Entity entity : lights) {
            TransformComponent transform = world.getComponent(entity, TransformComponent.class);
            PointLightComponent light = world.getComponent(entity, PointLightComponent.class);

            pointLightData.add(new PointLightData(transform.position(), light.color(), light.intensity()));
        }

        return new RenderFrame(cameraData, renderInstances, pointLightData);
    }

    @Override
    public void close() {
        gpuResourceCache.close();
    }
}