package org.example.domain.order;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Getter;

@Getter
public abstract class Order {

    private final UUID id;

    private final String ownerId;

    private String managerId;

    private final LocalDateTime createdAt;

    protected Order(UUID id, String ownerId) {

        if (id == null) {
            throw new IllegalArgumentException("Order id cannot be null");
        }

        if (ownerId == null | ownerId.isBlank()) {
            throw new IllegalArgumentException("Owner id cannot be empty");
        }

        this.id = id;
        this.ownerId = ownerId;
        this.createdAt = LocalDateTime.now();
    }

    public void assignManager(String managerId) {

        if (managerId == null || managerId.isBlank()) {
            throw new IllegalArgumentException("Manager id cannot be empty");
        }

        this.managerId = managerId;
    }
}
