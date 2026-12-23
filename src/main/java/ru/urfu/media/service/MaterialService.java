package ru.urfu.media.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Transactional(readOnly = true)
public abstract class MaterialService<E, I, O> {
    private final JpaRepository<E, Long> repository;

    protected MaterialService(JpaRepository<E, Long> repository) {
        this.repository = repository;
    }

    protected abstract E newMaterial();
    protected abstract void apply(E entity, I input);
    protected abstract O response(E entity);

    private E find(long id) {
        return repository.findById(id).orElseThrow(() -> missing(id));
    }

    private EntityNotFoundException missing(long id) {
        return new EntityNotFoundException("Material " + id + " not found");
    }

    protected Optional<E> findForUpdate(long id) {
        return repository.findById(id);
    }

    public O get(long id) {
        return response(find(id));
    }

    public List<O> list() {
        return repository.findAll().stream().map(this::response).toList();
    }

    @Transactional
    public O create(I input) {
        E entity = newMaterial();
        apply(entity, input);
        return response(repository.save(entity));
    }

    @Transactional
    public O update(long id, I input) {
        E entity = findForUpdate(id).orElseThrow(() -> missing(id));
        apply(entity, input);
        return response(entity);
    }

    @Transactional
    public void delete(long id) {
        repository.delete(find(id));
    }
}
