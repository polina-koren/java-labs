package org.example.presentation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
@AllArgsConstructor
public class ConfigurationPriceResponseDto {

    private String modelName;
    private BigDecimal totalPrice;
    private Map<String, String> selectedOptions;
}
