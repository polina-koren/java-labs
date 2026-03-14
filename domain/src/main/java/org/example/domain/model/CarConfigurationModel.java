package org.example.domain.model;

import org.example.domain.car.CarModel;
import org.example.domain.exception.DomainValidationException;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class CarConfigurationModel {

    private final CarModel carModel;
    private final Set<ComponentType> requiredComponentTypes;
    private final Set<ComponentOption> availableOptions;

    public CarConfigurationModel(
            CarModel carModel,
            Set<ComponentType> requiredComponentTypes,
            Set<ComponentOption> availableOptions
    ) {
        if (carModel == null) {
            throw new DomainValidationException("Car model mustn't be null");
        }
        if (requiredComponentTypes == null) {
            throw new DomainValidationException("Required component types mustn't be null");
        }
        if (availableOptions == null || availableOptions.isEmpty()) {
            throw new DomainValidationException("Available options mustn't be empty");
        }

        this.carModel = carModel;
        this.requiredComponentTypes = new HashSet<>(requiredComponentTypes);
        this.availableOptions = new HashSet<>(availableOptions);
    }

    public CarModel getCarModel() {
        return carModel;
    }

    public Set<ComponentType> getRequiredComponentTypes() {
        return Set.copyOf(requiredComponentTypes);
    }

    public Set<ComponentOption> getAvailableOptions() {
        return Set.copyOf(availableOptions);
    }

    public boolean supportsOption(ComponentOption option) {
        return option != null
                && availableOptions.contains(option)
                && option.isCompatibleWith(carModel);
    }
}

