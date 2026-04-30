package org.example.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "test_drive_requests")
@Getter
@Setter
public class TestDriveRequestEntity extends BaseEntity {

    @Column(name = "owner_id", nullable = false, length = 255)
    private String ownerId;

    @Column(name = "car_id", nullable = false)
    private UUID carId;

    @Column(name = "requested_date_time", nullable = false)
    private LocalDateTime requestedDateTime;
}
