package org.example.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.domain.order.CustomOrderStatus;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "custom_orders")
@Getter
@Setter
public class CustomOrderEntity extends OrderEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "configuration_model_id", nullable = false)
    private CarConfigurationModelEntity configurationModel;

    @ManyToMany
    @JoinTable(
            name = "custom_order_selected_options",
            joinColumns = @JoinColumn(name = "custom_order_id"),
            inverseJoinColumns = @JoinColumn(name = "component_option_id")
    )
    private Set<ComponentOptionEntity> selectedOptions = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CustomOrderStatus status;
}
