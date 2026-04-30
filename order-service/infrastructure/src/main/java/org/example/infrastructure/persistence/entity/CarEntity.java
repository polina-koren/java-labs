package org.example.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "cars")
public class CarEntity extends BaseEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "model_id")
    private CarModelEntity model;

    @Column(nullable = false)
    private String color;

    @Column(nullable = false)
    private boolean available;

    @Column(name = "available_for_test_drive", nullable = false)
    private boolean availableForTestDrive;
}
