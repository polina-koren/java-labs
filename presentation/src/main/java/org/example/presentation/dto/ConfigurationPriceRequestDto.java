package org.example.presentation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ConfigurationPriceRequestDto {

    private String modelName;
    private List<String> selectedOptionNames;
}
