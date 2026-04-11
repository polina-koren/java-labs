package org.example.presentation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class ComponentOptionResponseDto {

    private String type;
    private String name;
    private BigDecimal priceDelta;
}
