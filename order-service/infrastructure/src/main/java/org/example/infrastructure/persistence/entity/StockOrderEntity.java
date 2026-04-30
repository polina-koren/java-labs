package org.example.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.domain.order.StockOrderStatus;

@Entity
@Table(name = "stock_orders")
@Getter
@Setter
public class StockOrderEntity extends OrderEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "car_id", nullable = false)
    private CarEntity car;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StockOrderStatus status;
}
