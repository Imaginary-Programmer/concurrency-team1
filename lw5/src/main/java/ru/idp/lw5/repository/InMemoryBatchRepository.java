package ru.idp.lw5.repository;

import org.springframework.stereotype.Repository;
import ru.idp.lw5.model.Batch;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryBatchRepository implements BatchRepository {

    private final ConcurrentHashMap<Long, Batch> batches = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    @Override
    public Long nextId() {
        return ids.incrementAndGet();
    }

    @Override
    public void save(Batch batch) {
        batches.put(batch.getId(), batch);
    }

    @Override
    public Optional<Batch> findById(Long id) {
        return Optional.ofNullable(batches.get(id));
    }

    @Override
    public List<Batch> findAll() {
        return new ArrayList<>(batches.values());
    }
}
