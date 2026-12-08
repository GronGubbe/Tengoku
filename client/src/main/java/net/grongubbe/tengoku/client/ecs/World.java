package net.grongubbe.tengoku.client.ecs;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class World {
    private final Map<Class<? extends IComponent>, ComponentStore<? extends IComponent>> stores = new HashMap<>();
    private final Set<Integer> entities = new HashSet<>();

    private Consumer<Entity> entityRemovingCallback = _ -> {};
    private BiConsumer<Entity, Class<? extends IComponent>> componentRemovingCallback = (_, _) -> {};

    private int nextId = 0;

    public Entity createEntity() {
        int id = nextId++;
        entities.add(id);
        return new Entity(id);
    }

    public Entity getEntity(int id) {
        if (entityExists(id)) {
            return new Entity(id);
        }

        return null;
    }

    @SafeVarargs
    public final List<Entity> query(Class<? extends IComponent>... components) {
        List<Entity> result = new ArrayList<>();

        for (Integer entity : entities) {
            boolean matches = true;

            for (Class<? extends IComponent> component : components) {
                ComponentStore<? extends IComponent> store = stores.get(component);

                if (store == null) {
                    matches = false;
                    break;
                }

                if (store.get(entity) == null) {
                    matches = false;
                    break;
                }
            }

            if (matches) {
                result.add(getEntity(entity));
            }
        }

        return result;
    }

    public boolean entityExists(int id) {
        return entities.contains(id);
    }

    public void removeEntity(Entity entity) {
        if (entityExists(entity.id())) {
            entityRemovingCallback.accept(entity);
            List<IComponent> components = getComponents(entity);

            for (IComponent component : components) {
                removeComponent(entity, component.getClass());
            }

            entities.remove(entity.id());
        }
    }

    public void setEntityRemovingCallback(Consumer<Entity> callback) {
        this.entityRemovingCallback = Objects.requireNonNull(callback, "callback");
    }

    public void setComponentRemovingCallback(BiConsumer<Entity, Class<? extends IComponent>> callback) {
        this.componentRemovingCallback = Objects.requireNonNull(callback, "callback");
    }

    @SuppressWarnings("unchecked")
    public <T extends IComponent> void addComponent(Entity entity, T component) {
        if (entityExists(entity.id())) {
            ComponentStore<T> store = (ComponentStore<T>) stores.get(component.getClass());

            if (store == null) {
                store = new ComponentStore<>();
                stores.put(component.getClass(), store);
            }

            store.add(entity.id(), component);
        }
    }

    public List<IComponent> getComponents(Entity entity) {
        List<IComponent> result = new ArrayList<>();

        if (entityExists(entity.id())) {
            for (ComponentStore<? extends IComponent> store : stores.values()) {
                IComponent component = store.get(entity.id());
                if (component != null) {
                    result.add(component);
                }
            }
        }

        return result;
    }

    public <T extends IComponent> T getComponent(Entity entity, Class<T> component) {
        if (entityExists(entity.id())) {
            ComponentStore<?> store = stores.get(component);

            if (store != null) {
                return component.cast(store.get(entity.id()));
            }
        }

        return null;
    }

    public <T extends IComponent> boolean hasComponent(Entity entity, Class<T> component) {
        if (entityExists(entity.id())) {
            ComponentStore<?> store = stores.get(component);

            if (store == null) {
                return false;
            }

            return store.has(entity.id());
        }

        return false;
    }

    public <T extends IComponent> void removeComponent(Entity entity, Class<T> component) {
        if (!entityExists(entity.id())) {
            return;
        }

        ComponentStore<?> store = stores.get(component);

        if (store == null || !store.has(entity.id())) {
            return;
        }

        componentRemovingCallback.accept(entity, component);
        store.remove(entity.id());
    }
}
