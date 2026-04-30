package org.example.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.domain.order.StockOrderStatus;

import java.util.UUID;

@Entity
@Table(name = "stock_orders")
@Getter
@Setter
public class StockOrderEntity extends OrderEntity {

    @Column(name = "car_id", nullable = false)
    private UUID carId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StockOrderStatus status;
}
