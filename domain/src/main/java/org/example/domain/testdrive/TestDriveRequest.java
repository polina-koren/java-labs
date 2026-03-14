package org.example.domain.testdrive;

import org.example.domain.car.Car;
import org.example.domain.user.User;

import java.time.LocalDateTime;
import java.util.UUID;

public class TestDriveRequest {

    private final UUID id;

    private final User client;

    private final Car car;

    private final LocalDateTime requestedDateTime;

    private final LocalDateTime createdAt;

    public TestDriveRequest(UUID id, User client, Car car, LocalDateTime requestedDateTime) {

        if (id == null) {
            throw new IllegalArgumentException("Request id cannot be null");
        }

        if (client == null) {
            throw new IllegalArgumentException("Client cannot be null");
        }

        if (!client.isClient()) {
            throw new IllegalArgumentException("User must have client role");
        }

        if (car == null) {
            throw new IllegalArgumentException("Car cannot be null");
        }

        if (requestedDateTime == null) {
            throw new IllegalArgumentException("Requested time cannot be null");
        }

        this.id = id;
        this.client = client;
        this.car = car;
        this.requestedDateTime = requestedDateTime;
        this.createdAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public User getClient() {
        return client;
    }

    public Car getCar() {
        return car;
    }

    public LocalDateTime getRequestedDateTime() {
        return requestedDateTime;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
