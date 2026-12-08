package net.grongubbe.tengoku.client.render;

import net.grongubbe.tengoku.client.asset.assets.ModelAsset;
import net.grongubbe.tengoku.client.ecs.components.*;
import net.grongubbe.tengoku.client.ecs.Entity;
import net.grongubbe.tengoku.client.ecs.World;
import net.grongubbe.tengoku.client.ecs.systems.EntityHierarchy;
import net.grongubbe.tengoku.client.ecs.transform.TransformService;
import net.grongubbe.tengoku.client.render.gpu.GpuResourceCache;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuMaterial;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuMesh;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public final class RenderExtractor implements AutoCloseable {
    private final GpuResourceCache gpuResourceCache = new GpuResourceCache();

    public RenderFrame extract(World world, float aspectRatio, float alpha) {
        List<RenderInstance> renderInstances = new ArrayList<>();
        List<PointLightData> pointLightData = new ArrayList<>();

        Entity camera = world.query(TransformComponent.class, CameraComponent.class).getFirst();
        List<Entity> models = world.query(TransformComponent.class, ModelComponent.class);
        List<Entity> lights = world.query(TransformComponent.class, PointLightComponent.class);

        TransformComponent cameraTransform = world.getComponent(camera, TransformComponent.class);
        CameraComponent cameraComponent = world.getComponent(camera, CameraComponent.class);

        Vector3f interpolatedPosition = new Vector3f();
        Quaternionf interpolatedRotation = new Quaternionf();
        Vector3f interpolatedScale = new Vector3f();

        Matrix4f transformMatrix = new Matrix4f();

        cameraTransform.interpolatedPosition(alpha, interpolatedPosition);
        interpolatedRotation.set(cameraTransform.rotation());
        interpolatedScale.set(1.0f);

        Matrix4f cameraLocalMatrix = new Matrix4f().translationRotateScale(interpolatedPosition, interpolatedRotation, interpolatedScale);
        Matrix4f cameraWorldMatrix = new Matrix4f(cameraLocalMatrix);

        if (world.hasComponent(camera, HierarchyComponent.class)) {
            Entity parent = world.getComponent(camera, HierarchyComponent.class).getParent();

            if (parent != null) {
                Matrix4f parentWorldMatrix = world.getComponent(parent, TransformComponent.class).interpolatedWorldMatrix(alpha, new Matrix4f());
                parentWorldMatrix.mul(cameraLocalMatrix, cameraWorldMatrix);
            }
        }

        Matrix4f viewMatrix = new Matrix4f(cameraWorldMatrix).invert();
        Matrix4f projectionMatrix = new Matrix4f().perspective(cameraComponent.fieldOfView(), aspectRatio, cameraComponent.nearPlane(), cameraComponent.farPlane());

        cameraWorldMatrix.getTranslation(interpolatedPosition);
        CameraData cameraData = new CameraData(viewMatrix, projectionMatrix, new Vector3f(interpolatedPosition));

        for (Entity entity : models) {
            ModelComponent model = world.getComponent(entity, ModelComponent.class);

            world.getComponent(entity, TransformComponent.class).interpolatedWorldMatrix(alpha, transformMatrix);

            for (ModelAsset.ModelPart part : model.getModelAsset().getModelParts()) {
                GpuMesh gpuMesh = gpuResourceCache.getOrCreate(part.mesh(), GpuMesh.class, GpuMesh::fromMeshAsset);
                GpuMaterial gpuMaterial = gpuResourceCache.getOrCreate(part.material(), GpuMaterial.class, GpuMaterial::fromMaterialAsset);
                Matrix4f modelMatrix = new Matrix4f(transformMatrix);
                modelMatrix.mul(part.transform());

                RenderInstance renderInstance = new RenderInstance(gpuMesh, gpuMaterial, modelMatrix);
                renderInstances.add(renderInstance);
            }
        }

        for (Entity entity : lights) {
            PointLightComponent light = world.getComponent(entity, PointLightComponent.class);

            Matrix4f worldMatrix = world.getComponent(entity, TransformComponent.class).interpolatedWorldMatrix(alpha, new Matrix4f());
            worldMatrix.getTranslation(interpolatedPosition);

            pointLightData.add(new PointLightData(new Vector3f(interpolatedPosition), light.color(), light.intensity()));
        }

        return new RenderFrame(cameraData, renderInstances, pointLightData);
    }

    @Override
    public void close() {
        gpuResourceCache.close();
    }
}
