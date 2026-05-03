package org.example.presentation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
public class CarConfigurationModelResponseDto {

    private String brand;
    private String model;
    private BigDecimal basePrice;
    private List<String> requiredComponentTypes;
    private List<ComponentOptionResponseDto> availableOptions;
}
