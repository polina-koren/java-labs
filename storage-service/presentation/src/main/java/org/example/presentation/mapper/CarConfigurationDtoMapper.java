package org.example.presentation.mapper;

import org.example.domain.model.CarConfiguration;
import org.example.domain.model.CarConfigurationModel;
import org.example.domain.model.ComponentOption;
import org.example.presentation.dto.CarConfigurationModelResponseDto;
import org.example.presentation.dto.ComponentOptionResponseDto;
import org.example.presentation.dto.ConfigurationPriceResponseDto;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class CarConfigurationDtoMapper {

    public CarConfigurationModelResponseDto toDto(CarConfigurationModel model) {
        List<String> requiredTypes = model.getRequiredComponentTypes().stream()
                .map(Enum::name)
                .sorted()
                .toList();

        List<ComponentOptionResponseDto> options = model.getAvailableOptions().stream()
                .sorted(Comparator.comparing(ComponentOption::getName))
                .map(option -> new ComponentOptionResponseDto(
                        option.getType().name(),
                        option.getName(),
                        option.getPriceDelta().getAmount()
                ))
                .toList();

        return new CarConfigurationModelResponseDto(
                model.getCarModel().getBrand().getName(),
                model.getCarModel().getName(),
                model.getCarModel().getBasePrice(),
                requiredTypes,
                options
        );
    }

    public ConfigurationPriceResponseDto toPriceDto(CarConfiguration configuration) {
        Map<String, String> selectedOptions = configuration.getSelectedOptions().entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> entry.getKey().name(),
                        entry -> entry.getValue().getName()
                ));

        return new ConfigurationPriceResponseDto(
                configuration.getConfigurationModel().getCarModel().getName(),
                configuration.calculateTotalPrice().getAmount(),
                selectedOptions
        );
    }
}
