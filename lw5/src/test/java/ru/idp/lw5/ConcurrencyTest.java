package ru.idp.lw5;

import org.junit.jupiter.api.Test;
import ru.idp.lw5.dto.BatchResponse;
import ru.idp.lw5.dto.CreateBatchRequest;
import ru.idp.lw5.exception.ConflictException;
import ru.idp.lw5.model.Batch;
import ru.idp.lw5.model.BatchStatus;
import ru.idp.lw5.repository.BatchRepository;
import ru.idp.lw5.repository.InMemoryBatchRepository;
import ru.idp.lw5.service.WarehouseService;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConcurrencyTest {

    @Test
    void concurrentSellsKeepInvariant() throws Exception {
        BatchRepository repository = new InMemoryBatchRepository();
        WarehouseService service = new WarehouseService(repository);
        BatchResponse batch = service.create(new CreateBatchRequest("Молоко", 1000));

        int threads = 50;
        int sellsPerThread = 100;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger successful = new AtomicInteger();
        AtomicInteger conflicts = new AtomicInteger();
        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < threads; i++) {
            futures.add(pool.submit(() -> {
                start.await();
                for (int j = 0; j < sellsPerThread; j++) {
                    try {
                        service.sell(batch.id(), 1);
                        successful.incrementAndGet();
                    } catch (ConflictException e) {
                        conflicts.incrementAndGet();
                    }
                }
                return null;
            }));
        }

        start.countDown();
        for (Future<?> future : futures) {
            future.get();
        }
        pool.shutdown();

        BatchResponse result = service.get(batch.id());
        assertEquals(1000, successful.get() + result.quantity());
        assertEquals(1000, successful.get());
        assertEquals(0, result.quantity());
        assertEquals(4000, conflicts.get());
        assertEquals(BatchStatus.SOLD_OUT, result.status());
    }

    @Test
    void concurrentSellsAndExpirationKeepInvariant() throws Exception {
        BatchRepository repository = new InMemoryBatchRepository();
        WarehouseService service = new WarehouseService(repository);
        Batch batch = new Batch(repository.nextId(), "Кефир", 1000, Instant.now(), Duration.ofMillis(1));
        repository.save(batch);

        int sellers = 20;
        ExecutorService pool = Executors.newFixedThreadPool(sellers + 2);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger successful = new AtomicInteger();
        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < sellers; i++) {
            futures.add(pool.submit(() -> {
                start.await();
                for (int j = 0; j < 100; j++) {
                    try {
                        service.sell(batch.getId(), 1);
                        successful.incrementAndGet();
                    } catch (ConflictException ignored) {
                    }
                }
                return null;
            }));
        }
        for (int i = 0; i < 2; i++) {
            futures.add(pool.submit(() -> {
                start.await();
                for (int j = 0; j < 50; j++) {
                    service.expireOutdated();
                }
                return null;
            }));
        }

        start.countDown();
        for (Future<?> future : futures) {
            future.get();
        }
        pool.shutdown();

        BatchResponse result = service.get(batch.getId());
        assertTrue(result.quantity() >= 0);
        assertTrue(successful.get() <= 1000);
        if (result.status() == BatchStatus.EXPIRED) {
            assertEquals(0, result.quantity());
        } else {
            assertEquals(1000 - successful.get(), result.quantity());
        }
    }
}
