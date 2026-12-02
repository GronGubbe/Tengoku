package net.grongubbe.tengoku.client.render;

import java.util.List;

public record RenderFrame(CameraData cameraData, List<RenderInstance> renderInstances, List<PointLightData> pointLightData) {
    public RenderFrame {
        renderInstances = List.copyOf(renderInstances);
        pointLightData = List.copyOf(pointLightData);
    }
}
