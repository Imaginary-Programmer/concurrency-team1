package ru.idp.lw5.repository;

import ru.idp.lw5.model.Batch;

import java.util.List;
import java.util.Optional;

public interface BatchRepository {
    Long nextId();

    void save(Batch batch);

    Optional<Batch> findById(Long id);

    List<Batch> findAll();
}
