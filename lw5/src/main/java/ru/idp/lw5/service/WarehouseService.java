package ru.idp.lw5.service;

import org.springframework.stereotype.Service;
import ru.idp.lw5.dto.BatchResponse;
import ru.idp.lw5.dto.CreateBatchRequest;
import ru.idp.lw5.exception.ConflictException;
import ru.idp.lw5.exception.NotFoundException;
import ru.idp.lw5.model.Batch;
import ru.idp.lw5.model.BatchStatus;
import ru.idp.lw5.repository.BatchRepository;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class WarehouseService {

    private static final Duration DEFAULT_TTL = Duration.ofHours(1);

    private final BatchRepository repository;

    public WarehouseService(BatchRepository repository) {
        this.repository = repository;
    }

    public BatchResponse create(CreateBatchRequest request) {
        if (request == null || request.productName() == null || request.productName().isBlank()) {
            throw new IllegalArgumentException("productName is required");
        }
        if (request.quantity() <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        Batch batch = new Batch(repository.nextId(), request.productName(), request.quantity(),
                Instant.now(), DEFAULT_TTL);
        repository.save(batch);
        return toResponse(batch);
    }

    public BatchResponse get(Long id) {
        return toResponse(find(id));
    }

    public List<BatchResponse> listActive(String productName) {
        return repository.findAll().stream()
                .map(this::toResponse)
                .filter(batch -> batch.status() == BatchStatus.ACTIVE)
                .filter(batch -> productName == null || productName.isBlank()
                        || batch.productName().equalsIgnoreCase(productName))
                .toList();
    }

    public BatchResponse sell(Long id, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        Batch batch = find(id);
        // Блокировка на уровне партии: продажи одной партии не мешают продажам другой.
        synchronized (batch) {
            if (batch.getStatus() != BatchStatus.ACTIVE
                    || !Instant.now().isBefore(batch.getExpiresAt())
                    || batch.getQuantity() < quantity) {
                throw new ConflictException("cannot sell batch " + id);
            }
            batch.setQuantity(batch.getQuantity() - quantity);
            if (batch.getQuantity() == 0) {
                batch.setStatus(BatchStatus.SOLD_OUT);
            }
            return BatchResponse.from(batch);
        }
    }

    public int expireOutdated() {
        Instant now = Instant.now();
        int expired = 0;
        for (Batch batch : repository.findAll()) {
            synchronized (batch) {
                if (batch.getStatus() == BatchStatus.ACTIVE && !now.isBefore(batch.getExpiresAt())) {
                    batch.setQuantity(0);
                    batch.setStatus(BatchStatus.EXPIRED);
                    expired++;
                }
            }
        }
        return expired;
    }

    private Batch find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("batch " + id + " not found"));
    }

    private BatchResponse toResponse(Batch batch) {
        synchronized (batch) {
            return BatchResponse.from(batch);
        }
    }
}
