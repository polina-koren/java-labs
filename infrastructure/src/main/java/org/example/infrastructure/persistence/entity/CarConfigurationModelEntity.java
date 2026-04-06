package org.example.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.domain.model.ComponentType;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "car_configuration_models")
@Getter
@Setter
public class CarConfigurationModelEntity extends BaseEntity{

    @ManyToOne(optional = false)
    @JoinColumn(name = "car_model_id", nullable = false)
    private CarModelEntity carModel;

    @ElementCollection(targetClass = ComponentType.class)
    @CollectionTable(
            name = "car_configuration_model_required_types",
            joinColumns = @JoinColumn(name = "configuration_model_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "component_type", nullable = false)
    private Set<ComponentType> requiredComponentTypes = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "car_configuration_model_options",
            joinColumns = @JoinColumn(name = "configuration_model_id"),
            inverseJoinColumns = @JoinColumn(name = "component_option_id")
    )
    private Set<ComponentOptionEntity> availableOptions = new HashSet<>();
}
