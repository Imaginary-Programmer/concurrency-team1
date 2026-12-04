package ru.idp.lw5.dto;

import ru.idp.lw5.model.Batch;
import ru.idp.lw5.model.BatchStatus;

import java.time.Instant;

public record BatchResponse(
        Long id,
        String productName,
        int quantity,
        Instant receivedAt,
        Instant expiresAt,
        BatchStatus status
) {
    public static BatchResponse from(Batch batch) {
        return new BatchResponse(
                batch.getId(),
                batch.getProductName(),
                batch.getQuantity(),
                batch.getReceivedAt(),
                batch.getExpiresAt(),
                batch.getStatus()
        );
    }
}
