package org.example.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "orders")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
public abstract class OrderEntity extends BaseEntity {

    @Column(name = "owner_id", nullable = false, length = 255)
    private String ownerId;

    @Column(name = "manager_id", length = 255)
    private String managerId;
}
