package org.example.domain.testdrive;

import org.example.domain.car.Car;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Getter;

@Getter
public class TestDriveRequest {

    private final UUID id;

    private final String ownerId;

    private final Car car;

    private final LocalDateTime requestedDateTime;

    private final LocalDateTime createdAt;

    public TestDriveRequest(UUID id, String ownerId, Car car, LocalDateTime requestedDateTime) {

        if (id == null) {
            throw new IllegalArgumentException("Request id cannot be null");
        }

        if (ownerId == null | ownerId.isBlank()) {
            throw new IllegalArgumentException("Owner id cannot be empty");
        }

        if (car == null) {
            throw new IllegalArgumentException("Car cannot be null");
        }

        if (requestedDateTime == null) {
            throw new IllegalArgumentException("Requested time cannot be null");
        }

        this.id = id;
        this.ownerId = ownerId;
        this.car = car;
        this.requestedDateTime = requestedDateTime;
        this.createdAt = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TestDriveRequest that)) return false;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
