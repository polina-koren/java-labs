package org.example.domain.order;

import org.example.domain.user.User;

import java.time.LocalDateTime;
import java.util.UUID;

public abstract class Order {

    private final UUID id;

    private final User client;

    private User manager;

    private final LocalDateTime createdAt;

    protected Order(UUID id, User client) {

        if (id == null) {
            throw new IllegalArgumentException("Order id cannot be null");
        }

        if (client == null) {
            throw new IllegalArgumentException("Client cannot be null");
        }

        this.id = id;
        this.client = client;
        this.createdAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public User getClient() {
        return client;
    }

    public User getManager() {
        return manager;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void assignManager(User manager) {
        if (manager == null) {
            throw new IllegalArgumentException("Manager cannot be null");
        }

        if (!manager.isManager()) {
            throw new IllegalArgumentException("User must have manager role");
        }

        this.manager = manager;
    }
}
