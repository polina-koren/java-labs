package org.example.domain.model;

import org.example.domain.exception.DomainValidationException;
import org.example.domain.exception.IncompatibleComponentException;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class CarConfiguration {

    private final CarConfigurationModel configurationModel;
    private final Map<ComponentType, ComponentOption> selectedOptions;

    public CarConfiguration(CarConfigurationModel configurationModel) {
        if (configurationModel == null) {
            throw new DomainValidationException("Configuration model mustn't be null");
        }

        this.configurationModel = configurationModel;
        this.selectedOptions = new EnumMap<>(ComponentType.class);
    }

    public CarConfigurationModel getConfigurationModel() {
        return configurationModel;
    }

    public Map<ComponentType, ComponentOption> getSelectedOptions() {
        return Collections.unmodifiableMap(selectedOptions);
    }

    public void selectOption(ComponentOption option) {
        if (option == null) {
            throw new DomainValidationException("Component option mustn't be null");
        }

        if (!configurationModel.supportsOption(option)) {
            throw new IncompatibleComponentException(
                    "Component option '%s' is incompatible with model '%s'"
                            .formatted(option.getName(), configurationModel.getCarModel().getName())
            );
        }

        selectedOptions.put(option.getType(), option);
    }

    public Money calculateTotalPrice() {
        validateRequiredComponents();

        Money total = new Money(configurationModel.getCarModel().getBasePrice());

        for (ComponentOption option : selectedOptions.values()) {
            total = total.add(option.getPriceDelta());
        }

        return total;
    }

    private void validateRequiredComponents() {
        for (ComponentType type : configurationModel.getRequiredComponentTypes()) {
            if (!selectedOptions.containsKey(type)) {
                throw new DomainValidationException("Required component is missing: " + type);
            }
        }
    }
}
