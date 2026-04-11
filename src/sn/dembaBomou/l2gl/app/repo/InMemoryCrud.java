package sn.dembaBomou.l2gl.app.repo;

import sn.dembaBomou.l2gl.app.model.Identifiable;

import java.util.*;

public class InMemoryCrud<T extends Identifiable> implements Crud<T> {

    private final Map<Long, T> storage = new HashMap<>();

    @Override
    public void create(T entity) {
        Objects.requireNonNull(entity, "Entité requise");
        if (storage.containsKey(entity.getId()))
            throw new IllegalArgumentException("Id déjà existant : " + entity.getId());
        storage.put(entity.getId(), entity);
    }

    @Override
    public Optional<T> read(Long id) {
        Objects.requireNonNull(id, "Id requis");
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public void update(T entity) {
        Objects.requireNonNull(entity, "Entité requise");
        if (!storage.containsKey(entity.getId()))
            throw new IllegalArgumentException("Id inexistant : " + entity.getId());
        storage.put(entity.getId(), entity);
    }

    @Override
    public void delete(Long id) {
        Objects.requireNonNull(id, "Id requis");
        if (!storage.containsKey(id))
            throw new IllegalArgumentException("Id inexistant : " + id);
        storage.remove(id);
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(storage.values());
    }
}
