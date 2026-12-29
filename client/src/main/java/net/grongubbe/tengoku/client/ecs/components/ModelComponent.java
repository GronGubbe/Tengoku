package net.grongubbe.tengoku.client.ecs.components;

import net.grongubbe.tengoku.client.asset.assets.ModelAsset;
import net.grongubbe.tengoku.client.ecs.IComponent;

import java.util.Objects;

public final class ModelComponent implements IComponent {
    private final ModelAsset modelAsset;
    private final boolean castsShadows;

    public ModelComponent(ModelAsset modelAsset) {
        this(modelAsset, true);
    }

    public ModelComponent(ModelAsset modelAsset, boolean castsShadows) {
        this.modelAsset = Objects.requireNonNull(modelAsset, "modelAsset");
        this.castsShadows = castsShadows;
    }

    public ModelAsset getModelAsset() {
        return modelAsset;
    }

    public boolean castsShadows() {
        return castsShadows;
    }
}