package net.grongubbe.tengoku.client.ecs.components;

import net.grongubbe.tengoku.client.ecs.Entity;
import net.grongubbe.tengoku.client.ecs.IComponent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class HierarchyComponent implements IComponent {
    private static final Logger LOGGER = LogManager.getLogger(HierarchyComponent.class);

    private Entity parent;
    private final Set<Entity> children = new HashSet<>();

    public Entity getParent() {
        return parent;
    }

    public void setParent(Entity parent) {
        this.parent = parent;
    }

    public List<Entity> getChildren() {
        return List.copyOf(children);
    }

    public void addChild(Entity child) {
        if (!children.add(child)) {
            LOGGER.warn("Tried to add a child that is already a child of the entity");
        }
    }

    public void removeChild(Entity child) {
        if (!children.contains(child)) {
            LOGGER.warn("Tried to remove a child that isn't a child");
            return;
        }

        children.remove(child);
    }
}
