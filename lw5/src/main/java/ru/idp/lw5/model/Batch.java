package ru.idp.lw5.model;

import java.time.Duration;
import java.time.Instant;

public class Batch {
    private final Long id;
    private final String productName;
    private final Instant receivedAt;
    private final Instant expiresAt;
    private int quantity;
    private BatchStatus status;

    public Batch(Long id, String productName, int quantity, Instant receivedAt, Duration ttl) {
        this.id = id;
        this.productName = productName;
        this.quantity = quantity;
        this.receivedAt = receivedAt;
        this.expiresAt = receivedAt.plus(ttl);
        this.status = BatchStatus.ACTIVE;
    }

    public Batch(Long id, String productName, int quantity, Instant receivedAt) {
        this(id, productName, quantity, receivedAt, Duration.ofHours(1));
    }

    public Long getId() {
        return id;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public Batch setQuantity(int quantity) {
        this.quantity = quantity;
        return this;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public BatchStatus getStatus() {
        return status;
    }

    public Batch setStatus(BatchStatus status) {
        this.status = status;
        return this;
    }
}
