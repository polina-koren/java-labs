package org.example.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.domain.order.CustomOrderStatus;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "custom_orders")
@Getter
@Setter
public class CustomOrderEntity extends OrderEntity {

    @Column(name = "configuration_model_id", nullable = false)
    private UUID configurationModelId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "custom_order_selected_options",
            joinColumns = @JoinColumn(name = "custom_order_id")
    )
    @Column(name = "component_option_id", nullable = false)
    private Set<UUID> selectedOptionIds = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CustomOrderStatus status;
}
