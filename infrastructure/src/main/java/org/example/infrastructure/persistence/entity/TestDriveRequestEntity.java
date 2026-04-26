package org.example.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "test_drive_requests")
@Getter
@Setter
public class TestDriveRequestEntity extends BaseEntity {

    @Column(name = "owner_id", nullable = false, length = 255)
    private String ownerId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "car_id", nullable = false)
    private CarEntity car;

    @Column(name = "requested_date_time", nullable = false)
    private LocalDateTime requestedDateTime;
}
