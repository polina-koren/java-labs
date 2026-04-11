package org.example.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.domain.model.ComponentType;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "component_options")
@Getter
@Setter
public class ComponentOptionEntity extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ComponentType type;

    @Column(nullable = false)
    private String name;

    @Column(name = "price_delta", nullable = false, precision = 19, scale = 2)
    private BigDecimal priceDelta;

    @ManyToMany
    @JoinTable(
            name = "component_option_compatible_models",
            joinColumns = @JoinColumn(name = "component_option_id"),
            inverseJoinColumns = @JoinColumn(name = "car_model_id")
    )
    private Set<CarModelEntity> compatibleModels = new HashSet<>();
}
