package net.grongubbe.tengoku.client.render;

import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuMaterial;
import net.grongubbe.tengoku.client.render.gpu.gpuResources.GpuMesh;
import org.joml.Matrix4f;

public record RenderInstance(GpuMesh gpuMesh, GpuMaterial gpuMaterial, Matrix4f modelMatrix, boolean castsShadows) {
}
