package net.grongubbe.tengoku.client.render;

import net.grongubbe.tengoku.client.render.ui.draw.IUiDrawCommand;

import java.util.List;

public record RenderFrame(CameraData cameraData, List<RenderInstance> renderInstances, List<PointLightData> pointLightData, List<IUiDrawCommand> uiCommands) {
    public RenderFrame {
        renderInstances = List.copyOf(renderInstances);
        pointLightData = List.copyOf(pointLightData);
        uiCommands = List.copyOf(uiCommands);
    }
}
